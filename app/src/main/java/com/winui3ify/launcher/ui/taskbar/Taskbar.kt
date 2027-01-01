package com.winui3ify.launcher.ui.taskbar

import android.text.format.DateFormat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.AppIconImage
import com.winui3ify.launcher.ui.components.Windows11StartIcon
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Win11Taskbar(
    pinnedApps: List<AppInfo>,
    isStartMenuOpen: Boolean,
    isQuickSettingsOpen: Boolean,
    quickSettingsState: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onStartClick: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onQuickSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    AcrylicSurface(
        modifier = modifier.fillMaxWidth(),
        tintColor = palette.taskbarTint,
        blurRadius = 28.dp,
        topBorderOnly = true
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(58.dp)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            // Start button + centered pinned apps strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                StartTaskbarButton(
                    isOpen = isStartMenuOpen,
                    onClick = onStartClick
                )

                Spacer(modifier = Modifier.width(4.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(
                        items = pinnedApps,
                        key = { it.componentKey }
                    ) { app ->
                        PinnedTaskbarIcon(
                            app = app,
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Right system tray: Quick Settings trigger + Clock
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                QuickSettingsTrayButton(
                    isOpen = isQuickSettingsOpen,
                    quickSettingsState = quickSettingsState,
                    systemMetrics = systemMetrics,
                    onClick = onQuickSettingsClick
                )

                TaskbarClock(
                    onClick = onQuickSettingsClick
                )
            }
        }
    }
}

@Composable
private fun StartTaskbarButton(
    isOpen: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(6.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isOpen) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(140),
        label = "startButtonBg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .background(bgColor)
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Windows11StartIcon(
            size = 22.dp,
            isActive = isOpen
        )

        if (isOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(16.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.accent)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedTaskbarIcon(
    app: AppInfo,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val shape = RoundedCornerShape(6.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(44.dp)
            .clip(shape)
            .fluentStylusHover(shape = shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        AppIconImage(
            app = app,
            size = 28.dp
        )
    }
}

@Composable
private fun QuickSettingsTrayButton(
    isOpen: Boolean,
    quickSettingsState: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(6.dp)
    val bgColor by animateColorAsState(
        targetValue = if (isOpen) palette.cardFillActive else Color.Transparent,
        animationSpec = tween(140),
        label = "qsTrayBg"
    )

    val wifiIcon = if (quickSettingsState.wifiEnabled == false) {
        Icons.Rounded.WifiOff
    } else {
        Icons.Rounded.Wifi
    }

    val btIcon = if (quickSettingsState.bluetoothEnabled == false) {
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

    val rootDotColor = when (quickSettingsState.rootStatus) {
        RootStatus.GRANTED -> palette.statusSuccess
        RootStatus.CHECKING -> palette.statusWarning
        RootStatus.DENIED -> palette.statusDanger
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .height(40.dp)
            .clip(shape)
            .background(bgColor)
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(rootDotColor)
        )
        Icon(
            imageVector = wifiIcon,
            contentDescription = "Wi-Fi",
            tint = if (quickSettingsState.wifiEnabled == true) {
                palette.textPrimary
            } else {
                palette.textTertiary
            },
            modifier = Modifier.size(16.dp)
        )
        Icon(
            imageVector = btIcon,
            contentDescription = "Bluetooth",
            tint = if (quickSettingsState.bluetoothEnabled == true) {
                palette.textPrimary
            } else {
                palette.textTertiary
            },
            modifier = Modifier.size(16.dp)
        )
        Icon(
            imageVector = batteryIcon,
            contentDescription = "Battery ${systemMetrics.batteryPercent}%",
            tint = if (systemMetrics.batteryPercent <= 15 && !systemMetrics.isCharging) {
                palette.statusDanger
            } else {
                palette.textPrimary
            },
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun TaskbarClock(
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(6.dp)

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayToNextSecond = 1_000L - (nowMillis % 1_000L)
            delay(delayToNextSecond.coerceAtLeast(250L))
        }
    }

    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormat = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
    }
    val dateFormat = remember {
        SimpleDateFormat("M/d/yyyy", Locale.getDefault())
    }

    val date = remember(nowMillis) { Date(nowMillis) }
    val timeText = timeFormat.format(date)
    val dateText = dateFormat.format(date)

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .height(40.dp)
            .clip(shape)
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Text(
            text = timeText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                lineHeight = 14.sp
            ),
            color = palette.textPrimary,
            textAlign = TextAlign.End
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 12.sp
            ),
            color = palette.textSecondary,
            textAlign = TextAlign.End
        )
    }
}
