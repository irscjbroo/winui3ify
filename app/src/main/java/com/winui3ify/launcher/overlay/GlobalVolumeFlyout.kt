package com.winui3ify.launcher.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.FluentIcon
import com.winui3ify.launcher.ui.components.FluentIcons
import com.winui3ify.launcher.ui.components.fluentElevationBorder
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.components.rememberFluentHaptics
import com.winui3ify.launcher.ui.quicksettings.SurfaceDuoPillSlider
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * Compact WinUI 3 global Volume Flyout rendered over any app via `TYPE_APPLICATION_OVERLAY`
 * with native Android 14+ behind-window blur (`FLAG_BLUR_BEHIND`), cool dark-slate Acrylic
 * surface, 1dp specular border, Surface Duo 12L pill slider, and quick mute toggle.
 */
@Composable
fun GlobalVolumeFlyoutCard(
    streamLabel: String,
    volumeFraction: Float,
    isMuted: Boolean,
    onVolumeChange: (Float) -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 26.dp,
        elevationShadow = 6.dp,
        modifier = modifier
            .widthIn(min = 280.dp, max = 350.dp)
            .fillMaxWidth(0.90f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$streamLabel Volume",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(26.dp)
                            .clip(FluentShapes.Control)
                            .background(if (isMuted) palette.accent else palette.inactiveTileFill)
                            .fluentElevationBorder(
                                shape = FluentShapes.Control,
                                isDarkTheme = palette.isDark,
                                accentHighlight = if (isMuted) palette.accent else null
                            )
                            .fluentStylusHover(FluentShapes.Control)
                            .clickable {
                                haptics.contextClick()
                                onToggleMute()
                            }
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (isMuted) "Muted" else "Mute",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isMuted) palette.onAccent else palette.textPrimary
                        )
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(FluentShapes.Control)
                            .background(palette.inactiveTileFill)
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .fluentStylusHover(FluentShapes.Control)
                            .clickable {
                                haptics.tick()
                                onDismiss()
                            }
                    ) {
                        FluentIcon(
                            iconRes = FluentIcons.DismissRegular,
                            contentDescription = "Dismiss volume flyout",
                            tint = palette.textSecondary,
                            size = 13.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SurfaceDuoPillSlider(
                value = if (isMuted) 0f else volumeFraction,
                iconRes = if (isMuted || volumeFraction <= 0.01f) {
                    FluentIcons.SpeakerOffFilled
                } else {
                    FluentIcons.SpeakerFilled
                },
                contentDescription = "$streamLabel volume",
                onValueChange = onVolumeChange
            )
        }
    }
}
