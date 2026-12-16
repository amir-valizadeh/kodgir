package com.otpcopier

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast

object ClipboardHelper {

    fun copyOtp(context: Context, code: String) {
        val appContext = context.applicationContext
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val copied = runCatching {
            clipboard?.setPrimaryClip(ClipData.newPlainText("OTP", code))
        }.isSuccess
        if (copied && clipboard != null) {
            runCatching {
                Toast.makeText(
                    appContext,
                    appContext.getString(R.string.toast_code_copied, code),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun clearClipboard(context: Context) {
        val appContext = context.applicationContext
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboard.clearPrimaryClip()
            } else {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false

        val component = ComponentName(context, OtpNotificationListenerService::class.java)
        val fullName = component.flattenToString()
        val shortName = component.flattenToShortString()
        return enabledListeners.split(':').any { it == fullName || it == shortName }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openNotificationListenerSettings(context: Context) {
        startSettingsIntent(
            context,
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        )
    }

    fun openAppInfoSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        startSettingsIntent(context, intent)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val started = runCatching {
            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!started) {
            openAppInfoSettings(context)
        }
    }

    private fun startSettingsIntent(context: Context, intent: Intent) {
        val launched = runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (!launched) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }
}
