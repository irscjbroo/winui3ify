package com.winui3ify.launcher.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.AppThemeMode
import com.winui3ify.launcher.data.FluentSettingsState
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.FluentIcon
import com.winui3ify.launcher.ui.components.FluentIcons
import com.winui3ify.launcher.ui.components.FluentStatefulIcon
import com.winui3ify.launcher.ui.components.fluentElevationBorder
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.components.rememberFluentHaptics
import com.winui3ify.launcher.ui.theme.FluentMotion
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.fluentFlyoutEnter
import com.winui3ify.launcher.ui.theme.fluentFlyoutExit
import com.winui3ify.launcher.ui.theme.tabularNums
import kotlin.math.roundToInt

@Composable
fun FluentSettingsFlyout(
    visible: Boolean,
    settings: FluentSettingsState,
    fontFeedbackMessage: String?,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onToggleTransparency: (Boolean) -> Unit,
    onTileRadiusChange: (Float) -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fluentFlyoutEnter(14.dp),
        exit = fluentFlyoutExit(10.dp),
        modifier = modifier
    ) {
        FluentSettingsCard(
            settings = settings,
            fontFeedbackMessage = fontFeedbackMessage,
            onThemeModeChange = onThemeModeChange,
            onToggleTransparency = onToggleTransparency,
            onTileRadiusChange = onTileRadiusChange,
            onPickCustomFont = onPickCustomFont,
            onResetCustomFont = onResetCustomFont,
            onClose = onClose
        )
    }
}

@Composable
private fun FluentSettingsCard(
    settings: FluentSettingsState,
    fontFeedbackMessage: String?,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onToggleTransparency: (Boolean) -> Unit,
    onTileRadiusChange: (Float) -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    var lastHapticRadius by remember { mutableIntStateOf(settings.liveTileRadiusDp.roundToInt()) }

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 28.dp,
        elevationShadow = 6.dp,
        modifier = Modifier
            .widthIn(min = 296.dp, max = 390.dp)
            .fillMaxWidth(0.95f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.SettingsFilled,
                        contentDescription = null,
                        tint = palette.accent,
                        size = 18.dp
                    )
                    Text(
                        text = "Fluent Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(FluentShapes.Control)
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable {
                            haptics.tick()
                            onClose()
                        }
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.DismissRegular,
                        contentDescription = "Close Fluent Settings",
                        tint = palette.textSecondary,
                        size = 15.dp
                    )
                }
            }

            HorizontalDivider(thickness = hairlineDp, color = palette.divider)

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // 1. Light / Dark / System Theme Switcher
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FluentShapes.Control)
                        .background(palette.cardFill)
                        .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FluentStatefulIcon(
                            regularRes = FluentIcons.SunnyRegular,
                            filledRes = FluentIcons.MoonFilled,
                            isActive = palette.isDark,
                            contentDescription = null,
                            tint = palette.accent,
                            size = 17.dp
                        )
                        Text(
                            text = "App theme",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val isSelected = settings.themeMode == mode
                            val segBg by animateColorAsState(
                                targetValue = if (isSelected) palette.accent else palette.inactiveTileFill,
                                animationSpec = tween(
                                    durationMillis = FluentMotion.STANDARD_DURATION_MS,
                                    easing = FluentMotion.StandardEasing
                                ),
                                label = "themeSegBg_${mode.name}"
                            )
                            val segText by animateColorAsState(
                                targetValue = if (isSelected) palette.onAccent else palette.textPrimary,
                                animationSpec = tween(
                                    durationMillis = FluentMotion.STANDARD_DURATION_MS,
                                    easing = FluentMotion.StandardEasing
                                ),
                                label = "themeSegText_${mode.name}"
                            )

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(FluentShapes.Control)
                                    .background(segBg)
                                    .fluentElevationBorder(
                                        shape = FluentShapes.Control,
                                        isDarkTheme = palette.isDark,
                                        accentHighlight = if (isSelected) palette.accent else null
                                    )
                                    .fluentStylusHover(FluentShapes.Control)
                                    .clickable {
                                        haptics.tick()
                                        onThemeModeChange(mode)
                                    }
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = segText
                                )
                            }
                        }
                    }
                }

                // 2. Transparency Effects toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FluentShapes.Control)
                        .background(palette.cardFill)
                        .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable {
                            haptics.contextClick()
                            onToggleTransparency(!settings.transparencyEnabled)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        FluentStatefulIcon(
                            regularRes = FluentIcons.SparkleRegular,
                            filledRes = FluentIcons.SparkleFilled,
                            isActive = settings.transparencyEnabled,
                            contentDescription = null,
                            tint = if (settings.transparencyEnabled) palette.accent else palette.textSecondary,
                            size = 19.dp
                        )
                        Column {
                            Text(
                                text = "Transparency effects",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (settings.transparencyEnabled) {
                                    "Live Acrylic blur & Mica tint"
                                } else {
                                    "Solid Fluent surface fallback"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Switch(
                        checked = settings.transparencyEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleTransparency(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onAccent,
                            checkedTrackColor = palette.accent,
                            uncheckedThumbColor = palette.textSecondary,
                            uncheckedTrackColor = palette.inactiveTileFill,
                            uncheckedBorderColor = palette.hairlineStroke
                        )
                    )
                }

                // 3. Live Tile Corner Radius Slider (0dp sharp WP8.1 -> 16dp soft Fluent, default 6dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FluentShapes.Control)
                        .background(palette.cardFill)
                        .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Live Tile corner radius",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${settings.liveTileRadiusDp.roundToInt()} dp",
                            style = MaterialTheme.typography.labelMedium.tabularNums(),
                            color = palette.accent
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Slider(
                        value = settings.liveTileRadiusDp,
                        onValueChange = { raw ->
                            val rounded = raw.roundToInt()
                            if (rounded != lastHapticRadius) {
                                lastHapticRadius = rounded
                                haptics.tick()
                            }
                            onTileRadiusChange(rounded.toFloat())
                        },
                        valueRange = FluentSettingsState.MIN_LIVE_TILE_RADIUS_DP..FluentSettingsState.MAX_LIVE_TILE_RADIUS_DP,
                        steps = 15,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent,
                            inactiveTrackColor = palette.divider
                        ),
                        modifier = Modifier.height(28.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "0 dp (WP 8.1)",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textTertiary
                        )
                        Text(
                            text = "6 dp (Hybrid)",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textTertiary
                        )
                        Text(
                            text = "16 dp",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textTertiary
                        )
                    }
                }

                // 4. Custom Font (.ttf) Picker
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(FluentShapes.Control)
                        .background(palette.cardFill)
                        .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FluentStatefulIcon(
                            regularRes = FluentIcons.FontRegular,
                            filledRes = FluentIcons.FontFilled,
                            isActive = settings.customFontName != null,
                            contentDescription = null,
                            tint = if (settings.customFontName != null) palette.accent else palette.textSecondary,
                            size = 19.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Custom Font (.ttf)",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = settings.customFontName ?: "Selawik (Bundled FOSS default)",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(FluentShapes.Control)
                                .background(palette.accentSubtle)
                                .fluentElevationBorder(
                                    shape = FluentShapes.Control,
                                    isDarkTheme = palette.isDark,
                                    accentHighlight = palette.accent
                                )
                                .fluentStylusHover(FluentShapes.Control)
                                .clickable {
                                    haptics.tick()
                                    onPickCustomFont()
                                }
                                .padding(horizontal = 10.dp)
                        ) {
                            FluentIcon(
                                iconRes = FluentIcons.FolderOpenRegular,
                                contentDescription = null,
                                tint = palette.accent,
                                size = 15.dp
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Load .ttf font",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = palette.accent
                            )
                        }

                        if (settings.customFontName != null) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(FluentShapes.Control)
                                    .background(palette.inactiveTileFill)
                                    .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                                    .fluentStylusHover(FluentShapes.Control)
                                    .clickable {
                                        haptics.contextClick()
                                        onResetCustomFont()
                                    }
                                    .padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }

                    if (fontFeedbackMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fontFeedbackMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
