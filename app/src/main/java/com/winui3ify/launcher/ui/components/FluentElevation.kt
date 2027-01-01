package com.winui3ify.launcher.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.theme.FluentMotion
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * WinUI 3 directional specular elevation border simulating top-down light.
 *
 * - Dark mode: crisp 1dp vertical gradient with a subtle specular white highlight along the
 *   top edge fading into softer translucent sides and bottom.
 * - Light mode: crisp 1dp hairline with a subtle darker resting shadow along the bottom edge.
 */
fun Modifier.fluentElevationBorder(
    shape: Shape,
    isDarkTheme: Boolean,
    accentHighlight: Color? = null
): Modifier = drawWithContent {
    drawContent()

    val strokePx = 1.dp.toPx()
    val colors = when {
        accentHighlight != null -> listOf(
            accentHighlight.copy(alpha = 0.85f),
            accentHighlight.copy(alpha = 0.45f),
            accentHighlight.copy(alpha = 0.30f)
        )
        isDarkTheme -> listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.09f),
            Color.White.copy(alpha = 0.05f)
        )
        else -> listOf(
            Color.Black.copy(alpha = 0.06f),
            Color.Black.copy(alpha = 0.08f),
            Color.Black.copy(alpha = 0.17f)
        )
    }

    val brush = Brush.verticalGradient(
        colors = colors,
        startY = 0f,
        endY = size.height.coerceAtLeast(1f)
    )

    val outline = shape.createOutline(size, layoutDirection, this)
    drawOutline(
        outline = outline,
        brush = brush,
        style = Stroke(width = strokePx)
    )
}

/**
 * Windows 11-style 3dp active indicator pill that animates smoothly on the active tab or control.
 */
@Composable
fun FluentActiveIndicatorPill(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    activeWidth: Dp = 18.dp
) {
    val palette = LocalFluentPalette.current
    val width by animateDpAsState(
        targetValue = if (isActive) activeWidth else 0.dp,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "fluentActivePillWidth"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0f,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "fluentActivePillAlpha"
    )

    Box(
        modifier = modifier
            .width(width)
            .height(3.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(palette.accent)
    )
}
