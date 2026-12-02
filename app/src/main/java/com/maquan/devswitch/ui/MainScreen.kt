package com.maquan.devswitch.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maquan.devswitch.core.DevModeSnapshot
import com.maquan.devswitch.core.DevStatusLevel

@Composable
fun MainScreen(
    snapshot: DevModeSnapshot,
    isBusy: Boolean,
    lastFeedback: String?,
    adbGrantCommand: String,
    snackbarHostState: SnackbarHostState,
    onToggleAll: () -> Unit,
    onToggleAccessibilityOnly: () -> Unit,
    onRestoreAccessibilityPrefChange: (Boolean) -> Unit,
    onEnableWifiOnly: () -> Unit,
    onRefresh: () -> Unit,
    onCopyAdbCommand: () -> Unit,
    onOpenDevSettings: () -> Unit,
    onPinCompactWidget: () -> Unit,
    onPinStatusBarWidget: () -> Unit
) {
    Scaffold(
        containerColor = DevSwitchColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isUnfoldedWide = maxWidth >= 600.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isUnfoldedWide) 24.dp else 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TopHeader(
                    snapshot = snapshot,
                    isUnfoldedWide = isUnfoldedWide,
                    onRefresh = onRefresh
                )

                if (isUnfoldedWide) {
                    // Galaxy Z Fold 8 Unfolded Main Screen: balanced 2-pane layout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HeroToggleCard(
                                snapshot = snapshot,
                                isBusy = isBusy,
                                lastFeedback = lastFeedback,
                                onToggleAll = onToggleAll,
                                onEnableWifiOnly = onEnableWifiOnly
                            )
                            WidgetShortcutsCard(
                                onPinCompactWidget = onPinCompactWidget,
                                onPinStatusBarWidget = onPinStatusBarWidget,
                                onOpenDevSettings = onOpenDevSettings
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (!snapshot.hasWriteSecureSettings) {
                                SetupPermissionCard(
                                    adbGrantCommand = adbGrantCommand,
                                    onCopyAdbCommand = onCopyAdbCommand,
                                    onRefresh = onRefresh
                                )
                            }
                            DiagnosticsCard(
                                snapshot = snapshot,
                                isBusy = isBusy,
                                onToggleAccessibilityOnly = onToggleAccessibilityOnly,
                                onRestoreAccessibilityPrefChange = onRestoreAccessibilityPrefChange
                            )
                            if (snapshot.hasWriteSecureSettings) {
                                PermissionReadyBanner(
                                    adbGrantCommand = adbGrantCommand,
                                    onCopyAdbCommand = onCopyAdbCommand
                                )
                            }
                        }
                    }
                } else {
                    // Galaxy Z Fold 8 Cover Screen: single-column thumb-friendly layout
                    if (!snapshot.hasWriteSecureSettings) {
                        SetupPermissionCard(
                            adbGrantCommand = adbGrantCommand,
                            onCopyAdbCommand = onCopyAdbCommand,
                            onRefresh = onRefresh
                        )
                    }
                    HeroToggleCard(
                        snapshot = snapshot,
                        isBusy = isBusy,
                        lastFeedback = lastFeedback,
                        onToggleAll = onToggleAll,
                        onEnableWifiOnly = onEnableWifiOnly
                    )
                    DiagnosticsCard(
                        snapshot = snapshot,
                        isBusy = isBusy,
                        onToggleAccessibilityOnly = onToggleAccessibilityOnly,
                        onRestoreAccessibilityPrefChange = onRestoreAccessibilityPrefChange
                    )
                    WidgetShortcutsCard(
                        onPinCompactWidget = onPinCompactWidget,
                        onPinStatusBarWidget = onPinStatusBarWidget,
                        onOpenDevSettings = onOpenDevSettings
                    )
                    if (snapshot.hasWriteSecureSettings) {
                        PermissionReadyBanner(
                            adbGrantCommand = adbGrantCommand,
                            onCopyAdbCommand = onCopyAdbCommand
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun TopHeader(
    snapshot: DevModeSnapshot,
    isUnfoldedWide: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DevSwitch",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DevSwitchColors.TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DevSwitchColors.SurfaceElevated,
                    border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle)
                ) {
                    Text(
                        text = if (isUnfoldedWide) "Z Fold Main" else "Z Fold",
                        style = MaterialTheme.typography.labelMedium,
                        color = DevSwitchColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = if (snapshot.isBankingSafe) {
                    "Trạng thái sạch • Không có cờ Dev / Debug / Trợ năng"
                } else {
                    "Đang bật cờ nhà phát triển hoặc quyền trợ năng"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DevSwitchColors.TextSecondary
            )
        }

        Surface(
            shape = CircleShape,
            color = DevSwitchColors.SurfaceCard,
            border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .clickable(onClick = onRefresh)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Làm mới trạng thái",
                    tint = DevSwitchColors.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroToggleCard(
    snapshot: DevModeSnapshot,
    isBusy: Boolean,
    lastFeedback: String?,
    onToggleAll: () -> Unit,
    onEnableWifiOnly: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    val accentColor by animateColorAsState(
        targetValue = when (snapshot.statusLevel) {
            DevStatusLevel.SAFE_OFF -> DevSwitchColors.SafePrimary
            DevStatusLevel.FULL_ON -> DevSwitchColors.DevPrimary
            DevStatusLevel.PARTIAL_ON -> DevSwitchColors.PartialPrimary
            DevStatusLevel.PERMISSION_MISSING -> DevSwitchColors.InfoBlue
        },
        animationSpec = tween(260),
        label = "accentColor"
    )

    val cardBg by animateColorAsState(
        targetValue = when (snapshot.statusLevel) {
            DevStatusLevel.SAFE_OFF -> DevSwitchColors.SafeContainer
            DevStatusLevel.FULL_ON -> DevSwitchColors.DevContainer
            DevStatusLevel.PARTIAL_ON -> DevSwitchColors.PartialContainer
            DevStatusLevel.PERMISSION_MISSING -> DevSwitchColors.InfoContainer
        },
        animationSpec = tween(260),
        label = "cardBg"
    )

    val cardBorder by animateColorAsState(
        targetValue = when (snapshot.statusLevel) {
            DevStatusLevel.SAFE_OFF -> DevSwitchColors.SafeBorder
            DevStatusLevel.FULL_ON -> DevSwitchColors.DevBorder
            DevStatusLevel.PARTIAL_ON -> DevSwitchColors.PartialBorder
            DevStatusLevel.PERMISSION_MISSING -> DevSwitchColors.InfoBorder
        },
        animationSpec = tween(260),
        label = "cardBorder"
    )

    val buttonScale by animateFloatAsState(
        targetValue = if (isBusy) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btnScale"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Status Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when (snapshot.statusLevel) {
                            DevStatusLevel.SAFE_OFF -> Icons.Rounded.Shield
                            DevStatusLevel.FULL_ON -> Icons.Rounded.Code
                            DevStatusLevel.PARTIAL_ON -> Icons.Rounded.Warning
                            DevStatusLevel.PERMISSION_MISSING -> Icons.Rounded.Lock
                        },
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (snapshot.statusLevel) {
                            DevStatusLevel.SAFE_OFF -> "AN TOÀN NGÂN HÀNG"
                            DevStatusLevel.FULL_ON -> if (snapshot.isAccessibilityActive) {
                                "DEV + TRỢ NĂNG ĐANG BẬT"
                            } else {
                                "DEV MODE ĐANG BẬT"
                            }
                            DevStatusLevel.PARTIAL_ON -> if (snapshot.isAccessibilityActive && !snapshot.developerModeEnabled) {
                                "QUYỀN TRỢ NĂNG ĐANG BẬT"
                            } else {
                                "CÒN CỜ BẢO MẬT ĐANG MỞ"
                            }
                            DevStatusLevel.PERMISSION_MISSING -> "CHƯA CẤP QUYỀN ADB"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Giant Tactile 1-Tap Circular Master Button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .scale(buttonScale)
                    .size(164.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.24f),
                                accentColor.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        width = 2.5.dp,
                        color = accentColor.copy(alpha = 0.85f),
                        shape = CircleShape
                    )
                    .clickable(enabled = !isBusy) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleAll()
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            color = accentColor,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Bật tắt chế độ Dev và Trợ năng",
                            tint = accentColor,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            isBusy -> "ĐANG XỬ LÝ"
                            !snapshot.hasWriteSecureSettings -> "CẤP QUYỀN"
                            snapshot.isAnyDevFlagActive -> "TẮT TRIỆT ĐỂ"
                            else -> "BẬT TẤT CẢ"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DevSwitchColors.TextPrimary,
                        letterSpacing = 0.6.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = when (snapshot.statusLevel) {
                    DevStatusLevel.SAFE_OFF ->
                        "Developer Mode, USB, Wi-Fi Debug & Quyền trợ năng (ZFold8 GamePad) đều đang TẮT sạch — an toàn mở MB Bank và các app ngân hàng."
                    DevStatusLevel.FULL_ON ->
                        "Dev Mode + Debugging đang BẬT. Nhấn 1 chạm để tắt triệt để (tự sao lưu Trợ năng để bật lại sau)."
                    DevStatusLevel.PARTIAL_ON -> if (snapshot.isAccessibilityActive && !snapshot.developerModeEnabled) {
                        val names = snapshot.enabledAccessibilityDisplayNames.joinToString(", ")
                            .ifBlank { "Dịch vụ trợ năng" }
                        "Đang bật Quyền trợ năng ($names) — app ngân hàng như MB Bank sẽ cảnh báo. Nhấn 1 chạm để tắt sạch."
                    } else {
                        "Phát hiện cờ nhà phát triển / trợ năng vẫn đang bật. Nhấn 1 chạm để tắt sạch về trạng thái an toàn."
                    }
                    DevStatusLevel.PERMISSION_MISSING ->
                        "Thực hiện lệnh ADB 1 lần duy nhất bên dưới để kích hoạt nút bật/tắt 1 chạm."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DevSwitchColors.TextSecondary,
                textAlign = TextAlign.Center
            )

            // Quick pill to re-enable Wi-Fi Debugging if Dev Mode is ON but Wi-Fi Debug dropped
            if (snapshot.hasWriteSecureSettings &&
                snapshot.developerModeEnabled &&
                !snapshot.wifiDebuggingEnabled
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onEnableWifiOnly,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = accentColor
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (snapshot.isWifiConnected) {
                            "Bật lại Wi-Fi Debugging"
                        } else {
                            "Wi-Fi đang ngắt — kết nối Wi-Fi để bật"
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (!lastFeedback.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = lastFeedback,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DiagnosticsCard(
    snapshot: DevModeSnapshot,
    isBusy: Boolean,
    onToggleAccessibilityOnly: () -> Unit,
    onRestoreAccessibilityPrefChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DevSwitchColors.SurfaceCard,
        border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kiểm tra cờ bảo mật ngân hàng",
                    style = MaterialTheme.typography.titleMedium,
                    color = DevSwitchColors.TextPrimary
                )
                StatusMiniBadge(
                    text = if (snapshot.isBankingSafe) "SẠCH 100%" else "ĐANG MỞ",
                    isSafe = snapshot.isBankingSafe
                )
            }

            HorizontalDivider(color = DevSwitchColors.BorderSubtle)

            val a11ySubtitle = when {
                snapshot.enabledAccessibilityDisplayNames.isNotEmpty() ->
                    "Đang bật: ${snapshot.enabledAccessibilityDisplayNames.joinToString(", ")}"
                snapshot.accessibilityEnabled ->
                    "accessibility_enabled = 1"
                snapshot.savedAccessibilityServices.isNotEmpty() ->
                    "Đã tắt • Backup sẵn ${snapshot.savedAccessibilityServices.size} dịch vụ để bật lại"
                snapshot.isZFold8GamePadInstalled ->
                    "Đã tắt • Sẵn sàng bật lại ZFold8 GamePad"
                else ->
                    "enabled_accessibility_services = trống"
            }

            DiagnosticRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = "Quyền trợ năng (Accessibility)",
                subtitle = a11ySubtitle,
                isFlagActive = snapshot.isAccessibilityActive
            )

            // Quick standalone control for ZFold8 GamePad / Accessibility
            if (snapshot.hasWriteSecureSettings) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DevSwitchColors.SurfaceElevated,
                    border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tự bật lại Trợ năng khi bấm BẬT",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = DevSwitchColors.TextPrimary
                                )
                                Text(
                                    text = "Khôi phục ZFold8 GamePad tự động",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Normal,
                                    color = DevSwitchColors.TextMuted
                                )
                            }
                            Switch(
                                checked = snapshot.restoreAccessibilityOnEnable,
                                onCheckedChange = onRestoreAccessibilityPrefChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF042016),
                                    checkedTrackColor = DevSwitchColors.SafePrimary
                                )
                            )
                        }

                        if (snapshot.isAccessibilityActive || snapshot.hasRestorableAccessibility) {
                            OutlinedButton(
                                onClick = onToggleAccessibilityOnly,
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (snapshot.isAccessibilityActive) {
                                        DevSwitchColors.DevBorder
                                    } else {
                                        DevSwitchColors.SafeBorder
                                    }
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (snapshot.isAccessibilityActive) {
                                        DevSwitchColors.DevPrimary
                                    } else {
                                        DevSwitchColors.SafePrimary
                                    }
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccessibilityNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (snapshot.isAccessibilityActive) {
                                        "Chỉ tắt Quyền trợ năng (giữ nguyên Dev)"
                                    } else {
                                        "Chỉ bật lại Trợ năng (ZFold8 GamePad)"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            DiagnosticRow(
                icon = Icons.Rounded.Code,
                title = "Developer Mode",
                subtitle = "development_settings_enabled",
                isFlagActive = snapshot.developerModeEnabled
            )
            DiagnosticRow(
                icon = Icons.Rounded.Usb,
                title = "USB Debugging",
                subtitle = "adb_enabled (Global & Secure)",
                isFlagActive = snapshot.usbDebuggingEnabled
            )
            DiagnosticRow(
                icon = Icons.Rounded.Wifi,
                title = "Wi-Fi Debugging",
                subtitle = if (snapshot.isWifiConnected) {
                    "adb_wifi_enabled • Wi-Fi đã kết nối"
                } else {
                    "adb_wifi_enabled • Chưa kết nối Wi-Fi"
                },
                isFlagActive = snapshot.wifiDebuggingEnabled
            )
            DiagnosticRow(
                icon = Icons.Rounded.Shield,
                title = "Wait For Debugger / Debug App",
                subtitle = snapshot.debugApp?.let { "debug_app: $it" }
                    ?: "wait_for_debugger = 0, debug_app = null",
                isFlagActive = snapshot.waitForDebuggerEnabled || !snapshot.debugApp.isNullOrBlank()
            )
            DiagnosticRow(
                icon = Icons.Rounded.CheckCircle,
                title = "Xác minh cài đặt ADB",
                subtitle = "verifier_verify_adb_installs",
                isFlagActive = !snapshot.verifyAdbInstallsEnabled,
                safeLabel = "BẬT (1)",
                activeLabel = "TẮT (0)"
            )
        }
    }
}

@Composable
private fun DiagnosticRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isFlagActive: Boolean,
    safeLabel: String = "OFF (0)",
    activeLabel: String = "ON (1)"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isFlagActive) DevSwitchColors.DevContainer else DevSwitchColors.SafeContainer
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFlagActive) DevSwitchColors.DevPrimary else DevSwitchColors.SafePrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = DevSwitchColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Normal,
                color = DevSwitchColors.TextMuted
            )
        }

        StatusMiniBadge(
            text = if (isFlagActive) activeLabel else safeLabel,
            isSafe = !isFlagActive
        )
    }
}

@Composable
private fun StatusMiniBadge(text: String, isSafe: Boolean) {
    val color = if (isSafe) DevSwitchColors.SafePrimary else DevSwitchColors.DevPrimary
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun WidgetShortcutsCard(
    onPinCompactWidget: () -> Unit,
    onPinStatusBarWidget: () -> Unit,
    onOpenDevSettings: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DevSwitchColors.SurfaceCard,
        border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Widget màn hình chính Z Fold 8",
                style = MaterialTheme.typography.titleMedium,
                color = DevSwitchColors.TextPrimary
            )
            Text(
                text = "Ghim nhanh lên màn hình ngoài (Cover) hoặc màn hình chính (Main), hoặc thêm ô \"Dev Mode\" trong thanh Cài đặt nhanh (Quick Panel).",
                style = MaterialTheme.typography.bodyMedium,
                color = DevSwitchColors.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onPinCompactWidget,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DevSwitchColors.SafePrimary,
                        contentColor = Color(0xFF042016)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Widget 1×1",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onPinStatusBarWidget,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DevSwitchColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Thanh 4×1",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenDevSettings,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DevSwitchColors.TextSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mở Cài đặt nhà phát triển hệ thống")
            }
        }
    }
}

@Composable
private fun SetupPermissionCard(
    adbGrantCommand: String,
    onCopyAdbCommand: () -> Unit,
    onRefresh: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DevSwitchColors.InfoContainer,
        border = BorderStroke(1.dp, DevSwitchColors.InfoBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = DevSwitchColors.InfoBlue,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Cấp quyền hệ thống 1 lần duy nhất",
                    style = MaterialTheme.typography.titleMedium,
                    color = DevSwitchColors.TextPrimary
                )
            }

            Text(
                text = "App không dùng Root, Shizuku hay Trợ năng (Accessibility) để tránh bị app ngân hàng cảnh báo. Chỉ cần cấp quyền WRITE_SECURE_SETTINGS 1 lần qua máy tính — quyền sẽ giữ vĩnh viễn kể cả khi tắt Dev Mode và khởi động lại máy.",
                style = MaterialTheme.typography.bodyMedium,
                color = DevSwitchColors.TextSecondary
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DevSwitchColors.Background,
                border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = adbGrantCommand,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = DevSwitchColors.InfoBlue,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = "Lưu ý trên Samsung One UI: Nếu máy bật Trình tự động chặn (Auto Blocker), hãy tạm tắt khi cắm cáp cấp quyền lần đầu rồi bật lại bình thường.",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Normal,
                color = DevSwitchColors.TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCopyAdbCommand,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DevSwitchColors.InfoBlue,
                        contentColor = Color(0xFF06162A)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sao chép lệnh", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DevSwitchColors.InfoBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DevSwitchColors.TextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kiểm tra lại")
                }
            }
        }
    }
}

@Composable
private fun PermissionReadyBanner(
    adbGrantCommand: String,
    onCopyAdbCommand: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DevSwitchColors.SurfaceCard,
        border = BorderStroke(1.dp, DevSwitchColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = DevSwitchColors.SafePrimary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WRITE_SECURE_SETTINGS: Đã sẵn sàng",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = DevSwitchColors.TextPrimary
                )
                Text(
                    text = "Không Root • Không Shizuku • Không Accessibility",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Normal,
                    color = DevSwitchColors.TextMuted
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DevSwitchColors.SurfaceElevated,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCopyAdbCommand)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Sao chép lệnh ADB: $adbGrantCommand",
                    tint = DevSwitchColors.TextSecondary,
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        }
    }
}
