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
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.theme.FluentMotion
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
 * First-party WinUI 3 Fluent Reveal light halo for Android stylus hover ([MotionEvent.TOOL_TYPE_STYLUS] /
 * [MotionEvent.ACTION_HOVER_MOVE]) and pointer hover.
 *
 * Softly illuminates BOTH the surface (subtle radial spotlight) AND the border (directional
 * radial border halo centered on the live stylus pointer coordinates, even when the stylus
 * approaches near the edge of neighboring tiles).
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

    val globalPos = Offset(globalStylusHover.rootX, globalStylusHover.rootY)
    val globalHit = globalStylusHover.isHovering &&
        boundsInRoot != Rect.Zero &&
        boundsInRoot.contains(globalPos)

    // Proximity halo for Fluent Reveal border illumination on adjacent tiles/controls
    val proximityPaddingPx = 48f
    val globalNearBorder = globalStylusHover.isHovering &&
        boundsInRoot != Rect.Zero &&
        boundsInRoot.inflate(proximityPaddingPx).contains(globalPos)

    val isHovered = composeHovered || globalHit

    val activeLocalPosition: Offset? = when {
        globalHit || globalNearBorder -> Offset(
            x = globalStylusHover.rootX - boundsInRoot.left,
            y = globalStylusHover.rootY - boundsInRoot.top
        )
        composeHovered -> composePointerPos
        else -> null
    }

    val hoverAlpha by animateFloatAsState(
        targetValue = if (isHovered) 1f else 0f,
        animationSpec = tween(
            durationMillis = FluentMotion.ICON_STATE_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "fluentRevealSurfaceAlpha"
    )

    val borderHaloAlpha by animateFloatAsState(
        targetValue = when {
            isHovered -> 1f
            globalNearBorder -> 0.55f
            else -> 0f
        },
        animationSpec = tween(
            durationMillis = FluentMotion.ICON_STATE_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "fluentRevealBorderAlpha"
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
            val outline = if (hoverAlpha > 0.005f || borderHaloAlpha > 0.005f) {
                shape.createOutline(size, layoutDirection, this)
            } else {
                null
            }

            val glowCenter = activeLocalPosition ?: Offset(size.width / 2f, size.height / 2f)

            if (outline != null && hoverAlpha > 0.005f) {
                // Subtle Fluent surface fill
                drawOutline(
                    outline = outline,
                    color = palette.hoverFill.copy(alpha = palette.hoverFill.alpha * hoverAlpha)
                )

                // Soft Fluent Reveal radial surface spotlight following stylus tip
                val surfaceRadius = (size.maxDimension * 0.85f).coerceAtLeast(44f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.revealHaloSurface.copy(
                                alpha = palette.revealHaloSurface.alpha * hoverAlpha
                            ),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = surfaceRadius
                    )
                )
            }

            drawContent()

            if (outline != null && borderHaloAlpha > 0.005f) {
                // Fluent Reveal light halo concentrated along the border nearest the stylus tip
                val borderRadius = (size.maxDimension * 0.7f).coerceAtLeast(64f)
                drawOutline(
                    outline = outline,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.revealHaloBorder.copy(
                                alpha = palette.revealHaloBorder.alpha * borderHaloAlpha
                            ),
                            palette.hoverBorder.copy(
                                alpha = palette.hoverBorder.alpha * borderHaloAlpha * 0.5f
                            ),
                            Color.Transparent
                        ),
                        center = glowCenter,
                        radius = borderRadius
                    ),
                    style = Stroke(width = 1.25.dp.toPx())
                )
            }
        }
}
