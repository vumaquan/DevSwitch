package com.maquan.devswitch.core

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class DevStatusLevel {
    PERMISSION_MISSING,
    SAFE_OFF,
    PARTIAL_ON,
    FULL_ON
}

data class DevModeSnapshot(
    val hasWriteSecureSettings: Boolean,
    val developerModeEnabled: Boolean,
    val usbDebuggingEnabled: Boolean,
    val wifiDebuggingEnabled: Boolean,
    val waitForDebuggerEnabled: Boolean,
    val debugApp: String?,
    val verifyAdbInstallsEnabled: Boolean,
    val debugViewAttributesEnabled: Boolean,
    val accessibilityEnabled: Boolean,
    val enabledAccessibilityServices: List<String>,
    val enabledAccessibilityDisplayNames: List<String>,
    val savedAccessibilityServices: List<String>,
    val restoreAccessibilityOnEnable: Boolean,
    val isZFold8GamePadInstalled: Boolean,
    val isWifiConnected: Boolean
) {
    /**
     * True if ANY Accessibility Service (e.g., ZFold8 GamePad) is active.
     */
    val isAccessibilityActive: Boolean
        get() = accessibilityEnabled || enabledAccessibilityServices.isNotEmpty()

    /**
     * True if ANY developer, debugging, or accessibility flag that banking apps inspect is active.
     */
    val isAnyDevFlagActive: Boolean
        get() = developerModeEnabled ||
            usbDebuggingEnabled ||
            wifiDebuggingEnabled ||
            waitForDebuggerEnabled ||
            !debugApp.isNullOrBlank() ||
            debugViewAttributesEnabled ||
            isAccessibilityActive

    /**
     * True ONLY when every developer, debugging, AND accessibility flag is verified OFF (0 / empty).
     */
    val isBankingSafe: Boolean
        get() = !isAnyDevFlagActive

    /**
     * True when Developer Mode, USB Debugging, and Wireless Debugging are all active.
     */
    val isAllPrimaryOn: Boolean
        get() = developerModeEnabled && usbDebuggingEnabled && wifiDebuggingEnabled

    /**
     * True when there is at least one backed-up accessibility service (or ZFold8 GamePad installed)
     * that can be restored when turning ON.
     */
    val hasRestorableAccessibility: Boolean
        get() = savedAccessibilityServices.isNotEmpty() || isZFold8GamePadInstalled

    val statusLevel: DevStatusLevel
        get() = when {
            !hasWriteSecureSettings -> DevStatusLevel.PERMISSION_MISSING
            isBankingSafe -> DevStatusLevel.SAFE_OFF
            isAllPrimaryOn -> DevStatusLevel.FULL_ON
            else -> DevStatusLevel.PARTIAL_ON
        }
}

data class ToggleResult(
    val success: Boolean,
    val targetEnabled: Boolean,
    val snapshot: DevModeSnapshot,
    val message: String,
    val wifiWarning: Boolean = false
)

object DevModeController {
    const val KEY_DEV_MODE = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
    const val KEY_USB_DEBUG = Settings.Global.ADB_ENABLED
    const val KEY_WIFI_DEBUG = "adb_wifi_enabled"
    const val KEY_WAIT_DEBUGGER = Settings.Global.WAIT_FOR_DEBUGGER
    const val KEY_DEBUG_APP = Settings.Global.DEBUG_APP
    const val KEY_VERIFY_ADB_INSTALLS = "verifier_verify_adb_installs"
    const val KEY_DEBUG_VIEW_ATTRIBUTES = "debug_view_attributes"

    const val KEY_ACCESSIBILITY_ENABLED = Settings.Secure.ACCESSIBILITY_ENABLED
    const val KEY_ENABLED_ACCESSIBILITY_SERVICES = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES

    private val toggleMutex = Mutex()

    fun hasSecureSettingsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)
    }

    fun readSnapshot(context: Context): DevModeSnapshot {
        val cr = context.contentResolver
        val hasPermission = hasSecureSettingsPermission(context)

        val devGlobal = readGlobalInt(cr, KEY_DEV_MODE, 0) != 0
        val devSecure = readSecureInt(cr, KEY_DEV_MODE, 0) != 0

        val usbGlobal = readGlobalInt(cr, KEY_USB_DEBUG, 0) != 0
        val usbSecure = readSecureInt(cr, KEY_USB_DEBUG, 0) != 0

        val wifiDebug = readGlobalInt(cr, KEY_WIFI_DEBUG, 0) != 0
        val waitForDebugger = readGlobalInt(cr, KEY_WAIT_DEBUGGER, 0) != 0
        val debugApp = readGlobalString(cr, KEY_DEBUG_APP)?.takeIf { it.isNotBlank() }
        val verifyAdbInstalls = readGlobalInt(cr, KEY_VERIFY_ADB_INSTALLS, 1) != 0
        val debugViewAttributes = readGlobalInt(cr, KEY_DEBUG_VIEW_ATTRIBUTES, 0) != 0

        val accessibilityEnabled = readSecureInt(cr, KEY_ACCESSIBILITY_ENABLED, 0) != 0
        val enabledA11yRaw = readSecureString(cr, KEY_ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val enabledA11yServices = AccessibilityBackupStore.normalizeServiceList(enabledA11yRaw)
        val enabledA11yNames = resolveAccessibilityDisplayNames(context, enabledA11yServices)
        val savedA11yServices = AccessibilityBackupStore.getSavedServicesList(context)
        val restoreA11yOnEnable = AccessibilityBackupStore.isRestoreOnEnable(context)
        val isGamePadInstalled = isPackageInstalled(
            context,
            AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_PKG
        )

        return DevModeSnapshot(
            hasWriteSecureSettings = hasPermission,
            developerModeEnabled = devGlobal || devSecure,
            usbDebuggingEnabled = usbGlobal || usbSecure,
            wifiDebuggingEnabled = wifiDebug,
            waitForDebuggerEnabled = waitForDebugger,
            debugApp = debugApp,
            verifyAdbInstallsEnabled = verifyAdbInstalls,
            debugViewAttributesEnabled = debugViewAttributes,
            accessibilityEnabled = accessibilityEnabled,
            enabledAccessibilityServices = enabledA11yServices,
            enabledAccessibilityDisplayNames = enabledA11yNames,
            savedAccessibilityServices = savedA11yServices,
            restoreAccessibilityOnEnable = restoreA11yOnEnable,
            isZFold8GamePadInstalled = isGamePadInstalled,
            isWifiConnected = isWifiConnected(context)
        )
    }

    /**
     * Safety-first 1-tap toggle:
     * - If ANY dev/debugging/accessibility flag is ON -> thoroughly turns EVERYTHING OFF (banking-safe).
     * - Only when ALL flags are OFF -> turns Developer Mode, USB, Wi-Fi Debugging ON and restores saved Accessibility.
     */
    suspend fun toggleAll(context: Context): ToggleResult = toggleMutex.withLock {
        val current = readSnapshot(context)
        if (!current.hasWriteSecureSettings) {
            return ToggleResult(
                success = false,
                targetEnabled = false,
                snapshot = current,
                message = "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB"
            )
        }
        return if (current.isAnyDevFlagActive) {
            turnAllOffLocked(context)
        } else {
            turnAllOnLocked(context)
        }
    }

    suspend fun turnAllOff(context: Context): ToggleResult = toggleMutex.withLock {
        val current = readSnapshot(context)
        if (!current.hasWriteSecureSettings) {
            return ToggleResult(
                success = false,
                targetEnabled = false,
                snapshot = current,
                message = "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB"
            )
        }
        return turnAllOffLocked(context)
    }

    suspend fun turnAllOn(context: Context): ToggleResult = toggleMutex.withLock {
        val current = readSnapshot(context)
        if (!current.hasWriteSecureSettings) {
            return ToggleResult(
                success = false,
                targetEnabled = true,
                snapshot = current,
                message = "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB"
            )
        }
        return turnAllOnLocked(context)
    }

    /**
     * Standalone Accessibility toggle (e.g., turn ZFold8 GamePad Accessibility ON/OFF without touching Dev Mode).
     */
    suspend fun toggleAccessibilityOnly(context: Context): ToggleResult = toggleMutex.withLock {
        val current = readSnapshot(context)
        if (!current.hasWriteSecureSettings) {
            return ToggleResult(
                success = false,
                targetEnabled = false,
                snapshot = current,
                message = "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB"
            )
        }
        return withContext(Dispatchers.IO) {
            val cr = context.contentResolver
            try {
                if (current.isAccessibilityActive) {
                    backupAndDisableAccessibility(context, cr)
                    delay(140)
                    val updated = readSnapshot(context)
                    ToggleResult(
                        success = !updated.isAccessibilityActive,
                        targetEnabled = false,
                        snapshot = updated,
                        message = if (!updated.isAccessibilityActive) {
                            "Đã tắt Quyền trợ năng (đã lưu backup để bật lại)"
                        } else {
                            "Không thể tắt Quyền trợ năng"
                        }
                    )
                } else {
                    val restored = restoreAccessibilityServices(context, cr)
                    delay(150)
                    val updated = readSnapshot(context)
                    if (restored && updated.isAccessibilityActive) {
                        ToggleResult(
                            success = true,
                            targetEnabled = true,
                            snapshot = updated,
                            message = "Đã bật lại Quyền trợ năng (${updated.enabledAccessibilityDisplayNames.joinToString(", ")})"
                        )
                    } else if (!restored) {
                        ToggleResult(
                            success = false,
                            targetEnabled = true,
                            snapshot = updated,
                            message = "Chưa có dịch vụ trợ năng nào trong backup để bật lại"
                        )
                    } else {
                        ToggleResult(
                            success = false,
                            targetEnabled = true,
                            snapshot = updated,
                            message = "Không thể bật lại Quyền trợ năng — kiểm tra Cài đặt hạn chế (Restricted Settings)"
                        )
                    }
                }
            } catch (se: SecurityException) {
                ToggleResult(
                    success = false,
                    targetEnabled = false,
                    snapshot = readSnapshot(context),
                    message = "Thiếu quyền hệ thống: ${se.message ?: "SecurityException"}"
                )
            }
        }
    }

    suspend fun enableWifiDebugOnly(context: Context): ToggleResult = toggleMutex.withLock {
        val current = readSnapshot(context)
        if (!current.hasWriteSecureSettings) {
            return ToggleResult(
                success = false,
                targetEnabled = true,
                snapshot = current,
                message = "Chưa cấp quyền WRITE_SECURE_SETTINGS qua ADB"
            )
        }
        return withContext(Dispatchers.IO) {
            val cr = context.contentResolver
            try {
                if (!current.developerModeEnabled) {
                    Settings.Global.putInt(cr, KEY_DEV_MODE, 1)
                    delay(100)
                }
                Settings.Global.putInt(cr, KEY_WIFI_DEBUG, 1)
                delay(150)
                val updated = readSnapshot(context)
                if (updated.wifiDebuggingEnabled) {
                    ToggleResult(
                        success = true,
                        targetEnabled = true,
                        snapshot = updated,
                        message = "Đã bật Gỡ lỗi Wi-Fi"
                    )
                } else {
                    ToggleResult(
                        success = false,
                        targetEnabled = true,
                        snapshot = updated,
                        message = if (!updated.isWifiConnected) {
                            "Cần kết nối Wi-Fi để bật Gỡ lỗi không dây"
                        } else {
                            "Không thể bật Gỡ lỗi Wi-Fi lúc này"
                        },
                        wifiWarning = true
                    )
                }
            } catch (se: SecurityException) {
                ToggleResult(
                    success = false,
                    targetEnabled = true,
                    snapshot = readSnapshot(context),
                    message = "Thiếu quyền hệ thống: ${se.message ?: "SecurityException"}"
                )
            }
        }
    }

    private suspend fun turnAllOffLocked(context: Context): ToggleResult = withContext(Dispatchers.IO) {
        val cr = context.contentResolver
        try {
            // Pass 1: Backup & disable Accessibility Services + tear down all Dev/Debug flags
            backupAndDisableAccessibility(context, cr)
            enforceAllDevOffPass(cr)

            // Allow AdbService & AccessibilityManagerService to tear down cleanly
            delay(150)

            // Pass 2: Verify and re-enforce if any flag bounced back
            var snapshot = readSnapshot(context)
            if (snapshot.isAnyDevFlagActive) {
                disableAccessibilityOnly(cr)
                enforceAllDevOffPass(cr)
                delay(150)
                snapshot = readSnapshot(context)
            }

            if (snapshot.isBankingSafe) {
                ToggleResult(
                    success = true,
                    targetEnabled = false,
                    snapshot = snapshot,
                    message = "Đã tắt triệt để Dev, Debug & Trợ năng — An toàn ngân hàng"
                )
            } else {
                ToggleResult(
                    success = false,
                    targetEnabled = false,
                    snapshot = snapshot,
                    message = "Một số cờ hệ thống chưa tắt hoàn toàn, vui lòng kiểm tra lại"
                )
            }
        } catch (se: SecurityException) {
            ToggleResult(
                success = false,
                targetEnabled = false,
                snapshot = readSnapshot(context),
                message = "Thiếu quyền WRITE_SECURE_SETTINGS: ${se.message ?: "SecurityException"}"
            )
        }
    }

    private fun backupAndDisableAccessibility(context: Context, cr: ContentResolver) {
        val currentServices = readSecureString(cr, KEY_ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        AccessibilityBackupStore.saveServicesIfNotEmpty(context, currentServices)
        disableAccessibilityOnly(cr)
    }

    private fun disableAccessibilityOnly(cr: ContentResolver) {
        Settings.Secure.putString(cr, KEY_ENABLED_ACCESSIBILITY_SERVICES, "")
        Settings.Secure.putInt(cr, KEY_ACCESSIBILITY_ENABLED, 0)
    }

    private fun restoreAccessibilityServices(context: Context, cr: ContentResolver): Boolean {
        val saved = AccessibilityBackupStore.getSavedServicesRaw(context)
        val targetServices = when {
            saved.isNotBlank() -> saved
            isPackageInstalled(context, AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_PKG) ->
                AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_SERVICE
            else -> ""
        }
        if (targetServices.isBlank()) return false

        Settings.Secure.putString(cr, KEY_ENABLED_ACCESSIBILITY_SERVICES, targetServices)
        Settings.Secure.putInt(cr, KEY_ACCESSIBILITY_ENABLED, 1)
        return true
    }

    private fun enforceAllDevOffPass(cr: ContentResolver) {
        // 1. Disable Wireless Debugging first so wireless adbd port closes immediately
        Settings.Global.putInt(cr, KEY_WIFI_DEBUG, 0)
        // 2. Disable USB Debugging so USB adbd shuts down and sys.usb.state drops 'adb'
        Settings.Global.putInt(cr, KEY_USB_DEBUG, 0)
        // 3. Clear auxiliary debug flags checked by banking & anti-tamper SDKs
        runCatching { Settings.Global.putInt(cr, KEY_WAIT_DEBUGGER, 0) }
        runCatching { Settings.Global.putString(cr, KEY_DEBUG_APP, null) }
        runCatching {
            if (!readGlobalString(cr, KEY_DEBUG_APP).isNullOrEmpty()) {
                Settings.Global.putString(cr, KEY_DEBUG_APP, "")
            }
        }
        runCatching { Settings.Global.putInt(cr, KEY_DEBUG_VIEW_ATTRIBUTES, 0) }
        runCatching { Settings.Global.putInt(cr, KEY_VERIFY_ADB_INSTALLS, 1) }
        // 4. Disable Developer Options master flag last
        Settings.Global.putInt(cr, KEY_DEV_MODE, 0)

        // 5. Legacy Settings.Secure fallback
        runCatching { Settings.Secure.putInt(cr, KEY_USB_DEBUG, 0) }
        runCatching { Settings.Secure.putInt(cr, KEY_DEV_MODE, 0) }
    }

    private suspend fun turnAllOnLocked(context: Context): ToggleResult = withContext(Dispatchers.IO) {
        val cr = context.contentResolver
        try {
            // 1. Enable Developer Options first so Android's AdbService permits debugging flags
            Settings.Global.putInt(cr, KEY_DEV_MODE, 1)
            delay(100)

            // 2. Enable USB Debugging
            Settings.Global.putInt(cr, KEY_USB_DEBUG, 1)
            delay(80)

            // 3. Enable Wireless (Wi-Fi) Debugging
            Settings.Global.putInt(cr, KEY_WIFI_DEBUG, 1)

            // 4. Restore backed-up Accessibility Services (e.g., ZFold8 GamePad) if enabled
            val shouldRestoreA11y = AccessibilityBackupStore.isRestoreOnEnable(context)
            val attemptedA11yRestore = if (shouldRestoreA11y) {
                restoreAccessibilityServices(context, cr)
            } else {
                false
            }

            delay(160)

            var snapshot = readSnapshot(context)

            // Retry Wi-Fi Debugging once if Wi-Fi is connected (helps on One UI cold start)
            if (!snapshot.wifiDebuggingEnabled && snapshot.isWifiConnected) {
                Settings.Global.putInt(cr, KEY_WIFI_DEBUG, 1)
                delay(180)
                snapshot = readSnapshot(context)
            }

            val a11ySuffix = if (attemptedA11yRestore && snapshot.isAccessibilityActive) {
                " + Trợ năng"
            } else {
                ""
            }

            when {
                snapshot.isAllPrimaryOn -> ToggleResult(
                    success = true,
                    targetEnabled = true,
                    snapshot = snapshot,
                    message = "Đã bật Dev Mode, USB, Wi-Fi Debug$a11ySuffix"
                )
                snapshot.developerModeEnabled && snapshot.usbDebuggingEnabled && !snapshot.wifiDebuggingEnabled -> {
                    val wifiHint = if (!snapshot.isWifiConnected) {
                        "Đã bật Dev, USB$a11ySuffix (chưa bật Wi-Fi Debug vì chưa kết nối Wi-Fi)"
                    } else {
                        "Đã bật Dev, USB$a11ySuffix (Wi-Fi Debug cần xác nhận mạng tin cậy)"
                    }
                    ToggleResult(
                        success = true,
                        targetEnabled = true,
                        snapshot = snapshot,
                        message = wifiHint,
                        wifiWarning = true
                    )
                }
                else -> ToggleResult(
                    success = false,
                    targetEnabled = true,
                    snapshot = snapshot,
                    message = "Không thể bật đầy đủ chế độ Dev, kiểm tra Auto Blocker / quyền ADB"
                )
            }
        } catch (se: SecurityException) {
            ToggleResult(
                success = false,
                targetEnabled = true,
                snapshot = readSnapshot(context),
                message = "Thiếu quyền WRITE_SECURE_SETTINGS: ${se.message ?: "SecurityException"}"
            )
        }
    }

    private fun resolveAccessibilityDisplayNames(
        context: Context,
        componentStrings: List<String>
    ): List<String> {
        if (componentStrings.isEmpty()) return emptyList()

        // First collect human-readable labels directly from AccessibilityManager (no QUERY_ALL_PACKAGES needed)
        val activeLabelsById = mutableMapOf<String, String>()
        runCatching {
            val am = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
            val pm = context.packageManager
            val infos = am?.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK).orEmpty()
            for (info in infos) {
                val label = info.resolveInfo?.loadLabel(pm)?.toString()?.trim()
                val svcInfo = info.resolveInfo?.serviceInfo
                if (!label.isNullOrBlank() && svcInfo != null) {
                    val full = "${svcInfo.packageName}/${svcInfo.name}"
                    val short = ComponentName(svcInfo.packageName, svcInfo.name).flattenToShortString()
                    activeLabelsById[full] = label
                    activeLabelsById[short] = label
                    activeLabelsById[svcInfo.packageName] = label
                }
            }
        }

        return componentStrings.map { raw ->
            val pkg = raw.substringBefore('/')
            activeLabelsById[raw]
                ?: activeLabelsById[pkg]
                ?: formatServiceFallbackName(context, raw)
        }.distinct()
    }

    fun formatServiceFallbackName(context: Context, rawComponent: String): String {
        val pkg = rawComponent.substringBefore('/')
        if (pkg == AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_PKG) {
            return "ZFold8 GamePad"
        }
        val appLabel = runCatching {
            val appInfo = context.packageManager.getApplicationInfo(pkg, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        }.getOrNull()
        if (!appLabel.isNullOrBlank()) return appLabel

        val serviceShort = rawComponent.substringAfterLast('.').ifBlank { pkg }
        return serviceShort
    }

    private fun readGlobalInt(cr: ContentResolver, key: String, defaultValue: Int): Int {
        return runCatching { Settings.Global.getInt(cr, key, defaultValue) }.getOrDefault(defaultValue)
    }

    private fun readSecureInt(cr: ContentResolver, key: String, defaultValue: Int): Int {
        return runCatching { Settings.Secure.getInt(cr, key, defaultValue) }.getOrDefault(defaultValue)
    }

    private fun readGlobalString(cr: ContentResolver, key: String): String? {
        return runCatching { Settings.Global.getString(cr, key) }.getOrNull()
    }

    private fun readSecureString(cr: ContentResolver, key: String): String? {
        return runCatching { Settings.Secure.getString(cr, key) }.getOrNull()
    }
}
