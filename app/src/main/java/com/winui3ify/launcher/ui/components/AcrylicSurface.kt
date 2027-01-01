package com.winui3ify.launcher.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.LocalFluentSettings
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.random.Random

/** Shared Haze backdrop state provided at the launcher root so floating Acrylic overlays blur live content behind them. */
val LocalHazeState = compositionLocalOf<HazeState?> { null }

/** Cached tileable monochrome noise texture for subtle 2% Acrylic grain. */
private object AcrylicNoiseCache {
    val noiseBitmap: ImageBitmap by lazy {
        val size = 128
        val pixels = IntArray(size * size)
        val rng = Random(seed = 0x31F0A7)
        for (i in pixels.indices) {
            val luma = rng.nextInt(256)
            // Full alpha inside the texture; rendered at exact 2% alpha in the Acrylic overlay
            pixels[i] = (0xFF shl 24) or (luma shl 16) or (luma shl 8) or luma
        }
        Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
}

/**
 * True backdrop-blur WinUI 3 **Acrylic** surface strictly for floating overlays
 * (Quick Settings, Notification Center, Fluent Settings, context menus, A–Z jump overlay,
 * and the bottom floating Command Bar).
 *
 * Uses Chris Banes' Haze library (`hazeEffect`) with 20–30dp real-time backdrop blur,
 * tinted overlay, a subtle procedural 2% monochrome noise grain overlay, tight ambient elevation,
 * and WinUI 3 directional specular [fluentElevationBorder]. Falls back cleanly to solid Fluent
 * surface colors (`#202020` dark / `#F3F3F3` light) when Transparency Effects are disabled.
 */
@Composable
fun AcrylicSurface(
    modifier: Modifier = Modifier,
    shape: Shape = FluentShapes.Flyout,
    tintColor: Color = LocalFluentPalette.current.flyoutTint,
    solidFallbackColor: Color = LocalFluentPalette.current.solidSurface,
    blurRadius: Dp = 26.dp,
    elevationShadow: Dp = 4.dp,
    accentBorder: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFluentPalette.current
    val settings = LocalFluentSettings.current
    val hazeState = LocalHazeState.current
    val transparencyOn = settings.transparencyEnabled

    val noiseBrush = remember {
        ShaderBrush(
            ImageShader(
                image = AcrylicNoiseCache.noiseBitmap,
                tileModeX = TileMode.Repeated,
                tileModeY = TileMode.Repeated
            )
        )
    }

    val shadowMod = if (elevationShadow > 0.dp) {
        Modifier.shadow(
            elevation = elevationShadow,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.28f else 0.12f),
            spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.34f else 0.14f)
        )
    } else {
        Modifier
    }

    val backdropMod = if (transparencyOn && hazeState != null) {
        val style = HazeStyle(
            backgroundColor = solidFallbackColor,
            tints = listOf(HazeTint(tintColor)),
            blurRadius = blurRadius,
            noiseFactor = 0.02f,
            fallbackTint = HazeTint(solidFallbackColor)
        )
        Modifier.hazeEffect(state = hazeState, style = style) {
            blurEnabled = true
        }
    } else {
        Modifier.background(solidFallbackColor)
    }

    Box(
        modifier = modifier
            .then(shadowMod)
            .clip(shape)
            .then(backdropMod)
            .fluentElevationBorder(
                shape = shape,
                isDarkTheme = palette.isDark,
                accentHighlight = accentBorder
            )
    ) {
        if (transparencyOn) {
            // Subtle 2% monochrome procedural grain & luminosity sheen authentic to WinUI 3 Acrylic
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.045f else 0.16f),
                            Color.Transparent
                        )
                    )
                )
                drawRect(
                    brush = noiseBrush,
                    alpha = 0.02f
                )
            }
        }
        content()
    }
}

/**
 * Subtle tinted WinUI 3 **Mica** base surface for Live Tiles, icon blocks, and base cards.
 *
 * Uses soft tinted translucent glass over the live wallpaper without heavy drop shadows,
 * bordered by WinUI 3 directional specular [fluentElevationBorder]. Cleanly falls back to
 * solid Fluent `#202020` (dark) / `#F3F3F3` (light) when Transparency Effects are disabled.
 */
@Composable
fun MicaSurface(
    modifier: Modifier = Modifier,
    shape: Shape = FluentShapes.liveTile(LocalFluentSettings.current.liveTileRadiusDp),
    tintColor: Color = LocalFluentPalette.current.micaTileTint,
    solidFallbackColor: Color = LocalFluentPalette.current.solidSurface,
    accentBorder: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFluentPalette.current
    val settings = LocalFluentSettings.current
    val transparencyOn = settings.transparencyEnabled

    Box(
        modifier = modifier
            .clip(shape)
            .background(if (transparencyOn) tintColor else solidFallbackColor)
            .fluentElevationBorder(
                shape = shape,
                isDarkTheme = palette.isDark,
                accentHighlight = accentBorder
            )
    ) {
        if (transparencyOn) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.055f else 0.24f),
                            Color.Transparent,
                            palette.accent.copy(alpha = if (palette.isDark) 0.045f else 0.03f)
                        )
                    )
                )
            }
        }
        content()
    }
}
