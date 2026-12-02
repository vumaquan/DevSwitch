package com.maquan.devswitch.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.maquan.devswitch.R
import com.maquan.devswitch.core.DevModeController
import com.maquan.devswitch.core.DevModeSnapshot
import com.maquan.devswitch.core.DevStatusLevel

class CompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val snapshot = DevModeController.readSnapshot(context)
        updateWidgets(context, appWidgetManager, appWidgetIds, snapshot)
    }

    companion object {
        fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            snapshot: DevModeSnapshot
        ) {
            for (widgetId in appWidgetIds) {
                val views = buildRemoteViews(context, snapshot)
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun buildRemoteViews(context: Context, snapshot: DevModeSnapshot): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_compact)

            when (snapshot.statusLevel) {
                DevStatusLevel.SAFE_OFF -> {
                    views.setInt(R.id.widget_compact_root, "setBackgroundResource", R.drawable.bg_widget_safe)
                    views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_shield_safe)
                    views.setTextViewText(R.id.widget_compact_title, "SAFE")
                    views.setTextColor(
                        R.id.widget_compact_title,
                        ContextCompat.getColor(context, R.color.safe_accent)
                    )
                    views.setTextViewText(R.id.widget_compact_subtitle, "ALL OFF")
                    views.setTextColor(
                        R.id.widget_compact_subtitle,
                        ContextCompat.getColor(context, R.color.safe_text_sub)
                    )
                }

                DevStatusLevel.FULL_ON -> {
                    views.setInt(R.id.widget_compact_root, "setBackgroundResource", R.drawable.bg_widget_active)
                    views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_dev_active)
                    views.setTextViewText(R.id.widget_compact_title, "DEV ON")
                    views.setTextColor(
                        R.id.widget_compact_title,
                        ContextCompat.getColor(context, R.color.dev_accent)
                    )
                    val sub = if (snapshot.isAccessibilityActive) "DEV • A11Y" else "USB • Wi-Fi"
                    views.setTextViewText(R.id.widget_compact_subtitle, sub)
                    views.setTextColor(
                        R.id.widget_compact_subtitle,
                        ContextCompat.getColor(context, R.color.dev_text_sub)
                    )
                }

                DevStatusLevel.PARTIAL_ON -> {
                    views.setInt(R.id.widget_compact_root, "setBackgroundResource", R.drawable.bg_widget_partial)
                    views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_dev_active)
                    val onlyA11y = snapshot.isAccessibilityActive &&
                        !snapshot.developerModeEnabled &&
                        !snapshot.usbDebuggingEnabled &&
                        !snapshot.wifiDebuggingEnabled
                    views.setTextViewText(
                        R.id.widget_compact_title,
                        if (onlyA11y) "A11Y ON" else "DEV ON"
                    )
                    views.setTextColor(
                        R.id.widget_compact_title,
                        ContextCompat.getColor(context, R.color.partial_accent)
                    )
                    val sub = when {
                        onlyA11y -> "1 chạm tắt"
                        snapshot.isAccessibilityActive -> "+ Trợ năng"
                        snapshot.usbDebuggingEnabled && !snapshot.wifiDebuggingEnabled -> "USB ONLY"
                        snapshot.wifiDebuggingEnabled && !snapshot.usbDebuggingEnabled -> "Wi-Fi ONLY"
                        else -> "1 chạm tắt"
                    }
                    views.setTextViewText(R.id.widget_compact_subtitle, sub)
                    views.setTextColor(
                        R.id.widget_compact_subtitle,
                        ContextCompat.getColor(context, R.color.dev_text_sub)
                    )
                }

                DevStatusLevel.PERMISSION_MISSING -> {
                    views.setInt(R.id.widget_compact_root, "setBackgroundResource", R.drawable.bg_widget_setup)
                    views.setImageViewResource(R.id.widget_compact_icon, R.drawable.ic_setup_lock)
                    views.setTextViewText(R.id.widget_compact_title, "SETUP")
                    views.setTextColor(
                        R.id.widget_compact_title,
                        ContextCompat.getColor(context, R.color.setup_accent)
                    )
                    views.setTextViewText(R.id.widget_compact_subtitle, "Cấp ADB")
                    views.setTextColor(
                        R.id.widget_compact_subtitle,
                        ContextCompat.getColor(context, R.color.neutral_text_sub)
                    )
                }
            }

            views.setOnClickPendingIntent(
                R.id.widget_compact_root,
                WidgetToggleReceiver.buildTogglePendingIntent(context, REQUEST_CODE_COMPACT_TOGGLE)
            )
            return views
        }

        private const val REQUEST_CODE_COMPACT_TOGGLE = 1001
    }
}
