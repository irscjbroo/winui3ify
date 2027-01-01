package com.winui3ify.launcher.ui.components

import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * Global hover snapshot captured from Android's [MotionEvent] dispatch pipeline
 * ([MotionEvent.TOOL_TYPE_STYLUS] / [MotionEvent.ACTION_HOVER_MOVE]).
 */
@Immutable
data class StylusHoverSnapshot(
    val isHovering: Boolean = false,
    val isStylus: Boolean = false,
    val rootX: Float = 0f,
    val rootY: Float = 0f,
    val action: Int = MotionEvent.ACTION_HOVER_EXIT
)

val LocalStylusHoverSnapshot = compositionLocalOf { StylusHoverSnapshot() }

/**
 * WinUI 3 Fluent hover highlight modifier with explicit Android Stylus hover support.
 *
 * Responds both to Activity-level [MotionEvent.TOOL_TYPE_STYLUS] / [MotionEvent.ACTION_HOVER_MOVE]
 * events (via [LocalStylusHoverSnapshot]) and Compose [PointerEventType.Enter]/[PointerEventType.Move]
 * events for [PointerType.Stylus] and [PointerType.Mouse], rendering a subtle Fluent translucent
 * hover fill, 1px illuminated stroke, and radial Reveal spotlight following the stylus tip.
 */
fun Modifier.fluentStylusHover(
    shape: Shape,
    enabled: Boolean = true
): Modifier = composed {
    if (!enabled) return@composed this

    val palette = LocalFluentPalette.current
    val globalStylusHover = LocalStylusHoverSnapshot.current

    var boundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var composeHovered by remember { mutableStateOf(false) }
    var composePointerPos by remember { mutableStateOf<Offset?>(null) }

    val globalHit = globalStylusHover.isHovering &&
        boundsInRoot != Rect.Zero &&
        boundsInRoot.contains(Offset(globalStylusHover.rootX, globalStylusHover.rootY))

    val isHovered = composeHovered || globalHit

    val activeLocalPosition: Offset? = when {
        globalHit -> Offset(
            x = globalStylusHover.rootX - boundsInRoot.left,
            y = globalStylusHover.rootY - boundsInRoot.top
        )
        composeHovered -> composePointerPos
        else -> null
    }

    val hoverAlpha by animateFloatAsState(
        targetValue = if (isHovered) 1f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "fluentStylusHoverAlpha"
    )

    this
        .clip(shape)
        .onGloballyPositioned { coords ->
            boundsInRoot = coords.boundsInRoot()
        }
        .pointerInput(enabled) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val firstChange = event.changes.firstOrNull()
                    val isHoverCapablePointer = firstChange == null ||
                        firstChange.type == PointerType.Stylus ||
                        firstChange.type == PointerType.Eraser ||
                        firstChange.type == PointerType.Mouse

                    if (!isHoverCapablePointer) continue

                    when (event.type) {
                        PointerEventType.Enter -> {
                            composeHovered = true
                            composePointerPos = firstChange?.position
                        }
                        PointerEventType.Move -> {
                            if (composeHovered || firstChange?.pressed == false) {
                                composeHovered = true
                                composePointerPos = firstChange?.position
                            }
                        }
                        PointerEventType.Exit -> {
                            composeHovered = false
                            composePointerPos = null
                        }
                    }
                }
            }
        }
        .drawWithContent {
            if (hoverAlpha > 0.005f) {
                val outline = shape.createOutline(size, layoutDirection, this)

                // Subtle Fluent hover fill
                drawOutline(
                    outline = outline,
                    color = palette.hoverFill.copy(alpha = palette.hoverFill.alpha * hoverAlpha)
                )

                // Subtle radial Reveal spotlight tracking stylus hover position
                val glowCenter = activeLocalPosition ?: Offset(size.width / 2f, size.height / 2f)
                val glowRadius = (size.maxDimension * 0.9f).coerceAtLeast(36f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.revealGlow.copy(alpha = palette.revealGlow.alpha * hoverAlpha),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = glowRadius
                    )
                )
            }

            drawContent()

            if (hoverAlpha > 0.005f) {
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(
                    outline = outline,
                    color = palette.hoverBorder.copy(alpha = palette.hoverBorder.alpha * hoverAlpha),
                    style = Stroke(width = 1f)
                )
            }
        }
}
