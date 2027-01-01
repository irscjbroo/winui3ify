package com.winui3ify.launcher.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * WinUI 3 Acrylic / Mica frosted surface.
 *
 * Applies Android's hardware-accelerated [RenderEffect.createBlurEffect] to a layered luminosity
 * backdrop behind the content so foreground typography and icons stay razor sharp, finished with
 * a crisp 1px translucent hairline stroke.
 */
@Composable
fun AcrylicSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    tintColor: Color = LocalFluentPalette.current.flyoutTint,
    blurRadius: Dp = 24.dp,
    topBorderOnly: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalFluentPalette.current
    val density = LocalDensity.current
    val blurRadiusPx = with(density) { blurRadius.toPx().coerceAtLeast(1f) }
    val hairlineDp = with(density) { 1f.toDp() }
    val effectiveShape = if (topBorderOnly) RectangleShape else shape

    val borderModifier = if (topBorderOnly) {
        Modifier.drawWithContent {
            drawContent()
            drawLine(
                color = palette.hairlineStroke,
                start = Offset(0f, 0.5f),
                end = Offset(size.width, 0.5f),
                strokeWidth = 1f
            )
        }
    } else {
        Modifier.border(
            width = hairlineDp,
            color = palette.hairlineStroke,
            shape = effectiveShape
        )
    }

    Box(
        modifier = modifier
            .clip(effectiveShape)
            .then(borderModifier)
    ) {
        // Frosted Acrylic / Mica backdrop layer blurred with Android RenderEffect (API 31+, minSdk 34)
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    renderEffect = RenderEffect.createBlurEffect(
                        blurRadiusPx,
                        blurRadiusPx,
                        Shader.TileMode.CLAMP
                    ).asComposeRenderEffect()
                }
        ) {
            // Base vertical Mica luminosity sheen
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.frostHighlightTop,
                        Color.Transparent,
                        palette.frostHighlightBottom
                    )
                )
            )
            // Soft ambient Fluent top-left bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.frostHighlightTop,
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                    radius = size.maxDimension * 0.72f
                ),
                radius = size.maxDimension * 0.72f,
                center = Offset(size.width * 0.18f, size.height * 0.12f)
            )
            // Soft ambient accent bloom on opposite corner
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.frostHighlightBottom,
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.9f),
                    radius = size.maxDimension * 0.65f
                ),
                radius = size.maxDimension * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.9f)
            )
        }

        // Translucent Acrylic tint layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(tintColor)
        )

        // Sharp foreground content
        content()
    }
}
