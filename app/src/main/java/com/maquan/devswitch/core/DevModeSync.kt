package com.maquan.devswitch.core

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.TileService
import com.maquan.devswitch.tile.DevModeTileService
import com.maquan.devswitch.widget.CompactWidgetProvider
import com.maquan.devswitch.widget.StatusBarWidgetProvider

object DevModeSync {
    /**
     * Immediately updates both Home Screen Widget providers and requests a Quick Settings Tile refresh.
     */
    fun refreshAllSurfaces(context: Context, snapshot: DevModeSnapshot = DevModeController.readSnapshot(context)) {
        val appContext = context.applicationContext
        val widgetManager = AppWidgetManager.getInstance(appContext)

        val compactIds = widgetManager.getAppWidgetIds(
            ComponentName(appContext, CompactWidgetProvider::class.java)
        )
        if (compactIds.isNotEmpty()) {
            CompactWidgetProvider.updateWidgets(appContext, widgetManager, compactIds, snapshot)
        }

        val statusBarIds = widgetManager.getAppWidgetIds(
            ComponentName(appContext, StatusBarWidgetProvider::class.java)
        )
        if (statusBarIds.isNotEmpty()) {
            StatusBarWidgetProvider.updateWidgets(appContext, widgetManager, statusBarIds, snapshot)
        }

        runCatching {
            TileService.requestListeningState(
                appContext,
                ComponentName(appContext, DevModeTileService::class.java)
            )
        }
    }
}
