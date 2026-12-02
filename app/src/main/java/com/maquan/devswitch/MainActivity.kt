package com.maquan.devswitch

import android.appwidget.AppWidgetManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.maquan.devswitch.core.AccessibilityBackupStore
import com.maquan.devswitch.core.DevModeController
import com.maquan.devswitch.core.DevModeSnapshot
import com.maquan.devswitch.core.DevModeSync
import com.maquan.devswitch.ui.DevSwitchTheme
import com.maquan.devswitch.ui.MainScreen
import com.maquan.devswitch.widget.CompactWidgetProvider
import com.maquan.devswitch.widget.StatusBarWidgetProvider
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var snapshotState by mutableStateOf<DevModeSnapshot?>(null)
    private var isBusyState by mutableStateOf(false)
    private var lastFeedbackState by mutableStateOf<String?>(null)

    private val settingsObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            refreshStateAndSurfaces()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        snapshotState = DevModeController.readSnapshot(this)
        val adbCommand = "adb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS"

        setContent {
            DevSwitchTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val currentSnapshot = snapshotState ?: DevModeController.readSnapshot(this)

                MainScreen(
                    snapshot = currentSnapshot,
                    isBusy = isBusyState,
                    lastFeedback = lastFeedbackState,
                    adbGrantCommand = adbCommand,
                    snackbarHostState = snackbarHostState,
                    onToggleAll = {
                        if (!currentSnapshot.hasWriteSecureSettings) {
                            copyToClipboard(adbCommand)
                            lifecycleScope.launch {
                                snackbarHostState.showSnackbar("Đã sao chép lệnh ADB — chạy trên máy tính để cấp quyền")
                            }
                            return@MainScreen
                        }
                        lifecycleScope.launch {
                            isBusyState = true
                            val result = DevModeController.toggleAll(applicationContext)
                            snapshotState = result.snapshot
                            lastFeedbackState = result.message
                            isBusyState = false
                            DevModeSync.refreshAllSurfaces(applicationContext, result.snapshot)
                            snackbarHostState.showSnackbar(result.message)
                        }
                    },
                    onToggleAccessibilityOnly = {
                        lifecycleScope.launch {
                            isBusyState = true
                            val result = DevModeController.toggleAccessibilityOnly(applicationContext)
                            snapshotState = result.snapshot
                            lastFeedbackState = result.message
                            isBusyState = false
                            DevModeSync.refreshAllSurfaces(applicationContext, result.snapshot)
                            snackbarHostState.showSnackbar(result.message)
                        }
                    },
                    onRestoreAccessibilityPrefChange = { enabled ->
                        AccessibilityBackupStore.setRestoreOnEnable(applicationContext, enabled)
                        refreshStateAndSurfaces()
                    },
                    onEnableWifiOnly = {
                        lifecycleScope.launch {
                            isBusyState = true
                            val result = DevModeController.enableWifiDebugOnly(applicationContext)
                            snapshotState = result.snapshot
                            lastFeedbackState = result.message
                            isBusyState = false
                            DevModeSync.refreshAllSurfaces(applicationContext, result.snapshot)
                            snackbarHostState.showSnackbar(result.message)
                        }
                    },
                    onRefresh = {
                        refreshStateAndSurfaces()
                        lifecycleScope.launch {
                            snackbarHostState.showSnackbar("Đã cập nhật trạng thái hệ thống")
                        }
                    },
                    onCopyAdbCommand = {
                        copyToClipboard(adbCommand)
                        lifecycleScope.launch {
                            snackbarHostState.showSnackbar("Đã sao chép lệnh ADB vào bộ nhớ tạm")
                        }
                    },
                    onOpenDevSettings = {
                        openDeveloperSettings()
                    },
                    onPinCompactWidget = {
                        requestPinWidget(CompactWidgetProvider::class.java, "Widget 1×1")
                    },
                    onPinStatusBarWidget = {
                        requestPinWidget(StatusBarWidgetProvider::class.java, "Widget Thanh 4×1")
                    }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching {
            contentResolver.registerContentObserver(
                Settings.Global.CONTENT_URI,
                true,
                settingsObserver
            )
            contentResolver.registerContentObserver(
                Settings.Secure.CONTENT_URI,
                true,
                settingsObserver
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStateAndSurfaces()
    }

    override fun onStop() {
        runCatching { contentResolver.unregisterContentObserver(settingsObserver) }
        super.onStop()
    }

    private fun refreshStateAndSurfaces() {
        val latest = DevModeController.readSnapshot(this)
        snapshotState = latest
        DevModeSync.refreshAllSurfaces(this, latest)
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ADB Command", text))
    }

    private fun openDeveloperSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        val launched = runCatching {
            startActivity(intent)
            true
        }.getOrDefault(false)

        if (!launched) {
            runCatching { startActivity(Intent(Settings.ACTION_SETTINGS)) }
            Toast.makeText(
                this,
                "Developer Options đang tắt — đã mở Cài đặt chung",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun requestPinWidget(providerClass: Class<*>, label: String) {
        val appWidgetManager = AppWidgetManager.getInstance(this)
        val provider = ComponentName(this, providerClass)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            val requested = appWidgetManager.requestPinAppWidget(provider, null, null)
            if (!requested) {
                Toast.makeText(
                    this,
                    "Hãy nhấn giữ màn hình chính Z Fold > Widget > DevSwitch để thêm $label",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            Toast.makeText(
                this,
                "Nhấn giữ màn hình chính > Widget > DevSwitch để thêm $label",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
