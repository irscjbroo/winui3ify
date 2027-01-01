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
import com.winui3ify.launcher.data.AppThemeMode
import com.winui3ify.launcher.data.FluentSettingsState
import java.io.File

/**
 * Strict Microsoft Fluent 2 nested corner-radius hierarchy.
 * - Floating flyouts, dialogs, context menus: 8dp
 * - Windows 11 Search TextBox: 6dp
 * - Inner controls (QS tiles, switches, list rows, cards): 4dp
 * - Live Tiles: user-configurable slider (default 6dp)
 */
object FluentShapes {
    val Flyout = RoundedCornerShape(8.dp)
    val DockedBar = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
    val SearchBox = RoundedCornerShape(6.dp)
    val Control = RoundedCornerShape(4.dp)
    val PillSlider = RoundedCornerShape(50)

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
    val footerSurface: Color,
    val allAppsScrim: Color,
    val micaTileTint: Color,
    val micaTileAccentTint: Color,
    val micaBackdropTint: Color,
    val cardFill: Color,
    val cardFillActive: Color,
    val inactiveTileFill: Color,
    val searchFill: Color,
    val searchRestUnderline: Color,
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

/**
 * Microsoft WinUI 3 / Surface Duo 12L cool dark-slate Fluent palette.
 */
private val DarkFluentPalette = FluentPalette(
    isDark = true,
    accent = Color(0xFF60CDFF),
    accentSubtle = Color(0x3060CDFF),
    onAccent = Color(0xFF12161E),
    solidSurface = Color(0xFF1C212B),
    solidCardSurface = Color(0xFF2B313E),
    flyoutTint = Color(0xD9202632),
    dockTint = Color(0xCC1C212B),
    footerSurface = Color(0xFF141820),
    allAppsScrim = Color(0xC4171C26),
    micaTileTint = Color(0xBD1C212B),
    micaTileAccentTint = Color(0xCC14293F),
    micaBackdropTint = Color(0x1E141822),
    cardFill = Color(0xE62B313E),
    cardFillActive = Color(0x2BFFFFFF),
    inactiveTileFill = Color(0xFF2C3240),
    searchFill = Color(0xE02B313E),
    searchRestUnderline = Color(0x47FFFFFF),
    hoverFill = Color(0x1AFFFFFF),
    hoverBorder = Color(0x38FFFFFF),
    revealHaloSurface = Color(0x2E60CDFF),
    revealHaloBorder = Color(0x99FFFFFF),
    hairlineStroke = Color(0x22FFFFFF),
    divider = Color(0x1CFFFFFF),
    textPrimary = Color(0xFFF6F8FC),
    textSecondary = Color(0xFFBDC6D6),
    textTertiary = Color(0xFF8893A6),
    statusSuccess = Color(0xFF6CCB5F),
    statusWarning = Color(0xFFFCE100),
    statusDanger = Color(0xFFFF99A4)
)

/**
 * Crisp Windows 11 frosted Light Mode Fluent palette.
 */
private val LightFluentPalette = FluentPalette(
    isDark = false,
    accent = Color(0xFF0067C0),
    accentSubtle = Color(0x220067C0),
    onAccent = Color(0xFFFFFFFF),
    solidSurface = Color(0xFFF3F5F9),
    solidCardSurface = Color(0xFFFFFFFF),
    flyoutTint = Color(0xDFF4F7FB),
    dockTint = Color(0xD9F2F5FA),
    footerSurface = Color(0xFFE7ECF3),
    allAppsScrim = Color(0xD4F1F4F9),
    micaTileTint = Color(0xC7F5F7FB),
    micaTileAccentTint = Color(0xD4DCEBF9),
    micaBackdropTint = Color(0x18EFF3F8),
    cardFill = Color(0xEBFFFFFF),
    cardFillActive = Color(0xF5FFFFFF),
    inactiveTileFill = Color(0xFFE6EBF3),
    searchFill = Color(0xF2FFFFFF),
    searchRestUnderline = Color(0x42000000),
    hoverFill = Color(0x0E000000),
    hoverBorder = Color(0x24000000),
    revealHaloSurface = Color(0x220067C0),
    revealHaloBorder = Color(0x700067C0),
    hairlineStroke = Color(0x1A000000),
    divider = Color(0x16000000),
    textPrimary = Color(0xFF141820),
    textSecondary = Color(0xFF4F5765),
    textTertiary = Color(0xFF727B8C),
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

/** Apply tabular numerals (`tnum`) so live clock, battery, slider %, and CPU/RAM digits never jitter. */
fun TextStyle.tabularNums(): TextStyle = copy(fontFeatureSettings = "tnum")

@Composable
fun resolveIsDarkTheme(themeMode: AppThemeMode): Boolean {
    return when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }
}

@Composable
fun WinUI3ifyTheme(
    fluentSettings: FluentSettingsState = FluentSettingsState(),
    darkTheme: Boolean = resolveIsDarkTheme(fluentSettings.themeMode),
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
