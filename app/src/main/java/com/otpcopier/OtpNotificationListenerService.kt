package com.otpcopier

import android.app.Notification
import android.content.ComponentName
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtpNotificationListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val recentDedupeLock = Any()
    private val recentCodes = HashMap<String, Long>()
    private var autoClearJob: Job? = null
    @Volatile
    private var lastCopiedCode: String? = null

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        if (sbn.packageName == packageName) return

        val notification = sbn.notification ?: return
        val flags = notification.flags
        if ((flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()

        // Samsung Messages / Google Messages stack threads using MessagingStyle or InboxStyle.
        // Extract from the newest (last) entry first so older OTPs in the same thread never shadow it.
        val (newestMsgText, newestSender) = extractNewestStackedMessage(extras)
        val code = newestMsgText?.let { OtpExtractor.extract(it) }
            ?: run {
                val parts = LinkedHashSet<String>()
                if (title.isNotEmpty()) parts.add(title)
                if (bigText.isNotEmpty()) parts.add(bigText)
                if (text.isNotEmpty()) parts.add(text)
                if (parts.isEmpty()) return
                OtpExtractor.extract(parts.joinToString("\n"))
            } ?: return

        if (isDuplicateWithinWindow(code)) return

        val source = newestSender?.takeIf { it.isNotEmpty() }
            ?: title.ifEmpty { resolveAppLabel(sbn.packageName) }

        serviceScope.launch {
            if (!OtpStore.isAutoCopyEnabled(applicationContext)) return@launch
            OtpStore.addRecord(applicationContext, code, source)
            lastCopiedCode = code
            withContext(Dispatchers.Main) {
                ClipboardHelper.copyOtp(applicationContext, code)
            }
            if (OtpStore.isAutoClearClipboardEnabled(applicationContext)) {
                scheduleClipboardClear(code)
            }
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        // Ask Android to rebind if One UI / MIUI disconnects the listener temporarily.
        runCatching {
            requestRebind(ComponentName(this, OtpNotificationListenerService::class.java))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun scheduleClipboardClear(code: String) {
        autoClearJob?.cancel()
        autoClearJob = serviceScope.launch {
            delay(AUTO_CLEAR_DELAY_MS)
            if (lastCopiedCode == code) {
                withContext(Dispatchers.Main) {
                    ClipboardHelper.clearClipboard(applicationContext)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractNewestStackedMessage(extras: Bundle): Pair<String?, String?> {
        val rawMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
                ?.mapNotNull { it as? Bundle }
                ?.toTypedArray()
        }

        if (!rawMessages.isNullOrEmpty()) {
            for (i in rawMessages.indices.reversed()) {
                val bundle = rawMessages[i] ?: continue
                val msgText = bundle.getCharSequence("text")?.toString()?.trim()
                if (!msgText.isNullOrEmpty()) {
                    val sender = bundle.getCharSequence("sender")?.toString()?.trim()
                    return msgText to sender
                }
            }
        }

        val textLines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
        if (!textLines.isNullOrEmpty()) {
            for (i in textLines.indices.reversed()) {
                val line = textLines[i]?.toString()?.trim()
                if (!line.isNullOrEmpty()) {
                    return line to null
                }
            }
        }

        return null to null
    }

    private fun isDuplicateWithinWindow(code: String): Boolean {
        val now = SystemClock.elapsedRealtime()
        synchronized(recentDedupeLock) {
            val iterator = recentCodes.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (now - entry.value >= DEDUPE_WINDOW_MS) {
                    iterator.remove()
                }
            }
            val lastSeen = recentCodes[code]
            if (lastSeen != null && now - lastSeen < DEDUPE_WINDOW_MS) {
                return true
            }
            recentCodes[code] = now
            return false
        }
    }

    private fun resolveAppLabel(pkgName: String): String {
        return try {
            val pm = applicationContext.packageManager
            val appInfo = pm.getApplicationInfo(pkgName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            pkgName
        }
    }

    companion object {
        private const val DEDUPE_WINDOW_MS = 10_000L
        private const val AUTO_CLEAR_DELAY_MS = 120_000L
    }
}
