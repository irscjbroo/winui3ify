package com.winui3ify.launcher.ui.components

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Crisp WinUI 3-calibrated Android haptic ticks using [HapticFeedbackConstants.CLOCK_TICK]
 * and [HapticFeedbackConstants.CONTEXT_CLICK].
 */
class FluentHaptics(private val view: View) {
    fun tick() {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun contextClick() {
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }
}

@Composable
fun rememberFluentHaptics(): FluentHaptics {
    val view = LocalView.current
    return remember(view) { FluentHaptics(view) }
}
