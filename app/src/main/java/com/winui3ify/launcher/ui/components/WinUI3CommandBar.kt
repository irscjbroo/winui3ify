package com.winui3ify.launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * Floating WinUI 3 frosted Acrylic command bar blending Windows Phone 8.1's bottom
 * Start / Apps / Search navigation with WinUI 3's translucent glass Quick Settings tray.
 */
@Composable
fun WinUI3CommandBar(
    currentPage: Int,
    isQuickSettingsOpen: Boolean,
    quickSettings: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onStartClick: () -> Unit,
    onAllAppsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val dockShape = RoundedCornerShape(16.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        AcrylicSurface(
            shape = dockShape,
            tintColor = palette.dockTint,
            blurRadius = 30.dp,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StartDockButton(
                        isSelected = currentPage == 0 && !isQuickSettingsOpen,
                        onClick = onStartClick
                    )

                    CommandIconButton(
                        icon = Icons.Rounded.Apps,
                        contentDescription = "All apps",
                        isSelected = currentPage == 1 && !isQuickSettingsOpen,
                        onClick = onAllAppsClick
                    )

                    CommandIconButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = "Search apps",
                        isSelected = false,
                        onClick = onSearchClick
                    )
                }

                // Vertical 1px Fluent divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(palette.divider)
                )

                // Quick Settings / Action Center status pill
                QuickSettingsDockPill(
                    isOpen = isQuickSettingsOpen,
                    quickSettings = quickSettings,
                    systemMetrics = systemMetrics,
                    onClick = onQuickSettingsClick
                )
            }
        }
    }
}

@Composable
private fun StartDockButton(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(150),
        label = "startDockBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(bgColor)
            .fluentStylusHover(shape)
            .clickable(onClick = onClick)
    ) {
        Windows11StartIcon(
            size = 21.dp,
            isActive = isSelected
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(16.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }
    }
}

@Composable
private fun CommandIconButton(
    icon: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(150),
        label = "cmdIconBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(bgColor)
            .fluentStylusHover(shape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isSelected) palette.accent else palette.textPrimary,
            modifier = Modifier.size(21.dp)
        )

        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(16.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }
    }
}

@Composable
private fun QuickSettingsDockPill(
    isOpen: Boolean,
    quickSettings: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isOpen) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(150),
        label = "qsDockBg"
    )

    val rootDotColor = when (quickSettings.rootStatus) {
        RootStatus.GRANTED -> palette.statusSuccess
        RootStatus.CHECKING -> palette.statusWarning
        RootStatus.DENIED -> palette.statusDanger
    }

    val wifiIcon = if (quickSettings.wifiEnabled == false) {
        Icons.Rounded.WifiOff
    } else {
        Icons.Rounded.Wifi
    }

    val btIcon = if (quickSettings.bluetoothEnabled == false) {
        Icons.Rounded.BluetoothDisabled
    } else {
        Icons.Rounded.Bluetooth
    }

    val batteryIcon = when {
        systemMetrics.isCharging -> Icons.Rounded.BatteryChargingFull
        systemMetrics.batteryPercent >= 90 -> Icons.Rounded.BatteryFull
        systemMetrics.batteryPercent <= 15 -> Icons.Rounded.BatteryAlert
        else -> Icons.Rounded.BatteryStd
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .height(40.dp)
            .clip(shape)
            .background(bgColor)
            .fluentStylusHover(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(rootDotColor)
        )
        Icon(
            imageVector = wifiIcon,
            contentDescription = "Wi-Fi",
            tint = if (quickSettings.wifiEnabled == true) {
                palette.textPrimary
            } else {
                palette.textTertiary
            },
            modifier = Modifier.size(16.dp)
        )
        Icon(
            imageVector = btIcon,
            contentDescription = "Bluetooth",
            tint = if (quickSettings.bluetoothEnabled == true) {
                palette.textPrimary
            } else {
                palette.textTertiary
            },
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(1.dp))
        Icon(
            imageVector = batteryIcon,
            contentDescription = "Battery",
            tint = if (systemMetrics.batteryPercent <= 15 && !systemMetrics.isCharging) {
                palette.statusDanger
            } else {
                palette.textPrimary
            },
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "${systemMetrics.batteryPercent}%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
    }
}
