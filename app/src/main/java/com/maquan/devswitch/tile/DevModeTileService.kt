package com.maquan.devswitch.tile

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.maquan.devswitch.MainActivity
import com.maquan.devswitch.R
import com.maquan.devswitch.core.DevModeController
import com.maquan.devswitch.core.DevModeSnapshot
import com.maquan.devswitch.core.DevModeSync
import com.maquan.devswitch.core.DevStatusLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DevModeTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        updateTile(DevModeController.readSnapshot(this))
    }

    override fun onClick() {
        super.onClick()
        if (!DevModeController.hasSecureSettingsPermission(this)) {
            openAppForSetup()
            return
        }

        val action = Runnable {
            tileScope.launch {
                val result = DevModeController.toggleAll(applicationContext)
                DevModeSync.refreshAllSurfaces(applicationContext, result.snapshot)
                withContext(Dispatchers.Main) {
                    updateTile(result.snapshot)
                    Toast.makeText(
                        applicationContext,
                        result.message,
                        if (result.wifiWarning) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        if (isLocked) {
            unlockAndRun(action)
        } else {
            action.run()
        }
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    private fun openAppForSetup() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this,
                2001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun updateTile(snapshot: DevModeSnapshot) {
        val tile = qsTile ?: return
        tile.label = getString(R.string.qs_tile_label)

        when (snapshot.statusLevel) {
            DevStatusLevel.SAFE_OFF -> {
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = "An toàn (OFF)"
                tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_dev_safe)
            }
            DevStatusLevel.FULL_ON -> {
                tile.state = Tile.STATE_ACTIVE
                tile.subtitle = if (snapshot.isAccessibilityActive) "Dev + Trợ năng" else "USB + Wi-Fi ON"
                tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_dev_active)
            }
            DevStatusLevel.PARTIAL_ON -> {
                tile.state = Tile.STATE_ACTIVE
                tile.subtitle = if (snapshot.isAccessibilityActive && !snapshot.developerModeEnabled) {
                    "Trợ năng đang bật"
                } else {
                    "Còn cờ Dev mở"
                }
                tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_dev_active)
            }
            DevStatusLevel.PERMISSION_MISSING -> {
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = "Cần cấp quyền"
                tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_dev_safe)
            }
        }
        tile.updateTile()
    }
}
