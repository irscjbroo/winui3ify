package com.winui3ify.launcher.ui.theme

import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winui3ify.launcher.R
import com.winui3ify.launcher.data.FluentSettingsState
import java.io.File

/**
 * Strict Microsoft Fluent 2 nested corner-radius hierarchy.
 * - Floating flyouts, dialogs, context menus, command bar: 8dp
 * - Inner controls (QS tiles, search input, toggles, sliders, list rows): 4dp
 * - Live Tiles: user-configurable slider (default 6dp)
 */
object FluentShapes {
    val Flyout = RoundedCornerShape(8.dp)
    val Control = RoundedCornerShape(4.dp)

    fun liveTile(radiusDp: Float): RoundedCornerShape = RoundedCornerShape(radiusDp.dp)
}

@Immutable
data class FluentPalette(
    val isDark: Boolean,
    val accent: Color,
    val accentSubtle: Color,
    val onAccent: Color,
    val solidSurface: Color,
    val solidCardSurface: Color,
    val flyoutTint: Color,
    val dockTint: Color,
    val micaTileTint: Color,
    val micaTileAccentTint: Color,
    val micaBackdropTint: Color,
    val cardFill: Color,
    val cardFillActive: Color,
    val searchFill: Color,
    val hoverFill: Color,
    val hoverBorder: Color,
    val revealHaloSurface: Color,
    val revealHaloBorder: Color,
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
    accentSubtle = Color(0x3060CDFF),
    onAccent = Color(0xFF001C2B),
    solidSurface = Color(0xFF202020),
    solidCardSurface = Color(0xFF2B2B2B),
    flyoutTint = Color(0xBF202020),
    dockTint = Color(0xBA1E1E1E),
    micaTileTint = Color(0x94202020),
    micaTileAccentTint = Color(0xA6132B40),
    micaBackdropTint = Color(0x2814161B),
    cardFill = Color(0x14FFFFFF),
    cardFillActive = Color(0x24FFFFFF),
    searchFill = Color(0x9E222222),
    hoverFill = Color(0x1AFFFFFF),
    hoverBorder = Color(0x3DFFFFFF),
    revealHaloSurface = Color(0x2E60CDFF),
    revealHaloBorder = Color(0x99FFFFFF),
    hairlineStroke = Color(0x24FFFFFF),
    divider = Color(0x1AFFFFFF),
    textPrimary = Color(0xFFF6F6F6),
    textSecondary = Color(0xFFC2C6CC),
    textTertiary = Color(0xFF8C929C),
    statusSuccess = Color(0xFF6CCB5F),
    statusWarning = Color(0xFFFCE100),
    statusDanger = Color(0xFFFF99A4)
)

private val LightFluentPalette = FluentPalette(
    isDark = false,
    accent = Color(0xFF005FB8),
    accentSubtle = Color(0x24005FB8),
    onAccent = Color(0xFFFFFFFF),
    solidSurface = Color(0xFFF3F3F3),
    solidCardSurface = Color(0xFFFFFFFF),
    flyoutTint = Color(0xCCF3F3F3),
    dockTint = Color(0xC7F3F3F3),
    micaTileTint = Color(0xABF3F3F3),
    micaTileAccentTint = Color(0xB8DCEBF9),
    micaBackdropTint = Color(0x1AF3F3F3),
    cardFill = Color(0xADFFFFFF),
    cardFillActive = Color(0xE0FFFFFF),
    searchFill = Color(0xC7FFFFFF),
    hoverFill = Color(0x10000000),
    hoverBorder = Color(0x24000000),
    revealHaloSurface = Color(0x22005FB8),
    revealHaloBorder = Color(0x70005FB8),
    hairlineStroke = Color(0x1C000000),
    divider = Color(0x14000000),
    textPrimary = Color(0xFF1A1A1A),
    textSecondary = Color(0xFF545860),
    textTertiary = Color(0xFF767B84),
    statusSuccess = Color(0xFF0F7B0F),
    statusWarning = Color(0xFF9D5D00),
    statusDanger = Color(0xFFC42B1C)
)

val LocalFluentPalette = staticCompositionLocalOf { DarkFluentPalette }
val LocalFluentSettings = staticCompositionLocalOf { FluentSettingsState() }

val SelawikFontFamily: FontFamily = FontFamily(
    Font(R.font.selawik_light, weight = FontWeight.Light),
    Font(R.font.selawik_regular, weight = FontWeight.Normal),
    Font(R.font.selawik_semibold, weight = FontWeight.Medium),
    Font(R.font.selawik_semibold, weight = FontWeight.SemiBold),
    Font(R.font.selawik_bold, weight = FontWeight.Bold)
)

fun buildFluentTypography(fontFamily: FontFamily): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 24.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 18.sp
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 15.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp
    )
)

/** Apply tabular numerals (`tnum`) so live clock, battery, and CPU/RAM digits never jitter. */
fun TextStyle.tabularNums(): TextStyle = copy(fontFeatureSettings = "tnum")

@Composable
fun WinUI3ifyTheme(
    fluentSettings: FluentSettingsState = FluentSettingsState(),
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val fluentPalette = if (darkTheme) DarkFluentPalette else LightFluentPalette

    val activeFontFamily = remember(fluentSettings.customFontPath) {
        val path = fluentSettings.customFontPath
        if (path != null) {
            runCatching {
                val file = File(path)
                if (file.exists()) {
                    FontFamily(Typeface.createFromFile(file))
                } else {
                    SelawikFontFamily
                }
            }.getOrDefault(SelawikFontFamily)
        } else {
            SelawikFontFamily
        }
    }

    val typography = remember(activeFontFamily) {
        buildFluentTypography(activeFontFamily)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = fluentPalette.accent,
            onPrimary = fluentPalette.onAccent,
            surface = fluentPalette.solidSurface,
            onSurface = fluentPalette.textPrimary,
            background = Color.Transparent,
            onBackground = fluentPalette.textPrimary
        )
    } else {
        lightColorScheme(
            primary = fluentPalette.accent,
            onPrimary = fluentPalette.onAccent,
            surface = fluentPalette.solidSurface,
            onSurface = fluentPalette.textPrimary,
            background = Color.Transparent,
            onBackground = fluentPalette.textPrimary
        )
    }

    CompositionLocalProvider(
        LocalFluentPalette provides fluentPalette,
        LocalFluentSettings provides fluentSettings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
