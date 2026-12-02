package com.maquan.devswitch.widget

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.maquan.devswitch.MainActivity
import com.maquan.devswitch.core.DevModeController
import com.maquan.devswitch.core.DevModeSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WidgetToggleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_TOGGLE_DEV_MODE) return

        val appContext = context.applicationContext
        if (!DevModeController.hasSecureSettingsPermission(appContext)) {
            val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            appContext.startActivity(openAppIntent)
            Toast.makeText(
                appContext,
                "Cần cấp quyền ADB 1 lần trong ứng dụng DevSwitch",
                Toast.LENGTH_SHORT
            ).show()
            DevModeSync.refreshAllSurfaces(appContext)
            return
        }

        val pendingResult = goAsync()
        receiverScope.launch {
            try {
                val result = DevModeController.toggleAll(appContext)
                DevModeSync.refreshAllSurfaces(appContext, result.snapshot)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        appContext,
                        result.message,
                        if (result.wifiWarning) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                    ).show()
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_DEV_MODE = "com.maquan.devswitch.action.TOGGLE_DEV_MODE"
        private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun buildTogglePendingIntent(context: Context, requestCode: Int): PendingIntent {
            val intent = Intent(context, WidgetToggleReceiver::class.java).apply {
                action = ACTION_TOGGLE_DEV_MODE
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildOpenAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
