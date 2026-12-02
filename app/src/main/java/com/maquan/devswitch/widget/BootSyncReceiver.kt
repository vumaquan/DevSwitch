package com.maquan.devswitch.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.maquan.devswitch.core.DevModeSync

class BootSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            DevModeSync.refreshAllSurfaces(context)
        }
    }
}
