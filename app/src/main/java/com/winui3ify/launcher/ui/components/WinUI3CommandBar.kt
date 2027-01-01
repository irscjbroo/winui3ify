package com.winui3ify.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.ui.theme.FluentMotion
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.tabularNums
import com.winui3ify.launcher.viewmodel.ActiveFlyout

/**
 * Docked WinUI 3 frosted Acrylic bottom command bar.
 *
 * Extends its frosted Acrylic backdrop seamlessly into Android's bottom navigation bar inset
 * so scrolling tiles and All Apps rows never peek out beneath the gesture pill, while centering
 * the interactive Fluent controls cleanly above the gesture bar.
 */
@Composable
fun WinUI3CommandBar(
    currentPage: Int,
    activeFlyout: ActiveFlyout,
    notificationCount: Int,
    quickSettings: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onStartClick: () -> Unit,
    onAllAppsClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()

    AcrylicSurface(
        shape = FluentShapes.DockedBar,
        tintColor = palette.dockTint,
        blurRadius = 28.dp,
        elevationShadow = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    StartDockButton(
                        isSelected = currentPage == 0 && activeFlyout == ActiveFlyout.NONE,
                        onClick = {
                            haptics.tick()
                            onStartClick()
                        }
                    )

                    StatefulCommandButton(
                        regularRes = FluentIcons.AppsRegular,
                        filledRes = FluentIcons.AppsFilled,
                        contentDescription = "All apps",
                        isSelected = currentPage == 1 && activeFlyout == ActiveFlyout.NONE,
                        onClick = {
                            haptics.tick()
                            onAllAppsClick()
                        }
                    )

                    StatefulCommandButton(
                        regularRes = FluentIcons.SearchRegular,
                        filledRes = FluentIcons.SearchFilled,
                        contentDescription = "Search apps",
                        isSelected = false,
                        onClick = {
                            haptics.tick()
                            onSearchClick()
                        }
                    )

                    StatefulCommandButton(
                        regularRes = FluentIcons.AlertRegular,
                        filledRes = FluentIcons.AlertFilled,
                        contentDescription = "Notification Center",
                        isSelected = activeFlyout == ActiveFlyout.NOTIFICATIONS,
                        showBadgeDot = notificationCount > 0,
                        onClick = {
                            haptics.tick()
                            onNotificationsClick()
                        }
                    )

                    StatefulCommandButton(
                        regularRes = FluentIcons.SettingsRegular,
                        filledRes = FluentIcons.SettingsFilled,
                        contentDescription = "Fluent Settings",
                        isSelected = activeFlyout == ActiveFlyout.SETTINGS,
                        onClick = {
                            haptics.tick()
                            onSettingsClick()
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.dp)
                        .background(palette.divider)
                )

                QuickSettingsDockPill(
                    isOpen = activeFlyout == ActiveFlyout.QUICK_SETTINGS,
                    quickSettings = quickSettings,
                    systemMetrics = systemMetrics,
                    onClick = {
                        haptics.tick()
                        onQuickSettingsClick()
                    }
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
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "startDockBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(42.dp)
            .clip(FluentShapes.Control)
            .background(bgColor)
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
    ) {
        Windows11StartIcon(
            size = 20.dp,
            isActive = isSelected
        )

        FluentActiveIndicatorPill(
            isActive = isSelected,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun StatefulCommandButton(
    @DrawableRes regularRes: Int,
    @DrawableRes filledRes: Int,
    contentDescription: String,
    isSelected: Boolean,
    showBadgeDot: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "cmdButtonBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(42.dp)
            .clip(FluentShapes.Control)
            .background(bgColor)
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
    ) {
        FluentStatefulIcon(
            regularRes = regularRes,
            filledRes = filledRes,
            isActive = isSelected,
            contentDescription = contentDescription,
            tint = if (isSelected) palette.accent else palette.textPrimary,
            size = 20.dp
        )

        if (showBadgeDot && !isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(palette.accent)
            )
        }

        FluentActiveIndicatorPill(
            isActive = isSelected,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )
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
    val bgColor by animateColorAsState(
        targetValue = if (isOpen) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "qsDockBg"
    )

    val rootDotColor = when (quickSettings.rootStatus) {
        RootStatus.GRANTED -> palette.statusSuccess
        RootStatus.CHECKING -> palette.statusWarning
        RootStatus.DENIED -> palette.statusDanger
    }

    val batteryIconRes = when {
        systemMetrics.isCharging -> FluentIcons.BatteryChargeFilled
        systemMetrics.batteryPercent >= 90 -> FluentIcons.BatteryFullFilled
        systemMetrics.batteryPercent <= 15 -> FluentIcons.BatteryWarningFilled
        else -> FluentIcons.BatteryMidRegular
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(42.dp)
            .clip(FluentShapes.Control)
            .background(bgColor)
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(rootDotColor)
            )
            FluentStatefulIcon(
                regularRes = if (quickSettings.wifiEnabled == false) FluentIcons.WifiOffRegular else FluentIcons.WifiRegular,
                filledRes = FluentIcons.WifiFilled,
                isActive = quickSettings.wifiEnabled == true,
                contentDescription = "Wi-Fi",
                tint = if (quickSettings.wifiEnabled == true) palette.textPrimary else palette.textTertiary,
                size = 15.dp
            )
            FluentStatefulIcon(
                regularRes = if (quickSettings.bluetoothEnabled == false) FluentIcons.BluetoothDisabledRegular else FluentIcons.BluetoothRegular,
                filledRes = FluentIcons.BluetoothFilled,
                isActive = quickSettings.bluetoothEnabled == true,
                contentDescription = "Bluetooth",
                tint = if (quickSettings.bluetoothEnabled == true) palette.textPrimary else palette.textTertiary,
                size = 15.dp
            )
            FluentIcon(
                iconRes = batteryIconRes,
                contentDescription = "Battery",
                tint = if (systemMetrics.batteryPercent <= 15 && !systemMetrics.isCharging) {
                    palette.statusDanger
                } else {
                    palette.textPrimary
                },
                size = 15.dp
            )
            Text(
                text = "${systemMetrics.batteryPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                    .tabularNums(),
                color = palette.textPrimary
            )
        }

        FluentActiveIndicatorPill(
            isActive = isOpen,
            activeWidth = 22.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
        )
    }
}
