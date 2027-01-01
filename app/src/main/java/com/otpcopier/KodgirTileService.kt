package com.otpcopier

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class KodgirTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        refreshTile()
    }

    override fun onClick() {
        super.onClick()
        tileScope.launch {
            if (!ClipboardHelper.isNotificationListenerEnabled(this@KodgirTileService)) {
                ClipboardHelper.openNotificationListenerSettings(this@KodgirTileService)
                return@launch
            }
            if (!OtpNotificationListenerService.isConnected.value) {
                ListenerKeepAlive.rebindIfNeeded(this@KodgirTileService, forceToggle = true)
            }
            val current = OtpStore.isAutoCopyEnabled(this@KodgirTileService)
            OtpStore.setAutoCopyEnabled(this@KodgirTileService, !current)
            refreshTile()
        }
    }

    private fun refreshTile() {
        tileScope.launch {
            val tile = qsTile ?: return@launch
            val hasAccess = ClipboardHelper.isNotificationListenerEnabled(this@KodgirTileService)
            if (hasAccess && !OtpNotificationListenerService.isConnected.value) {
                ListenerKeepAlive.schedule(this@KodgirTileService)
                ListenerKeepAlive.rebindIfNeeded(this@KodgirTileService, forceToggle = true)
            }
            val enabled = OtpStore.isAutoCopyEnabled(this@KodgirTileService)
            tile.state = when {
                !hasAccess -> Tile.STATE_UNAVAILABLE
                enabled -> Tile.STATE_ACTIVE
                else -> Tile.STATE_INACTIVE
            }
            tile.label = getString(R.string.app_name)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                tile.subtitle = getString(
                    when {
                        !hasAccess -> R.string.status_needs_permission
                        enabled -> R.string.status_active
                        else -> R.string.status_paused
                    }
                )
            }
            tile.updateTile()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        tileScope.cancel()
    }
}
