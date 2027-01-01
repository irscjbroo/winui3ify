package com.winui3ify.launcher.ui.quicksettings

import android.view.KeyEvent
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.roundToInt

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
    onBrightnessChange: (Float) -> Unit,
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
            onBrightnessChange = onBrightnessChange,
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
    onBrightnessChange: (Float) -> Unit,
    onMediaKey: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val isRootGranted = state.rootStatus == RootStatus.GRANTED
    var showRootTooltip by remember { mutableStateOf(false) }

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
            // Clean header with compact top-right Root status chip (no bulky inline warning box)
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

                RootStatusChip(
                    status = state.rootStatus,
                    onClick = {
                        haptics.contextClick()
                        if (state.rootStatus == RootStatus.DENIED) {
                            onRetryRoot()
                            showRootTooltip = true
                        } else {
                            showRootTooltip = !showRootTooltip
                        }
                    }
                )
            }

            // Optional compact caption tooltip only when user taps the chip or a root-gated toggle
            val subtleStatusHint = state.lastError ?: if (showRootTooltip) state.rootDetail else null
            if (subtleStatusHint != null) {
                Text(
                    text = subtleStatusHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                )
            }

            // Surface Duo 12L × WinUI 3 Quick Settings toggle row:
            // ON = Luminous Fluent cyan (#60CDFF) with dark charcoal icon (#12161E)
            // OFF = Cool elevated slate (#2C3240) with crisp white icon
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                QuickSettingTile(
                    label = "Wi-Fi",
                    statusText = formatToggleStatus(state.wifiEnabled),
                    regularIconRes = if (state.wifiEnabled == false) FluentIcons.WifiOffRegular else FluentIcons.WifiRegular,
                    filledIconRes = FluentIcons.WifiFilled,
                    isActive = state.wifiEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_WIFI,
                    onClick = {
                        haptics.contextClick()
                        onToggleWifi()
                    },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Bluetooth",
                    statusText = formatToggleStatus(state.bluetoothEnabled),
                    regularIconRes = if (state.bluetoothEnabled == false) FluentIcons.BluetoothDisabledRegular else FluentIcons.BluetoothRegular,
                    filledIconRes = FluentIcons.BluetoothFilled,
                    isActive = state.bluetoothEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_BLUETOOTH,
                    onClick = {
                        haptics.contextClick()
                        onToggleBluetooth()
                    },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Dark Mode",
                    statusText = formatToggleStatus(state.darkModeEnabled),
                    regularIconRes = FluentIcons.SunnyRegular,
                    filledIconRes = FluentIcons.MoonFilled,
                    isActive = state.darkModeEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_DARK_MODE,
                    onClick = {
                        haptics.contextClick()
                        onToggleDarkMode()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Surface Duo 12L chunky rounded-pill sliders stacked cleanly (Brightness + Media Volume)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                SurfaceDuoPillSlider(
                    value = state.brightnessFraction,
                    iconRes = FluentIcons.BrightnessFilled,
                    contentDescription = "Screen brightness",
                    onValueChange = onBrightnessChange
                )

                SurfaceDuoPillSlider(
                    value = mediaState.volumeFraction,
                    iconRes = if (mediaState.volumeFraction <= 0.01f) {
                        FluentIcons.SpeakerOffFilled
                    } else {
                        FluentIcons.SpeakerFilled
                    },
                    contentDescription = "Media volume",
                    onValueChange = onVolumeChange
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Compact elevated-slate Fluent Media Transport Strip
            FluentMediaStrip(
                mediaState = mediaState,
                onMediaKey = { code ->
                    haptics.tick()
                    onMediaKey(code)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Distinct darker Windows 11 Action Center footer surface (#141820) with 1dp top divider
            HorizontalDivider(
                thickness = 1.dp,
                color = palette.divider
            )

            LiveSystemFooterBar(
                metrics = metrics,
                isRootGranted = isRootGranted
            )
        }
    }
}

/**
 * Surface Duo Android 12L chunky rounded-pill slider with the Fluent icon embedded inside
 * the left side of the bright cyan fill and crisp tabular percentage text on the right.
 */
@Composable
private fun SurfaceDuoPillSlider(
    value: Float,
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val density = LocalDensity.current
    val clamped = value.coerceIn(0f, 1f)
    val percent = (clamped * 100f).roundToInt()
    var lastHapticBucket by remember { mutableIntStateOf(percent / 10) }

    fun updateFromX(xPx: Float, widthPx: Float) {
        if (widthPx <= 0f) return
        val next = (xPx / widthPx).coerceIn(0f, 1f)
        val bucket = ((next * 100f).roundToInt()) / 10
        if (bucket != lastHapticBucket) {
            lastHapticBucket = bucket
            haptics.tick()
        }
        onValueChange(next)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(FluentShapes.PillSlider)
            .background(palette.inactiveTileFill)
            .fluentElevationBorder(FluentShapes.PillSlider, palette.isDark)
            .fluentStylusHover(FluentShapes.PillSlider)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    updateFromX(offset.x, size.width.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateFromX(change.position.x, size.width.toFloat())
                }
            }
    ) {
        val trackWidthPx = with(density) { maxWidth.toPx() }
        val minThumbWidthDp = 40.dp
        val minThumbWidthPx = with(density) { minThumbWidthDp.toPx() }
        val fillWidthPx = minThumbWidthPx + (trackWidthPx - minThumbWidthPx).coerceAtLeast(0f) * clamped
        val fillWidthDp = with(density) { fillWidthPx.toDp() }

        // Luminous Fluent cyan fill pill
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(fillWidthDp)
                .clip(FluentShapes.PillSlider)
                .background(palette.accent)
        )

        // Embedded Fluent icon inside the left side of the bright cyan fill
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(40.dp)
        ) {
            FluentIcon(
                iconRes = iconRes,
                contentDescription = contentDescription,
                tint = palette.onAccent,
                size = 18.dp
            )
        }

        // Crisp tabular percentage text on the right (adapts contrast when fill covers it)
        val labelOverFill = clamped > 0.80f
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold
            ).tabularNums(),
            color = if (labelOverFill) palette.onAccent else palette.textPrimary,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp)
        )
    }
}

@Composable
private fun FluentMediaStrip(
    mediaState: MediaControlState,
    onMediaKey: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(FluentShapes.Control)
            .background(palette.cardFill)
            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
            .padding(horizontal = 12.dp, vertical = 8.dp)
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
                size = 17.dp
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
            horizontalArrangement = Arrangement.spacedBy(5.dp)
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
            .background(if (isPrimary) palette.accent else palette.inactiveTileFill)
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
            tint = if (isPrimary) palette.onAccent else palette.textPrimary,
            size = 15.dp
        )
    }
}

@Composable
private fun RootStatusChip(
    status: RootStatus,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current

    val (dotColor, text, showRetry) = when (status) {
        RootStatus.GRANTED -> Triple(palette.statusSuccess, "libsu Root", false)
        RootStatus.CHECKING -> Triple(palette.statusWarning, "Checking…", false)
        RootStatus.DENIED -> Triple(palette.statusDanger, "No Root", true)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(FluentShapes.Control)
            .background(palette.inactiveTileFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark
            )
            .fluentStylusHover(shape = FluentShapes.Control)
            .clickable(onClick = onClick)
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
            color = palette.textSecondary
        )
        if (showRetry) {
            FluentIcon(
                iconRes = FluentIcons.RefreshRegular,
                contentDescription = "Retry root",
                tint = palette.textSecondary,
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    val containerColor by animateColorAsState(
        targetValue = if (isActive) palette.accent else palette.inactiveTileFill,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "qsTileBg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isActive) palette.onAccent else palette.textPrimary,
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
                .height(50.dp)
                .clip(FluentShapes.Control)
                .background(containerColor)
                .fluentElevationBorder(
                    shape = FluentShapes.Control,
                    isDarkTheme = palette.isDark,
                    accentHighlight = if (isActive) palette.accent else null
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
                    tint = iconTint,
                    size = 21.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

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
private fun LiveSystemFooterBar(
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
            .background(palette.footerSurface)
            .padding(horizontal = 16.dp, vertical = 11.dp)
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

private fun formatToggleStatus(enabled: Boolean?): String {
    return when (enabled) {
        true -> "On"
        false -> "Off"
        null -> "—"
    }
}

private fun formatFreq(mhz: Int): String {
    return if (mhz >= 1000) {
        String.format(Locale.US, "%.1f GHz", mhz / 1000f)
    } else {
        "$mhz MHz"
    }
}
