package com.otpcopier

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ServiceInfo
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtpNotificationListenerService : NotificationListenerService() {

    private data class StackedResult(
        val hasMessagingStyle: Boolean,
        val text: String?,
        val sender: String?
    )

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var keepAliveCollectorJob: Job? = null
    private val dedupeLock = Any()
    private val recentCodes = HashMap<String, Long>()
    private val activeNotificationCodes = LinkedHashMap<String, String>()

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

        // Use native MessagingStyle parsing. When MessagingStyle entries exist, inspect ONLY
        // the newest message so a later debit receipt never falls back to a stale OTP in bigText.
        val stacked = extractNewestMessagingStyle(extras)
        val code = if (stacked.hasMessagingStyle) {
            OtpExtractor.extract(stacked.text)
        } else {
            val parts = LinkedHashSet<String>()
            if (title.isNotEmpty()) parts.add(title)
            if (bigText.isNotEmpty()) parts.add(bigText)
            if (text.isNotEmpty()) parts.add(text)
            if (bigText.isEmpty() && text.isEmpty()) {
                extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
                    ?.mapNotNull { it?.toString()?.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?.let { parts.addAll(it) }
            }
            if (parts.isEmpty()) return
            OtpExtractor.extract(parts.joinToString("\n"))
        } ?: return

        val notifKey = sbn.key.orEmpty()
        if (isDuplicate(notifKey, code)) return

        val source = stacked.sender?.takeIf { it.isNotEmpty() }
            ?: title.ifEmpty { resolveAppLabel(sbn.packageName) }

        serviceScope.launch {
            if (!OtpStore.isAutoCopyEnabled(applicationContext)) return@launch
            if (OtpStore.isPackageMuted(applicationContext, sbn.packageName)) return@launch

            OtpStore.addRecord(
                context = applicationContext,
                code = code,
                source = source,
                packageName = sbn.packageName
            )
            val autoClear = OtpStore.isAutoClearClipboardEnabled(applicationContext)
            withContext(Dispatchers.Main) {
                ClipboardHelper.copyOtp(applicationContext, code, autoClear = autoClear)
            }
            if (OtpStore.isAutoMarkReadEnabled(applicationContext)) {
                tryMarkNotificationAsRead(notification)
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        val key = sbn?.key ?: return
        synchronized(dedupeLock) {
            activeNotificationCodes.remove(key)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        ListenerKeepAlive.schedule(applicationContext)
        keepAliveCollectorJob?.cancel()
        keepAliveCollectorJob = serviceScope.launch {
            OtpStore.keepAliveNotificationFlow(applicationContext).collect { enabled ->
                withContext(Dispatchers.Main) {
                    updateForegroundKeepAlive(enabled)
                }
            }
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        keepAliveCollectorJob?.cancel()
        keepAliveCollectorJob = null
        updateForegroundKeepAlive(false)
        _isConnected.value = false
        ListenerKeepAlive.schedule(applicationContext)
        runCatching {
            requestRebind(ComponentName(this, OtpNotificationListenerService::class.java))
        }
    }

    override fun onDestroy() {
        keepAliveCollectorJob?.cancel()
        keepAliveCollectorJob = null
        updateForegroundKeepAlive(false)
        _isConnected.value = false
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun updateForegroundKeepAlive(enabled: Boolean) {
        if (!enabled) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            return
        }
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            KEEP_ALIVE_CHANNEL_ID,
            getString(R.string.keep_alive_channel_name),
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(channel)

        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, KEEP_ALIVE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(getString(R.string.keep_alive_notif_title))
            .setContentText(getString(R.string.keep_alive_notif_text))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    KEEP_ALIVE_NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(KEEP_ALIVE_NOTIFICATION_ID, notification)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractNewestMessagingStyle(extras: Bundle): StackedResult {
        val rawMessages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
        } else {
            extras.getParcelableArray(Notification.EXTRA_MESSAGES)
                ?.mapNotNull { it as? Bundle }
                ?.toTypedArray()
        }

        if (rawMessages.isNullOrEmpty()) {
            return StackedResult(hasMessagingStyle = false, text = null, sender = null)
        }

        val parsed = runCatching {
            Notification.MessagingStyle.Message.getMessagesFromBundleArray(rawMessages)
        }.getOrNull()

        if (!parsed.isNullOrEmpty()) {
            for (i in parsed.indices.reversed()) {
                val msg = parsed[i] ?: continue
                val msgText = msg.text?.toString()?.trim()
                if (!msgText.isNullOrEmpty()) {
                    val sender = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        msg.senderPerson?.name?.toString()?.trim()
                    } else {
                        null
                    } ?: msg.sender?.toString()?.trim()
                    return StackedResult(hasMessagingStyle = true, text = msgText, sender = sender)
                }
            }
        }

        for (i in rawMessages.indices.reversed()) {
            val bundle = rawMessages[i] ?: continue
            val msgText = bundle.getCharSequence("text")?.toString()?.trim()
            if (!msgText.isNullOrEmpty()) {
                val sender = bundle.getCharSequence("sender")?.toString()?.trim()
                return StackedResult(hasMessagingStyle = true, text = msgText, sender = sender)
            }
        }

        return StackedResult(hasMessagingStyle = true, text = null, sender = null)
    }

    private fun tryMarkNotificationAsRead(notification: Notification) {
        val actions = notification.actions ?: return
        for (action in actions) {
            val isMarkAsRead = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                action.semanticAction == Notification.Action.SEMANTIC_ACTION_MARK_AS_READ
            } else {
                false
            }
            val titleMatches = action.remoteInputs.isNullOrEmpty() && action.title?.toString()?.let { t ->
                val lower = t.lowercase()
                lower.contains("mark as read") || lower.contains("خوانده شد")
            } == true

            if ((isMarkAsRead || titleMatches) && action.actionIntent != null) {
                runCatching { action.actionIntent.send() }
                return
            }
        }
    }

    private fun isDuplicate(notifKey: String, code: String): Boolean {
        val now = SystemClock.elapsedRealtime()
        synchronized(dedupeLock) {
            if (notifKey.isNotEmpty() && activeNotificationCodes[notifKey] == code) {
                return true
            }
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
            if (notifKey.isNotEmpty()) {
                activeNotificationCodes.remove(notifKey)
                activeNotificationCodes[notifKey] = code
                if (activeNotificationCodes.size > MAX_ACTIVE_NOTIFS) {
                    val oldestKey = activeNotificationCodes.entries.firstOrNull()?.key
                    if (oldestKey != null) activeNotificationCodes.remove(oldestKey)
                }
            }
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
        private const val MAX_ACTIVE_NOTIFS = 100
        private const val KEEP_ALIVE_CHANNEL_ID = "kodgir_keep_alive"
        private const val KEEP_ALIVE_NOTIFICATION_ID = 4201

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    }
}
