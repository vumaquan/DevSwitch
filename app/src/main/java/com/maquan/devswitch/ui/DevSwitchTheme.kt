package com.maquan.devswitch.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DevSwitchColors {
    val Background = Color(0xFF0B0F14)
    val SurfaceCard = Color(0xFF131A22)
    val SurfaceElevated = Color(0xFF1B2430)
    val BorderSubtle = Color(0xFF243040)

    val SafePrimary = Color(0xFF34D399)
    val SafeContainer = Color(0xFF0D2922)
    val SafeBorder = Color(0xFF1A5745)

    val DevPrimary = Color(0xFFFB923C)
    val DevContainer = Color(0xFF2E1A09)
    val DevBorder = Color(0xFF6B3910)

    val PartialPrimary = Color(0xFFFACC15)
    val PartialContainer = Color(0xFF2B2308)
    val PartialBorder = Color(0xFF634F10)

    val InfoBlue = Color(0xFF60A5FA)
    val InfoContainer = Color(0xFF10223A)
    val InfoBorder = Color(0xFF1E3F6B)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val DarkPalette = darkColorScheme(
    primary = DevSwitchColors.SafePrimary,
    onPrimary = Color(0xFF042016),
    secondary = DevSwitchColors.DevPrimary,
    onSecondary = Color(0xFF2B1200),
    background = DevSwitchColors.Background,
    onBackground = DevSwitchColors.TextPrimary,
    surface = DevSwitchColors.SurfaceCard,
    onSurface = DevSwitchColors.TextPrimary,
    surfaceVariant = DevSwitchColors.SurfaceElevated,
    onSurfaceVariant = DevSwitchColors.TextSecondary,
    outline = DevSwitchColors.BorderSubtle
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun DevSwitchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPalette,
        typography = AppTypography,
        content = content
    )
}
