package com.winui3ify.launcher.ui.quicksettings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.viewmodel.LauncherViewModel
import java.util.Locale

@Composable
fun QuickSettingsFlyout(
    visible: Boolean,
    state: QuickSettingsState,
    metrics: SystemMetrics,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onRetryRoot: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 5 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(tween(140)) + scaleIn(
            initialScale = 0.96f,
            animationSpec = tween(150)
        ),
        exit = slideOutVertically(
            targetOffsetY = { it / 6 },
            animationSpec = tween(120)
        ) + fadeOut(tween(100)),
        modifier = modifier
    ) {
        QuickSettingsCard(
            state = state,
            metrics = metrics,
            onToggleWifi = onToggleWifi,
            onToggleBluetooth = onToggleBluetooth,
            onToggleDarkMode = onToggleDarkMode,
            onRetryRoot = onRetryRoot
        )
    }
}

@Composable
private fun QuickSettingsCard(
    state: QuickSettingsState,
    metrics: SystemMetrics,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onRetryRoot: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    val isRootGranted = state.rootStatus == RootStatus.GRANTED

    AcrylicSurface(
        shape = RoundedCornerShape(14.dp),
        tintColor = palette.flyoutTint,
        blurRadius = 30.dp,
        modifier = Modifier
            .widthIn(min = 290.dp, max = 360.dp)
            .fillMaxWidth(0.92f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header + Root Status Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
            ) {
                Text(
                    text = "Quick Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )

                RootStatusBadge(
                    status = state.rootStatus,
                    onRetryClick = onRetryRoot
                )
            }

            // Graceful root-unavailable notice
            if (state.rootStatus == RootStatus.DENIED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.statusDanger.copy(alpha = 0.14f))
                        .border(
                            width = hairlineDp,
                            color = palette.statusDanger.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = palette.statusDanger,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = state.rootDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Windows 11 3-across Quick Settings toggles powered by libsu
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                QuickSettingTile(
                    label = "Wi-Fi",
                    statusText = formatToggleStatus(state.wifiEnabled, isRootGranted),
                    icon = if (state.wifiEnabled == false) {
                        Icons.Rounded.WifiOff
                    } else {
                        Icons.Rounded.Wifi
                    },
                    isActive = state.wifiEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_WIFI,
                    enabled = isRootGranted,
                    onClick = onToggleWifi,
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Bluetooth",
                    statusText = formatToggleStatus(state.bluetoothEnabled, isRootGranted),
                    icon = if (state.bluetoothEnabled == false) {
                        Icons.Rounded.BluetoothDisabled
                    } else {
                        Icons.Rounded.Bluetooth
                    },
                    isActive = state.bluetoothEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_BLUETOOTH,
                    enabled = isRootGranted,
                    onClick = onToggleBluetooth,
                    modifier = Modifier.weight(1f)
                )

                QuickSettingTile(
                    label = "Dark Mode",
                    statusText = formatToggleStatus(state.darkModeEnabled, isRootGranted),
                    icon = if (state.darkModeEnabled == true) {
                        Icons.Rounded.DarkMode
                    } else {
                        Icons.Rounded.LightMode
                    },
                    isActive = state.darkModeEnabled == true,
                    isBusy = state.busyToggle == LauncherViewModel.TOGGLE_DARK_MODE,
                    enabled = isRootGranted,
                    onClick = onToggleDarkMode,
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

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                thickness = hairlineDp,
                color = palette.divider
            )

            // Live Battery & CPU Info Footer Row
            LiveSystemInfoRow(
                metrics = metrics,
                isRootGranted = isRootGranted
            )
        }
    }
}

@Composable
private fun RootStatusBadge(
    status: RootStatus,
    onRetryClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(50)
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    val (dotColor, text, canRetry) = when (status) {
        RootStatus.GRANTED -> Triple(palette.statusSuccess, "libsu Root", false)
        RootStatus.CHECKING -> Triple(palette.statusWarning, "Checking…", false)
        RootStatus.DENIED -> Triple(palette.statusDanger, "No Root • Retry", true)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .clip(shape)
            .background(dotColor.copy(alpha = 0.14f))
            .border(hairlineDp, dotColor.copy(alpha = 0.4f), shape)
            .fluentStylusHover(shape = shape, enabled = canRetry)
            .then(
                if (canRetry) Modifier.clickable(onClick = onRetryClick) else Modifier
            )
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(dotColor)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
        if (canRetry) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Retry root",
                tint = palette.textPrimary,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun QuickSettingTile(
    label: String,
    statusText: String,
    icon: ImageVector,
    isActive: Boolean,
    isBusy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val tileShape = RoundedCornerShape(8.dp)
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    val containerColor by animateColorAsState(
        targetValue = when {
            isActive && enabled -> palette.accent
            isActive -> palette.accent.copy(alpha = 0.45f)
            else -> palette.cardFill
        },
        animationSpec = tween(160),
        label = "qsTileBg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isActive && enabled) palette.onAccent else palette.textPrimary,
        animationSpec = tween(160),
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
                .clip(tileShape)
                .background(containerColor)
                .border(
                    width = hairlineDp,
                    color = if (isActive && enabled) {
                        palette.accent
                    } else {
                        palette.hairlineStroke
                    },
                    shape = tileShape
                )
                .fluentStylusHover(shape = tileShape)
                .clickable(onClick = onClick)
        ) {
            if (isBusy) {
                CircularProgressIndicator(
                    color = iconTint,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) iconTint else iconTint.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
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

    val batteryIcon = when {
        metrics.isCharging -> Icons.Rounded.BatteryChargingFull
        metrics.batteryPercent >= 90 -> Icons.Rounded.BatteryFull
        metrics.batteryPercent <= 15 -> Icons.Rounded.BatteryAlert
        else -> Icons.Rounded.BatteryStd
    }

    val batteryLabel = buildString {
        append("${metrics.batteryPercent}%")
        if (metrics.isCharging) append(" ⚡")
        metrics.batteryTempC?.let { temp ->
            append(String.format(Locale.US, " • %.1f°C", temp))
        }
    }

    val cpuLabel = buildString {
        val usage = metrics.cpuUsagePercent
        val freq = metrics.cpuFreqMhz
        when {
            usage != null && freq != null -> append("CPU $usage% • ${formatFreq(freq)}")
            usage != null -> append("CPU $usage% • ${metrics.cpuCores}c")
            freq != null -> append("CPU ${formatFreq(freq)} • ${metrics.cpuCores}c")
            else -> append(
                if (isRootGranted) "CPU sampling… (${metrics.cpuCores}c)" else "CPU ${metrics.cpuCores} cores"
            )
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardFill.copy(alpha = palette.cardFill.alpha * 0.45f))
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = batteryIcon,
                contentDescription = "Battery",
                tint = if (metrics.batteryPercent <= 15 && !metrics.isCharging) {
                    palette.statusDanger
                } else {
                    palette.textPrimary
                },
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = batteryLabel,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Memory,
                contentDescription = "CPU info",
                tint = palette.accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = cpuLabel,
                style = MaterialTheme.typography.labelSmall,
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
