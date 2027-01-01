package com.otpcopier

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.notification.NotificationListenerService

object ListenerKeepAlive {

    private const val JOB_ID = 1001
    private const val WATCHDOG_INTERVAL_MS = 15L * 60_000L
    private const val TOGGLE_COOLDOWN_MS = 10_000L

    private val toggleLock = Any()

    @Volatile
    private var lastToggleElapsedMs = 0L

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        if (!ClipboardHelper.isNotificationListenerEnabled(appContext)) {
            cancel(appContext)
            return
        }
        val scheduler = appContext.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
            ?: return
        val existing = scheduler.getPendingJob(JOB_ID)
        if (existing != null && existing.intervalMillis == WATCHDOG_INTERVAL_MS) return

        runCatching {
            val jobInfo = JobInfo.Builder(
                JOB_ID,
                ComponentName(appContext, ListenerKeepAliveJobService::class.java)
            )
                .setPeriodic(WATCHDOG_INTERVAL_MS)
                .setPersisted(true)
                .build()
            scheduler.schedule(jobInfo)
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val scheduler = appContext.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler
            ?: return
        runCatching { scheduler.cancel(JOB_ID) }
    }

    fun rebindIfNeeded(context: Context, forceToggle: Boolean = false): Boolean {
        val appContext = context.applicationContext
        if (!ClipboardHelper.isNotificationListenerEnabled(appContext)) return false
        if (OtpNotificationListenerService.isConnected.value) return true

        val component = ComponentName(appContext, OtpNotificationListenerService::class.java)
        runCatching {
            NotificationListenerService.requestRebind(component)
        }
        if (!forceToggle) return false

        synchronized(toggleLock) {
            if (OtpNotificationListenerService.isConnected.value) return true
            val now = SystemClock.elapsedRealtime()
            if (lastToggleElapsedMs != 0L && now - lastToggleElapsedMs < TOGGLE_COOLDOWN_MS) {
                return false
            }
            lastToggleElapsedMs = now

            val pm = appContext.packageManager
            try {
                runCatching {
                    pm.setComponentEnabledSetting(
                        component,
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } finally {
                runCatching {
                    pm.setComponentEnabledSetting(
                        component,
                        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            runCatching {
                NotificationListenerService.requestRebind(component)
            }
        }
        return OtpNotificationListenerService.isConnected.value
    }
}

class ListenerKeepAliveJobService : JobService() {

    override fun onStartJob(params: JobParameters?): Boolean {
        if (!ClipboardHelper.isNotificationListenerEnabled(this)) {
            ListenerKeepAlive.cancel(this)
            return false
        }
        if (!OtpNotificationListenerService.isConnected.value) {
            ListenerKeepAlive.rebindIfNeeded(applicationContext, forceToggle = true)
        }
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false
}

class ListenerRecoveryReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val appContext = ctx.applicationContext
        if (!ClipboardHelper.isNotificationListenerEnabled(appContext)) return

        ListenerKeepAlive.schedule(appContext)
        ListenerKeepAlive.rebindIfNeeded(appContext, forceToggle = false)

        if (!OtpNotificationListenerService.isConnected.value) {
            val pendingResult = goAsync()
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    if (!OtpNotificationListenerService.isConnected.value) {
                        ListenerKeepAlive.rebindIfNeeded(appContext, forceToggle = true)
                    }
                } finally {
                    pendingResult.finish()
                }
            }, 2_000L)
        }
    }
}
