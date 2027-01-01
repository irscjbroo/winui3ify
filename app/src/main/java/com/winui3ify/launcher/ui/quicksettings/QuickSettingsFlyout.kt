package com.winui3ify.launcher.ui.quicksettings

import android.view.KeyEvent
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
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
import com.winui3ify.launcher.viewmodel.LauncherViewModel
import com.winui3ify.launcher.viewmodel.MediaControlState
import java.util.Locale

@Composable
fun QuickSettingsFlyout(
    visible: Boolean,
    state: QuickSettingsState,
    metrics: SystemMetrics,
    mediaState: MediaControlState,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onRetryRoot: () -> Unit,
    onMediaKey: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fluentFlyoutEnter(14.dp),
        exit = fluentFlyoutExit(10.dp),
        modifier = modifier
    ) {
        QuickSettingsCard(
            state = state,
            metrics = metrics,
            mediaState = mediaState,
            onToggleWifi = onToggleWifi,
            onToggleBluetooth = onToggleBluetooth,
            onToggleDarkMode = onToggleDarkMode,
            onRetryRoot = onRetryRoot,
            onMediaKey = onMediaKey,
            onVolumeChange = onVolumeChange
        )
    }
}

@Composable
private fun QuickSettingsCard(
    state: QuickSettingsState,
    metrics: SystemMetrics,
    mediaState: MediaControlState,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onRetryRoot: () -> Unit,
    onMediaKey: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    val isRootGranted = state.rootStatus == RootStatus.GRANTED

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 28.dp,
        elevationShadow = 6.dp,
        modifier = Modifier
            .widthIn(min = 296.dp, max = 380.dp)
            .fillMaxWidth(0.94f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header + Root Status Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Text(
                    text = "Quick Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )

                RootStatusBadge(
                    status = state.rootStatus,
                    onRetryClick = {
                        haptics.contextClick()
                        onRetryRoot()
                    }
                )
            }

            if (state.rootStatus == RootStatus.DENIED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .clip(FluentShapes.Control)
                        .background(palette.statusDanger.copy(alpha = 0.14f))
                        .fluentElevationBorder(
                            shape = FluentShapes.Control,
                            isDarkTheme = palette.isDark,
                            accentHighlight = palette.statusDanger
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.ErrorCircleRegular,
                        contentDescription = null,
                        tint = palette.statusDanger,
                        size = 16.dp
                    )
                    Text(
                        text = state.rootDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3-across Windows 11 Quick Settings toggle tiles (4dp inner controls + Regular↔Filled Fluent icons)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                QuickSettingTile(
                    label = "Wi-Fi",
                    statusText = formatToggleStatus(state.wifiEnabled, isRootGranted),
                    regularIconRes = if (state.wifiEnabled == false) FluentIcons.WifiOffRegular else FluentIcons.WifiRegular,
                    filledIconRes = FluentIcons.WifiFilled,
                    isActive = state.wifiEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_WIFI,
                    enabled = isRootGranted,
                    onClick = {
                        haptics.contextClick()
                        onToggleWifi()
                    },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Bluetooth",
                    statusText = formatToggleStatus(state.bluetoothEnabled, isRootGranted),
                    regularIconRes = if (state.bluetoothEnabled == false) FluentIcons.BluetoothDisabledRegular else FluentIcons.BluetoothRegular,
                    filledIconRes = FluentIcons.BluetoothFilled,
                    isActive = state.bluetoothEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_BLUETOOTH,
                    enabled = isRootGranted,
                    onClick = {
                        haptics.contextClick()
                        onToggleBluetooth()
                    },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Dark Mode",
                    statusText = formatToggleStatus(state.darkModeEnabled, isRootGranted),
                    regularIconRes = FluentIcons.SunnyRegular,
                    filledIconRes = FluentIcons.MoonFilled,
                    isActive = state.darkModeEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_DARK_MODE,
                    enabled = isRootGranted,
                    onClick = {
                        haptics.contextClick()
                        onToggleDarkMode()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            if (state.lastError != null) {
                Text(
                    text = state.lastError,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.statusDanger,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fluent Media Controls Card (4dp nested radius + elevation border + official Fluent icons)
            FluentMediaCard(
                mediaState = mediaState,
                onMediaKey = { code ->
                    haptics.tick()
                    onMediaKey(code)
                },
                onVolumeChange = onVolumeChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                thickness = hairlineDp,
                color = palette.divider
            )

            // Live Battery, CPU & RAM Info Footer Row (tabular numerals)
            LiveSystemInfoRow(
                metrics = metrics,
                isRootGranted = isRootGranted
            )
        }
    }
}

@Composable
private fun FluentMediaCard(
    mediaState: MediaControlState,
    onMediaKey: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    Column(
        modifier = modifier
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                FluentStatefulIcon(
                    regularRes = FluentIcons.MusicRegular,
                    filledRes = FluentIcons.MusicFilled,
                    isActive = mediaState.isPlaying,
                    contentDescription = "Media",
                    tint = if (mediaState.isPlaying) palette.accent else palette.textSecondary,
                    size = 18.dp
                )
                Column {
                    Text(
                        text = "Media",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = mediaState.statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MediaTransportButton(
                    iconRes = FluentIcons.PreviousFilled,
                    contentDescription = "Previous track",
                    onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                )
                MediaTransportButton(
                    iconRes = if (mediaState.isPlaying) FluentIcons.PauseFilled else FluentIcons.PlayFilled,
                    contentDescription = if (mediaState.isPlaying) "Pause" else "Play",
                    isPrimary = true,
                    onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) }
                )
                MediaTransportButton(
                    iconRes = FluentIcons.NextFilled,
                    contentDescription = "Next track",
                    onClick = { onMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FluentIcon(
                iconRes = if (mediaState.volumeFraction <= 0.01f) {
                    FluentIcons.SpeakerOffRegular
                } else {
                    FluentIcons.SpeakerRegular
                },
                contentDescription = "Volume",
                tint = palette.textSecondary,
                size = 16.dp
            )
            Slider(
                value = mediaState.volumeFraction,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(
                    thumbColor = palette.accent,
                    activeTrackColor = palette.accent,
                    inactiveTrackColor = palette.divider
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp)
            )
            Text(
                text = "${(mediaState.volumeFraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.tabularNums(),
                color = palette.textSecondary
            )
        }
    }
}

@Composable
private fun MediaTransportButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    isPrimary: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(FluentShapes.Control)
            .background(if (isPrimary) palette.accentSubtle else palette.cardFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (isPrimary) palette.accent else null
            )
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
    ) {
        FluentIcon(
            iconRes = iconRes,
            contentDescription = contentDescription,
            tint = if (isPrimary) palette.accent else palette.textPrimary,
            size = 15.dp
        )
    }
}

@Composable
private fun RootStatusBadge(
    status: RootStatus,
    onRetryClick: () -> Unit
) {
    val palette = LocalFluentPalette.current

    val (dotColor, text, canRetry) = when (status) {
        RootStatus.GRANTED -> Triple(palette.statusSuccess, "libsu Root", false)
        RootStatus.CHECKING -> Triple(palette.statusWarning, "Checking…", false)
        RootStatus.DENIED -> Triple(palette.statusDanger, "No Root • Retry", true)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(FluentShapes.Control)
            .background(dotColor.copy(alpha = 0.14f))
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = dotColor
            )
            .fluentStylusHover(shape = FluentShapes.Control, enabled = canRetry)
            .then(
                if (canRetry) Modifier.clickable(onClick = onRetryClick) else Modifier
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
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
        if (canRetry) {
            FluentIcon(
                iconRes = FluentIcons.RefreshRegular,
                contentDescription = "Retry root",
                tint = palette.textPrimary,
                size = 12.dp
            )
        }
    }
}

@Composable
private fun QuickSettingTile(
    label: String,
    statusText: String,
    @DrawableRes regularIconRes: Int,
    @DrawableRes filledIconRes: Int,
    isActive: Boolean,
    isBusy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    val containerColor by animateColorAsState(
        targetValue = when {
            isActive && enabled -> palette.accent
            isActive -> palette.accent.copy(alpha = 0.45f)
            else -> palette.cardFill
        },
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "qsTileBg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isActive && enabled) palette.onAccent else palette.textPrimary,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "qsTileIcon"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(FluentShapes.Control)
                .background(containerColor)
                .fluentElevationBorder(
                    shape = FluentShapes.Control,
                    isDarkTheme = palette.isDark,
                    accentHighlight = if (isActive && enabled) palette.accent else null
                )
                .fluentStylusHover(shape = FluentShapes.Control)
                .clickable(onClick = onClick)
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = iconTint,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                FluentStatefulIcon(
                    regularRes = regularIconRes,
                    filledRes = filledIconRes,
                    isActive = isActive,
                    contentDescription = label,
                    tint = if (enabled) iconTint else iconTint.copy(alpha = 0.65f),
                    size = 20.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LiveSystemInfoRow(
    metrics: SystemMetrics,
    isRootGranted: Boolean
) {
    val palette = LocalFluentPalette.current

    val batteryIconRes = when {
        metrics.isCharging -> FluentIcons.BatteryChargeFilled
        metrics.batteryPercent >= 90 -> FluentIcons.BatteryFullFilled
        metrics.batteryPercent <= 15 -> FluentIcons.BatteryWarningFilled
        else -> FluentIcons.BatteryMidRegular
    }

    val batteryLabel = buildString {
        append("${metrics.batteryPercent}%")
        metrics.batteryTempC?.let { temp ->
            append(String.format(Locale.US, " • %.1f°C", temp))
        }
    }

    val cpuRamLabel = buildString {
        val usage = metrics.cpuUsagePercent
        val freq = metrics.cpuFreqMhz
        when {
            usage != null -> append("CPU $usage%")
            freq != null -> append(formatFreq(freq))
            else -> append(if (isRootGranted) "CPU …" else "${metrics.cpuCores}c")
        }
        if (metrics.ramTotalMb > 0) {
            append(" • RAM ${metrics.ramUsedPercent}%")
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardFill.copy(alpha = palette.cardFill.alpha * 0.45f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FluentIcon(
                iconRes = batteryIconRes,
                contentDescription = "Battery",
                tint = if (metrics.batteryPercent <= 15 && !metrics.isCharging) {
                    palette.statusDanger
                } else {
                    palette.textPrimary
                },
                size = 16.dp
            )
            Text(
                text = batteryLabel,
                style = MaterialTheme.typography.labelMedium.tabularNums(),
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FluentIcon(
                iconRes = FluentIcons.CpuRegular,
                contentDescription = "CPU and RAM info",
                tint = palette.accent,
                size = 15.dp
            )
            Text(
                text = cpuRamLabel,
                style = MaterialTheme.typography.labelSmall.tabularNums(),
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatToggleStatus(enabled: Boolean?, isRootGranted: Boolean): String {
    return when {
        !isRootGranted && enabled == null -> "Root req."
        enabled == true -> "On"
        enabled == false -> "Off"
        else -> "—"
    }
}

private fun formatFreq(mhz: Int): String {
    return if (mhz >= 1000) {
        String.format(Locale.US, "%.1f GHz", mhz / 1000f)
    } else {
        "$mhz MHz"
    }
}
