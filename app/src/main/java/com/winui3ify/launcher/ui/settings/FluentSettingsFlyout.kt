package com.winui3ify.launcher.ui.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winui3ify.launcher.data.AppThemeMode
import com.winui3ify.launcher.data.FluentSettingsState
import com.winui3ify.launcher.data.RootStatus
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
import com.winui3ify.launcher.xposed.SystemInjectionSettings
import com.winui3ify.launcher.xposed.XposedFrameworkStatus
import kotlin.math.roundToInt

@Composable
fun FluentSettingsFlyout(
    visible: Boolean,
    settings: FluentSettingsState,
    fontFeedbackMessage: String?,
    rootStatus: RootStatus,
    hasOverlayPermission: Boolean,
    xposedStatus: XposedFrameworkStatus,
    injectionSettings: SystemInjectionSettings,
    injectionFeedback: String?,
    hookDiagnostics: List<String>,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onToggleTransparency: (Boolean) -> Unit,
    onTileRadiusChange: (Float) -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onGrantOverlayViaRoot: () -> Unit,
    onToggleMasterInjection: (Boolean) -> Unit,
    onToggleQsIntercept: (Boolean) -> Unit,
    onToggleVolumeIntercept: (Boolean) -> Unit,
    onToggleClockPolish: (Boolean) -> Unit,
    onToggleCornerTrigger: (Boolean) -> Unit,
    onTestGlobalQs: () -> Unit,
    onTestGlobalVolume: () -> Unit,
    onSoftRestartSystemUi: () -> Unit,
    onRefreshDiagnostics: () -> Unit,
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
            rootStatus = rootStatus,
            hasOverlayPermission = hasOverlayPermission,
            xposedStatus = xposedStatus,
            injectionSettings = injectionSettings,
            injectionFeedback = injectionFeedback,
            hookDiagnostics = hookDiagnostics,
            onThemeModeChange = onThemeModeChange,
            onToggleTransparency = onToggleTransparency,
            onTileRadiusChange = onTileRadiusChange,
            onPickCustomFont = onPickCustomFont,
            onResetCustomFont = onResetCustomFont,
            onGrantOverlayViaRoot = onGrantOverlayViaRoot,
            onToggleMasterInjection = onToggleMasterInjection,
            onToggleQsIntercept = onToggleQsIntercept,
            onToggleVolumeIntercept = onToggleVolumeIntercept,
            onToggleClockPolish = onToggleClockPolish,
            onToggleCornerTrigger = onToggleCornerTrigger,
            onTestGlobalQs = onTestGlobalQs,
            onTestGlobalVolume = onTestGlobalVolume,
            onSoftRestartSystemUi = onSoftRestartSystemUi,
            onRefreshDiagnostics = onRefreshDiagnostics,
            onClose = onClose
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FluentSettingsCard(
    settings: FluentSettingsState,
    fontFeedbackMessage: String?,
    rootStatus: RootStatus,
    hasOverlayPermission: Boolean,
    xposedStatus: XposedFrameworkStatus,
    injectionSettings: SystemInjectionSettings,
    injectionFeedback: String?,
    hookDiagnostics: List<String>,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onToggleTransparency: (Boolean) -> Unit,
    onTileRadiusChange: (Float) -> Unit,
    onPickCustomFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onGrantOverlayViaRoot: () -> Unit,
    onToggleMasterInjection: (Boolean) -> Unit,
    onToggleQsIntercept: (Boolean) -> Unit,
    onToggleVolumeIntercept: (Boolean) -> Unit,
    onToggleClockPolish: (Boolean) -> Unit,
    onToggleCornerTrigger: (Boolean) -> Unit,
    onTestGlobalQs: () -> Unit,
    onTestGlobalVolume: () -> Unit,
    onSoftRestartSystemUi: () -> Unit,
    onRefreshDiagnostics: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    val scrollState = rememberScrollState()

    var lastHapticRadius by remember { mutableIntStateOf(settings.liveTileRadiusDp.roundToInt()) }
    var appearanceExpanded by remember { mutableStateOf(false) }
    var injectionExpanded by remember { mutableStateOf(true) }
    var overlayTestExpanded by remember { mutableStateOf(true) }
    var diagnosticsExpanded by remember { mutableStateOf(false) }
    var showRestartConfirmDialog by remember { mutableStateOf(false) }

    if (showRestartConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showRestartConfirmDialog = false },
            containerColor = palette.solidSurface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            shape = FluentShapes.Flyout,
            title = {
                Text(
                    text = "Soft-restart SystemUI?",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = "Runs `pkill -f com.android.systemui` via KernelSU root. Your screen will briefly flash while Android reloads the status bar and shade.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.contextClick()
                        showRestartConfirmDialog = false
                        onSoftRestartSystemUi()
                    }
                ) {
                    Text(text = "Restart SystemUI", color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartConfirmDialog = false }) {
                    Text(text = "Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 28.dp,
        elevationShadow = 6.dp,
        modifier = Modifier
            .widthIn(min = 296.dp, max = 410.dp)
            .fillMaxWidth(0.95f)
            .heightIn(max = 580.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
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
                    .verticalScroll(scrollState)
                    .padding(14.dp)
            ) {
                // =========================================================================
                // SECTION 1: SYSTEM INJECTION CONTROL CENTER (KernelSU + LSPosed API 102)
                // =========================================================================
                FluentExpanderCard(
                    title = "System Injection",
                    subtitle = if (injectionSettings.masterEnabled) {
                        "SystemUI hooks armed (API 102)"
                    } else {
                        "Kill switch OFF • Safe stock SystemUI"
                    },
                    iconRes = if (xposedStatus.isActive) {
                        FluentIcons.ShieldCheckFilled
                    } else {
                        FluentIcons.ShieldRegular
                    },
                    iconTint = if (xposedStatus.isActive) palette.statusSuccess else palette.accent,
                    expanded = injectionExpanded,
                    onToggleExpand = {
                        haptics.tick()
                        injectionExpanded = !injectionExpanded
                    }
                ) {
                    // Live Status Chips: Root (KernelSU), Overlay Permission, Xposed Framework
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val (rootLabel, rootDot) = when (rootStatus) {
                            RootStatus.GRANTED -> "Root (KernelSU)" to palette.statusSuccess
                            RootStatus.CHECKING -> "Root Checking…" to palette.statusWarning
                            RootStatus.DENIED -> "No Root" to palette.statusDanger
                        }
                        StatusChip(label = rootLabel, dotColor = rootDot)

                        StatusChip(
                            label = if (hasOverlayPermission) "Overlay Ready" else "Grant Overlay",
                            dotColor = if (hasOverlayPermission) palette.statusSuccess else palette.statusWarning,
                            onClick = if (!hasOverlayPermission) {
                                {
                                    haptics.contextClick()
                                    if (rootStatus == RootStatus.GRANTED) {
                                        onGrantOverlayViaRoot()
                                    } else {
                                        runCatching {
                                            val intent = Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:${context.packageName}")
                                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            context.startActivity(intent)
                                        }
                                    }
                                }
                            } else {
                                null
                            }
                        )

                        val xposedChipLabel = if (xposedStatus.isActive) {
                            "${xposedStatus.frameworkName} • API ${xposedStatus.apiVersion}"
                        } else {
                            "Xposed Inactive"
                        }
                        StatusChip(
                            label = xposedChipLabel,
                            dotColor = if (xposedStatus.isActive) palette.statusSuccess else palette.textTertiary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Master Kill Switch (OFF by default)
                    FluentSwitchRow(
                        title = "Enable SystemUI Injection",
                        subtitle = "Master kill switch for com.android.systemui hooks",
                        checked = injectionSettings.masterEnabled,
                        accentRow = injectionSettings.masterEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleMasterInjection(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Individual Xposed Feature Toggles
                    FluentSwitchRow(
                        title = "Global Quick Settings Intercept",
                        subtitle = "Right 45% status bar swipe (left 55% stays stock)",
                        checked = injectionSettings.interceptQuickSettings,
                        enabled = injectionSettings.masterEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleQsIntercept(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FluentSwitchRow(
                        title = "Global Volume Flyout",
                        subtitle = "Replaces stock VolumeDialogImpl popup (2.5s auto-hide)",
                        checked = injectionSettings.interceptVolumeFlyout,
                        enabled = injectionSettings.masterEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleVolumeIntercept(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FluentSwitchRow(
                        title = "Fluent Status Bar Clock",
                        subtitle = "Tabular numerals (tnum) & subtle Fluent spacing",
                        checked = injectionSettings.polishStatusBarClock,
                        enabled = injectionSettings.masterEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleClockPolish(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Soft-Restart SystemUI button with confirmation dialog
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FluentActionButton(
                            label = "Soft-Restart SystemUI",
                            iconRes = FluentIcons.RefreshRegular,
                            isAccent = false,
                            onClick = {
                                haptics.contextClick()
                                showRestartConfirmDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (injectionFeedback != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = injectionFeedback,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accent,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // =========================================================================
                // SECTION 2: GLOBAL OVERLAYS & PRE-XPOSED TESTING
                // =========================================================================
                FluentExpanderCard(
                    title = "Global Overlays & Testing",
                    subtitle = "Verify WinUI 3 overlays over any app before Xposed",
                    iconRes = FluentIcons.OptionsFilled,
                    iconTint = palette.accent,
                    expanded = overlayTestExpanded,
                    onToggleExpand = {
                        haptics.tick()
                        overlayTestExpanded = !overlayTestExpanded
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FluentActionButton(
                            label = "Test Global QS",
                            iconRes = FluentIcons.OptionsRegular,
                            isAccent = true,
                            onClick = {
                                haptics.tick()
                                onTestGlobalQs()
                            },
                            modifier = Modifier.weight(1f)
                        )
                        FluentActionButton(
                            label = "Test Volume",
                            iconRes = FluentIcons.SpeakerFilled,
                            isAccent = true,
                            onClick = {
                                haptics.tick()
                                onTestGlobalVolume()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    FluentSwitchRow(
                        title = "Top-Right Corner Trigger Strip",
                        subtitle = "Invisible swipe strip over any app (no Xposed needed)",
                        checked = injectionSettings.cornerTriggerEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleCornerTrigger(it)
                        }
                    )

                    if (!hasOverlayPermission && rootStatus == RootStatus.GRANTED) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FluentActionButton(
                            label = "Grant Overlay Permission via Root",
                            iconRes = FluentIcons.ShieldCheckRegular,
                            isAccent = true,
                            onClick = {
                                haptics.contextClick()
                                onGrantOverlayViaRoot()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // =========================================================================
                // SECTION 3: HOOK DIAGNOSTICS LOG VIEWER
                // =========================================================================
                FluentExpanderCard(
                    title = "Hook Diagnostics Log",
                    subtitle = if (hookDiagnostics.isEmpty()) {
                        "Awaiting SystemUI hook telemetry"
                    } else {
                        "${hookDiagnostics.size} Android 16 QPR2 probe entries"
                    },
                    iconRes = FluentIcons.CpuRegular,
                    iconTint = palette.textSecondary,
                    expanded = diagnosticsExpanded,
                    onToggleExpand = {
                        haptics.tick()
                        diagnosticsExpanded = !diagnosticsExpanded
                        if (diagnosticsExpanded) onRefreshDiagnostics()
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FluentActionButton(
                            label = "Refresh Log",
                            iconRes = FluentIcons.RefreshRegular,
                            isAccent = false,
                            onClick = {
                                haptics.tick()
                                onRefreshDiagnostics()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 68.dp, max = 160.dp)
                            .clip(FluentShapes.Control)
                            .background(palette.footerSurface)
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .padding(10.dp)
                    ) {
                        val logText = if (hookDiagnostics.isEmpty()) {
                            "No SystemUI hook diagnostics received yet.\nEnable WinUI3ify in LSPosed (scope: com.android.systemui) and soft-restart SystemUI."
                        } else {
                            hookDiagnostics.joinToString("\n")
                        }
                        Text(
                            text = logText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            ),
                            color = palette.textSecondary
                        )
                    }
                }

                // =========================================================================
                // SECTION 4: APPEARANCE, TRANSPARENCY, RADIUS & TYPOGRAPHY
                // =========================================================================
                FluentExpanderCard(
                    title = "Appearance & Typography",
                    subtitle = "${settings.themeMode.label} • ${settings.liveTileRadiusDp.roundToInt()}dp tiles • ${settings.customFontName ?: "Selawik"}",
                    iconRes = FluentIcons.SparkleFilled,
                    iconTint = palette.accent,
                    expanded = appearanceExpanded,
                    onToggleExpand = {
                        haptics.tick()
                        appearanceExpanded = !appearanceExpanded
                    }
                ) {
                    // 1. Light / Dark / System Theme Switcher
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FluentShapes.Control)
                            .background(palette.inactiveTileFill.copy(alpha = 0.65f))
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "App theme",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary
                        )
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
                                        .height(32.dp)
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

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. Transparency Effects toggle
                    FluentSwitchRow(
                        title = "Transparency effects",
                        subtitle = if (settings.transparencyEnabled) {
                            "Live Acrylic blur & Mica tint"
                        } else {
                            "Solid Fluent surface fallback"
                        },
                        checked = settings.transparencyEnabled,
                        onCheckedChange = {
                            haptics.contextClick()
                            onToggleTransparency(it)
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. Live Tile Corner Radius Slider
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FluentShapes.Control)
                            .background(palette.inactiveTileFill.copy(alpha = 0.65f))
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .padding(horizontal = 10.dp, vertical = 9.dp)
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
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Custom Font (.ttf) Picker
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(FluentShapes.Control)
                            .background(palette.inactiveTileFill.copy(alpha = 0.65f))
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FluentStatefulIcon(
                                regularRes = FluentIcons.FontRegular,
                                filledRes = FluentIcons.FontFilled,
                                isActive = settings.customFontName != null,
                                contentDescription = null,
                                tint = if (settings.customFontName != null) palette.accent else palette.textSecondary,
                                size = 18.dp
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

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FluentActionButton(
                                label = "Load .ttf font",
                                iconRes = FluentIcons.FolderOpenRegular,
                                isAccent = true,
                                onClick = {
                                    haptics.tick()
                                    onPickCustomFont()
                                },
                                modifier = Modifier.weight(1f)
                            )

                            if (settings.customFontName != null) {
                                FluentActionButton(
                                    label = "Reset",
                                    iconRes = FluentIcons.RefreshRegular,
                                    isAccent = false,
                                    onClick = {
                                        haptics.contextClick()
                                        onResetCustomFont()
                                    }
                                )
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
}

/**
 * Authentic WinUI 3 Expander card with 4dp nested corners, directional specular border,
 * and smooth Fluent deceleration expand/collapse animation.
 */
@Composable
private fun FluentExpanderCard(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalFluentPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FluentShapes.Control)
            .background(palette.cardFill)
            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .fluentStylusHover(FluentShapes.Control)
                .clickable(onClick = onToggleExpand)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                FluentIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = iconTint,
                    size = 18.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            FluentIcon(
                iconRes = if (expanded) FluentIcons.ArrowUpRegular else FluentIcons.ArrowDownRegular,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = palette.textSecondary,
                size = 15.dp
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = tween(
                    durationMillis = FluentMotion.ENTRANCE_DURATION_MS,
                    easing = FluentMotion.EntranceEasing
                )
            ) + fadeIn(tween(FluentMotion.ENTRANCE_DURATION_MS)),
            exit = shrinkVertically(
                animationSpec = tween(
                    durationMillis = FluentMotion.EXIT_DURATION_MS,
                    easing = FluentMotion.ExitEasing
                )
            ) + fadeOut(tween(FluentMotion.EXIT_DURATION_MS))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {
                HorizontalDivider(thickness = 1.dp, color = palette.divider)
                Spacer(modifier = Modifier.height(10.dp))
                content()
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    dotColor: Color,
    onClick: (() -> Unit)? = null
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(FluentShapes.Control)
            .background(palette.inactiveTileFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (onClick != null) dotColor else null
            )
            .then(
                if (onClick != null) {
                    Modifier
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
    }
}

@Composable
private fun FluentSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    accentRow: Boolean = false,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(FluentShapes.Control)
            .background(if (accentRow) palette.accentSubtle else palette.inactiveTileFill.copy(alpha = 0.65f))
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (accentRow) palette.accent else null
            )
            .then(
                if (enabled) {
                    Modifier
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable { onCheckedChange(!checked) }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (enabled) palette.textPrimary else palette.textTertiary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) palette.textSecondary else palette.textTertiary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.inactiveTileFill,
                uncheckedBorderColor = palette.hairlineStroke
            )
        )
    }
}

@Composable
private fun FluentActionButton(
    label: String,
    @DrawableRes iconRes: Int,
    isAccent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(34.dp)
            .clip(FluentShapes.Control)
            .background(if (isAccent) palette.accentSubtle else palette.inactiveTileFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (isAccent) palette.accent else null
            )
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
    ) {
        FluentIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = if (isAccent) palette.accent else palette.textPrimary,
            size = 15.dp
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (isAccent) palette.accent else palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
