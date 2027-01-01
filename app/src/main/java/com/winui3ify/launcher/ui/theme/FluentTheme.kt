package com.winui3ify.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class FluentPalette(
    val isDark: Boolean,
    val accent: Color,
    val accentSubtle: Color,
    val onAccent: Color,
    val taskbarTint: Color,
    val flyoutTint: Color,
    val frostHighlightTop: Color,
    val frostHighlightBottom: Color,
    val cardFill: Color,
    val cardFillActive: Color,
    val searchFill: Color,
    val hoverFill: Color,
    val hoverBorder: Color,
    val revealGlow: Color,
    val hairlineStroke: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val statusSuccess: Color,
    val statusWarning: Color,
    val statusDanger: Color
)

private val DarkFluentPalette = FluentPalette(
    isDark = true,
    accent = Color(0xFF60CDFF),
    accentSubtle = Color(0x2E60CDFF),
    onAccent = Color(0xFF001C2B),
    taskbarTint = Color(0xCC181B22),
    flyoutTint = Color(0xDC1E222B),
    frostHighlightTop = Color(0x29FFFFFF),
    frostHighlightBottom = Color(0x1460CDFF),
    cardFill = Color(0x14FFFFFF),
    cardFillActive = Color(0x24FFFFFF),
    searchFill = Color(0x1AFFFFFF),
    hoverFill = Color(0x1EFFFFFF),
    hoverBorder = Color(0x40FFFFFF),
    revealGlow = Color(0x3D60CDFF),
    hairlineStroke = Color(0x26FFFFFF),
    divider = Color(0x1AFFFFFF),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFFB8C4D4),
    textTertiary = Color(0xFF8390A2),
    statusSuccess = Color(0xFF6CCB5F),
    statusWarning = Color(0xFFFCE100),
    statusDanger = Color(0xFFFF99A4)
)

private val LightFluentPalette = FluentPalette(
    isDark = false,
    accent = Color(0xFF005FB8),
    accentSubtle = Color(0x22005FB8),
    onAccent = Color(0xFFFFFFFF),
    taskbarTint = Color(0xCCF2F5FA),
    flyoutTint = Color(0xE0F5F8FC),
    frostHighlightTop = Color(0x88FFFFFF),
    frostHighlightBottom = Color(0x24005FB8),
    cardFill = Color(0x99FFFFFF),
    cardFillActive = Color(0xCCFFFFFF),
    searchFill = Color(0xB8FFFFFF),
    hoverFill = Color(0x12000000),
    hoverBorder = Color(0x24000000),
    revealGlow = Color(0x28005FB8),
    hairlineStroke = Color(0x1F000000),
    divider = Color(0x16000000),
    textPrimary = Color(0xFF181C22),
    textSecondary = Color(0xFF525B68),
    textTertiary = Color(0xFF758090),
    statusSuccess = Color(0xFF0F7B0F),
    statusWarning = Color(0xFF9D5D00),
    statusDanger = Color(0xFFC42B1C)
)

val LocalFluentPalette = staticCompositionLocalOf { DarkFluentPalette }

private val FluentTypography = Typography(
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun WinUI3ifyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val fluentPalette = if (darkTheme) DarkFluentPalette else LightFluentPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = fluentPalette.accent,
            onPrimary = fluentPalette.onAccent,
            surface = fluentPalette.flyoutTint,
            onSurface = fluentPalette.textPrimary,
            background = Color.Transparent,
            onBackground = fluentPalette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = fluentPalette.accent,
            onPrimary = fluentPalette.onAccent,
            surface = fluentPalette.flyoutTint,
            onSurface = fluentPalette.textPrimary,
            background = Color.Transparent,
            onBackground = fluentPalette.textPrimary
        )
    }

    CompositionLocalProvider(LocalFluentPalette provides fluentPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FluentTypography,
            content = content
        )
    }
}
