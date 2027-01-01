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
    val tileTint: Color,
    val tileTintAccent: Color,
    val dockTint: Color,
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
    accentSubtle = Color(0x3360CDFF),
    onAccent = Color(0xFF001C2B),
    taskbarTint = Color(0xCC181B22),
    flyoutTint = Color(0xE01B1F28),
    tileTint = Color(0x9E191E28),
    tileTintAccent = Color(0xAD112D44),
    dockTint = Color(0xD4171B24),
    frostHighlightTop = Color(0x30FFFFFF),
    frostHighlightBottom = Color(0x1C60CDFF),
    cardFill = Color(0x17FFFFFF),
    cardFillActive = Color(0x28FFFFFF),
    searchFill = Color(0xA6191E28),
    hoverFill = Color(0x22FFFFFF),
    hoverBorder = Color(0x4DFFFFFF),
    revealGlow = Color(0x4460CDFF),
    hairlineStroke = Color(0x2EFFFFFF),
    divider = Color(0x1DFFFFFF),
    textPrimary = Color(0xFFF6F8FB),
    textSecondary = Color(0xFFBCC8D8),
    textTertiary = Color(0xFF8896A8),
    statusSuccess = Color(0xFF6CCB5F),
    statusWarning = Color(0xFFFCE100),
    statusDanger = Color(0xFFFF99A4)
)

private val LightFluentPalette = FluentPalette(
    isDark = false,
    accent = Color(0xFF005FB8),
    accentSubtle = Color(0x26005FB8),
    onAccent = Color(0xFFFFFFFF),
    taskbarTint = Color(0xCCF2F5FA),
    flyoutTint = Color(0xE8F4F7FC),
    tileTint = Color(0xB3F4F7FC),
    tileTintAccent = Color(0xBDDCEBF9),
    dockTint = Color(0xDCF3F6FB),
    frostHighlightTop = Color(0x99FFFFFF),
    frostHighlightBottom = Color(0x28005FB8),
    cardFill = Color(0xA6FFFFFF),
    cardFillActive = Color(0xD9FFFFFF),
    searchFill = Color(0xC7FFFFFF),
    hoverFill = Color(0x14000000),
    hoverBorder = Color(0x2B000000),
    revealGlow = Color(0x2B005FB8),
    hairlineStroke = Color(0x24000000),
    divider = Color(0x18000000),
    textPrimary = Color(0xFF161A20),
    textSecondary = Color(0xFF4D5663),
    textTertiary = Color(0xFF727D8E),
    statusSuccess = Color(0xFF0F7B0F),
    statusWarning = Color(0xFF9D5D00),
    statusDanger = Color(0xFFC42B1C)
)

val LocalFluentPalette = staticCompositionLocalOf { DarkFluentPalette }

private val FluentTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 24.sp,
        lineHeight = 28.sp
    ),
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
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 15.sp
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
