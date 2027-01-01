package com.winui3ify.launcher.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * First-party Microsoft WinUI 3 / Fluent 2 motion curves and durations.
 */
object FluentMotion {
    const val ENTRANCE_DURATION_MS = 200
    const val EXIT_DURATION_MS = 140
    const val STANDARD_DURATION_MS = 180
    const val ICON_STATE_DURATION_MS = 150

    /** Fast-Out-Slow-In deceleration curve for WinUI 3 flyout entrances. */
    val EntranceEasing: Easing = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1.0f)

    /** Fast-In acceleration curve for crisp flyout dismissals. */
    val ExitEasing: Easing = CubicBezierEasing(1f, 0f, 1f, 1f)

    /** Standard Fluent curve for indicator pills, toggles, and stateful icon crossfades. */
    val StandardEasing: Easing = CubicBezierEasing(0.8f, 0.0f, 0.2f, 1.0f)
}

@Composable
fun fluentFlyoutEnter(slideDistance: Dp = 14.dp): EnterTransition {
    val slidePx = with(LocalDensity.current) { slideDistance.roundToPx() }
    return slideInVertically(
        initialOffsetY = { slidePx },
        animationSpec = tween(
            durationMillis = FluentMotion.ENTRANCE_DURATION_MS,
            easing = FluentMotion.EntranceEasing
        )
    ) + fadeIn(
        animationSpec = tween(
            durationMillis = FluentMotion.ENTRANCE_DURATION_MS,
            easing = FluentMotion.EntranceEasing
        )
    )
}

@Composable
fun fluentFlyoutExit(slideDistance: Dp = 10.dp): ExitTransition {
    val slidePx = with(LocalDensity.current) { slideDistance.roundToPx() }
    return slideOutVertically(
        targetOffsetY = { slidePx },
        animationSpec = tween(
            durationMillis = FluentMotion.EXIT_DURATION_MS,
            easing = FluentMotion.ExitEasing
        )
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = FluentMotion.EXIT_DURATION_MS,
            easing = FluentMotion.ExitEasing
        )
    )
}
