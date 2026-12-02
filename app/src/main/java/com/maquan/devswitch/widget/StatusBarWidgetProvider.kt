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

class StatusBarWidgetProvider : AppWidgetProvider() {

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
            val views = RemoteViews(context.packageName, R.layout.widget_statusbar)

            when (snapshot.statusLevel) {
                DevStatusLevel.SAFE_OFF -> {
                    views.setInt(R.id.widget_bar_root, "setBackgroundResource", R.drawable.bg_widget_safe)
                    views.setImageViewResource(R.id.widget_bar_icon, R.drawable.ic_shield_safe)
                    views.setTextViewText(R.id.widget_bar_title, "AN TOÀN NGÂN HÀNG")
                    views.setTextColor(
                        R.id.widget_bar_title,
                        ContextCompat.getColor(context, R.color.safe_accent)
                    )
                    views.setTextViewText(R.id.widget_bar_button, "BẬT ALL")
                    views.setInt(R.id.widget_bar_button, "setBackgroundResource", R.drawable.bg_btn_turn_on)
                    views.setTextColor(
                        R.id.widget_bar_button,
                        ContextCompat.getColor(context, R.color.btn_dark_text)
                    )
                }

                DevStatusLevel.FULL_ON -> {
                    views.setInt(R.id.widget_bar_root, "setBackgroundResource", R.drawable.bg_widget_active)
                    views.setImageViewResource(R.id.widget_bar_icon, R.drawable.ic_dev_active)
                    views.setTextViewText(
                        R.id.widget_bar_title,
                        if (snapshot.isAccessibilityActive) "DEV + TRỢ NĂNG ĐANG BẬT" else "DEV MODE ĐANG BẬT"
                    )
                    views.setTextColor(
                        R.id.widget_bar_title,
                        ContextCompat.getColor(context, R.color.dev_accent)
                    )
                    views.setTextViewText(R.id.widget_bar_button, "TẮT HẾT")
                    views.setInt(R.id.widget_bar_button, "setBackgroundResource", R.drawable.bg_btn_turn_off)
                    views.setTextColor(
                        R.id.widget_bar_button,
                        ContextCompat.getColor(context, R.color.btn_dark_text)
                    )
                }

                DevStatusLevel.PARTIAL_ON -> {
                    views.setInt(R.id.widget_bar_root, "setBackgroundResource", R.drawable.bg_widget_partial)
                    views.setImageViewResource(R.id.widget_bar_icon, R.drawable.ic_dev_active)
                    val title = if (snapshot.isAccessibilityActive && !snapshot.developerModeEnabled) {
                        "QUYỀN TRỢ NĂNG ĐANG BẬT"
                    } else {
                        "CÒN CỜ BẢO MẬT ĐANG MỞ"
                    }
                    views.setTextViewText(R.id.widget_bar_title, title)
                    views.setTextColor(
                        R.id.widget_bar_title,
                        ContextCompat.getColor(context, R.color.partial_accent)
                    )
                    views.setTextViewText(R.id.widget_bar_button, "TẮT HẾT")
                    views.setInt(R.id.widget_bar_button, "setBackgroundResource", R.drawable.bg_btn_turn_off)
                    views.setTextColor(
                        R.id.widget_bar_button,
                        ContextCompat.getColor(context, R.color.btn_dark_text)
                    )
                }

                DevStatusLevel.PERMISSION_MISSING -> {
                    views.setInt(R.id.widget_bar_root, "setBackgroundResource", R.drawable.bg_widget_setup)
                    views.setImageViewResource(R.id.widget_bar_icon, R.drawable.ic_setup_lock)
                    views.setTextViewText(R.id.widget_bar_title, "CHƯA CẤP QUYỀN ADB")
                    views.setTextColor(
                        R.id.widget_bar_title,
                        ContextCompat.getColor(context, R.color.setup_accent)
                    )
                    views.setTextViewText(R.id.widget_bar_button, "CÀI ĐẶT")
                    views.setInt(R.id.widget_bar_button, "setBackgroundResource", R.drawable.bg_btn_setup)
                    views.setTextColor(
                        R.id.widget_bar_button,
                        ContextCompat.getColor(context, R.color.white)
                    )
                }
            }

            bindFlagChip(context, views, R.id.chip_dev, "DEV", snapshot.developerModeEnabled)
            bindFlagChip(context, views, R.id.chip_usb, "USB", snapshot.usbDebuggingEnabled)
            bindFlagChip(context, views, R.id.chip_wifi, "Wi-Fi", snapshot.wifiDebuggingEnabled)
            bindFlagChip(context, views, R.id.chip_a11y, "A11Y", snapshot.isAccessibilityActive)

            views.setOnClickPendingIntent(
                R.id.widget_bar_info_area,
                WidgetToggleReceiver.buildOpenAppPendingIntent(context, REQUEST_CODE_OPEN_APP)
            )
            views.setOnClickPendingIntent(
                R.id.widget_bar_button,
                WidgetToggleReceiver.buildTogglePendingIntent(context, REQUEST_CODE_BAR_TOGGLE)
            )
            return views
        }

        private fun bindFlagChip(
            context: Context,
            views: RemoteViews,
            viewId: Int,
            label: String,
            active: Boolean
        ) {
            views.setTextViewText(viewId, if (active) "$label ON" else "$label OFF")
            views.setInt(
                viewId,
                "setBackgroundResource",
                if (active) R.drawable.bg_chip_on else R.drawable.bg_chip_off
            )
            views.setTextColor(
                viewId,
                ContextCompat.getColor(
                    context,
                    if (active) R.color.dev_accent else R.color.safe_accent
                )
            )
        }

        private const val REQUEST_CODE_BAR_TOGGLE = 1002
        private const val REQUEST_CODE_OPEN_APP = 1003
    }
}
