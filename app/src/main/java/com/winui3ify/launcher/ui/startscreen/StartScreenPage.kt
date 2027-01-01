package com.winui3ify.launcher.ui.startscreen

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.data.PinnedTile
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.data.TileSize
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.AppIconImage
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GRID_COLUMNS = 6
private val TILE_GAP = 8.dp

@Composable
fun StartScreenPage(
    pinnedTiles: List<PinnedTile>,
    selectedEditTileKey: String?,
    quickSettings: QuickSettingsState,
    systemMetrics: SystemMetrics,
    onAppClick: (AppInfo) -> Unit,
    onSelectEditTile: (String?) -> Unit,
    onCycleTileSize: (String) -> Unit,
    onMoveTile: (String, Int) -> Unit,
    onUnpinApp: (AppInfo) -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val scrollState = rememberScrollState()

    val tileItems = remember(pinnedTiles) {
        buildList {
            add(StartTileItem.ClockTelemetryHero)
            add(StartTileItem.RootQuickHero)
            pinnedTiles.forEach { add(StartTileItem.AppLiveTile(it)) }
        }
    }
    val packedGrid = remember(tileItems) { packStartTiles(tileItems, GRID_COLUMNS) }
    val selectedTile = remember(pinnedTiles, selectedEditTileKey) {
        pinnedTiles.firstOrNull { it.app.componentKey == selectedEditTileKey }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                enabled = selectedEditTileKey != null,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onSelectEditTile(null) }
            )
            .verticalScroll(scrollState)
            // Classic WP 8.1 asymmetric right gutter subtly hinting at All Apps on the right
            .padding(start = 14.dp, end = 18.dp, top = 12.dp, bottom = 104.dp)
    ) {
        // Floating WinUI 3 tile customization bar when a tile is long-pressed (WP 8.1 edit mode)
        AnimatedVisibility(
            visible = selectedTile != null,
            enter = expandVertically(tween(150)) + fadeIn(tween(150)),
            exit = shrinkVertically(tween(120)) + fadeOut(tween(120))
        ) {
            if (selectedTile != null) {
                TileEditActionBar(
                    tile = selectedTile,
                    onResize = { onCycleTileSize(selectedTile.app.componentKey) },
                    onMoveUp = { onMoveTile(selectedTile.app.componentKey, -1) },
                    onMoveDown = { onMoveTile(selectedTile.app.componentKey, 1) },
                    onUnpin = { onUnpinApp(selectedTile.app) },
                    onDone = { onSelectEditTile(null) },
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
        }

        // 6-column WP 8.1 Live Tile Mosaic rendered in WinUI 3 Frosted Acrylic Glass
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val unitSize = (maxWidth - TILE_GAP * (GRID_COLUMNS - 1)) / GRID_COLUMNS
            val totalHeight = if (packedGrid.totalRows > 0) {
                unitSize * packedGrid.totalRows + TILE_GAP * (packedGrid.totalRows - 1)
            } else {
                0.dp
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeight)
            ) {
                for (placed in packedGrid.placements) {
                    val tileWidth = unitSize * placed.colSpan + TILE_GAP * (placed.colSpan - 1)
                    val tileHeight = unitSize * placed.rowSpan + TILE_GAP * (placed.rowSpan - 1)
                    val offsetX = (unitSize + TILE_GAP) * placed.col
                    val offsetY = (unitSize + TILE_GAP) * placed.row

                    val isEditModeActive = selectedEditTileKey != null
                    val isSelected = selectedEditTileKey == placed.item.key
                    val tileAlpha by animateFloatAsState(
                        targetValue = when {
                            !isEditModeActive -> 1f
                            isSelected -> 1f
                            else -> 0.42f
                        },
                        animationSpec = tween(160),
                        label = "tileEditAlpha"
                    )
                    val tileScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.025f else 1f,
                        animationSpec = tween(160),
                        label = "tileEditScale"
                    )

                    Box(
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .size(width = tileWidth, height = tileHeight)
                            .zIndex(if (isSelected) 2f else 0f)
                            .alpha(tileAlpha)
                            .scale(tileScale)
                    ) {
                        when (val item = placed.item) {
                            StartTileItem.ClockTelemetryHero -> {
                                ClockTelemetryLiveTile(
                                    metrics = systemMetrics,
                                    onClick = {
                                        if (isEditModeActive) onSelectEditTile(null)
                                        else onOpenQuickSettings()
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            StartTileItem.RootQuickHero -> {
                                RootQuickStatusLiveTile(
                                    quickSettings = quickSettings,
                                    onClick = {
                                        if (isEditModeActive) onSelectEditTile(null)
                                        else onOpenQuickSettings()
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            is StartTileItem.AppLiveTile -> {
                                AppLiveTileView(
                                    tile = item.pinnedTile,
                                    isSelectedForEdit = isSelected,
                                    onClick = {
                                        if (isEditModeActive) {
                                            if (isSelected) onSelectEditTile(null)
                                            else onSelectEditTile(item.pinnedTile.app.componentKey)
                                        } else {
                                            onAppClick(item.pinnedTile.app)
                                        }
                                    },
                                    onLongClick = {
                                        onSelectEditTile(item.pinnedTile.app.componentKey)
                                    },
                                    onCycleSize = {
                                        onCycleTileSize(item.pinnedTile.app.componentKey)
                                    },
                                    onUnpin = {
                                        onUnpinApp(item.pinnedTile.app)
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Signature Windows Phone 8.1 bottom-right "All apps →" button reimagined in WinUI 3 glass
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            val pillShape = RoundedCornerShape(50)
            AcrylicSurface(
                shape = pillShape,
                tintColor = palette.tileTint,
                blurRadius = 22.dp,
                modifier = Modifier
                    .fluentStylusHover(shape = pillShape)
                    .clickable(onClick = onOpenAllApps)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = "All apps",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = palette.textPrimary
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(palette.accentSubtle)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open All apps",
                            tint = palette.accent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockTelemetryLiveTile(
    metrics: SystemMetrics,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)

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
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", Locale.getDefault())
    }
    val amPmFormat = remember {
        SimpleDateFormat("a", Locale.getDefault())
    }
    val dateFormat = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
    }

    val date = remember(nowMillis) { Date(nowMillis) }
    val timeText = timeFormat.format(date)
    val amPmText = if (is24Hour) "" else amPmFormat.format(date)
    val dateText = dateFormat.format(date)

    val batteryIcon = when {
        metrics.isCharging -> Icons.Rounded.BatteryChargingFull
        metrics.batteryPercent >= 90 -> Icons.Rounded.BatteryFull
        metrics.batteryPercent <= 15 -> Icons.Rounded.BatteryAlert
        else -> Icons.Rounded.BatteryStd
    }

    val cpuSummary = when {
        metrics.cpuUsagePercent != null -> "CPU ${metrics.cpuUsagePercent}%"
        metrics.cpuFreqMhz != null -> "${metrics.cpuFreqMhz} MHz"
        else -> "${metrics.cpuCores} cores"
    }

    AcrylicSurface(
        shape = shape,
        tintColor = palette.tileTintAccent,
        blurRadius = 26.dp,
        modifier = modifier
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            // Top row: Live Clock + Date (WP 8.1 light typography, WinUI 3 clarity)
            Column {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displaySmall,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                    if (amPmText.isNotEmpty()) {
                        Text(
                            text = amPmText,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom live telemetry strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = batteryIcon,
                        contentDescription = "Battery",
                        tint = if (metrics.batteryPercent <= 15 && !metrics.isCharging) {
                            palette.statusDanger
                        } else {
                            palette.accent
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = buildString {
                            append("${metrics.batteryPercent}%")
                            metrics.batteryTempC?.let {
                                append(String.format(Locale.US, " • %.0f°C", it))
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = "CPU",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = cpuSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun RootQuickStatusLiveTile(
    quickSettings: QuickSettingsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)

    val (statusLabel, statusTint) = when (quickSettings.rootStatus) {
        RootStatus.GRANTED -> "Root Active" to palette.statusSuccess
        RootStatus.CHECKING -> "Checking…" to palette.statusWarning
        RootStatus.DENIED -> "No Root" to palette.statusDanger
    }

    AcrylicSurface(
        shape = shape,
        tintColor = palette.tileTint,
        blurRadius = 26.dp,
        modifier = modifier
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = statusLabel,
                    tint = statusTint,
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusTint)
                )
            }

            // Live mini toggle state glyphs
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (quickSettings.wifiEnabled == false) {
                        Icons.Rounded.WifiOff
                    } else {
                        Icons.Rounded.Wifi
                    },
                    contentDescription = "Wi-Fi",
                    tint = if (quickSettings.wifiEnabled == true) {
                        palette.accent
                    } else {
                        palette.textTertiary
                    },
                    modifier = Modifier.size(16.dp)
                )
                Icon(
                    imageVector = if (quickSettings.bluetoothEnabled == false) {
                        Icons.Rounded.BluetoothDisabled
                    } else {
                        Icons.Rounded.Bluetooth
                    },
                    contentDescription = "Bluetooth",
                    tint = if (quickSettings.bluetoothEnabled == true) {
                        palette.accent
                    } else {
                        palette.textTertiary
                    },
                    modifier = Modifier.size(16.dp)
                )
                Icon(
                    imageVector = if (quickSettings.darkModeEnabled == true) {
                        Icons.Rounded.DarkMode
                    } else {
                        Icons.Rounded.LightMode
                    },
                    contentDescription = "Theme",
                    tint = if (quickSettings.darkModeEnabled == true) {
                        palette.accent
                    } else {
                        palette.textSecondary
                    },
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppLiveTileView(
    tile: PinnedTile,
    isSelectedForEdit: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCycleSize: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(if (tile.size == TileSize.SMALL) 8.dp else 10.dp)
    val selectedBorderModifier = if (isSelectedForEdit) {
        Modifier.border(1.5.dp, palette.accent, shape)
    } else {
        Modifier
    }

    Box(modifier = modifier) {
        AcrylicSurface(
            shape = shape,
            tintColor = palette.tileTint,
            blurRadius = 24.dp,
            modifier = Modifier
                .fillMaxSize()
                .then(selectedBorderModifier)
                .fluentStylusHover(shape = shape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
        ) {
            when (tile.size) {
                TileSize.SMALL -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        AppIconImage(
                            app = tile.app,
                            size = 30.dp
                        )
                    }
                }

                TileSize.MEDIUM -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    ) {
                        AppIconImage(
                            app = tile.app,
                            size = 40.dp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(bottom = 12.dp)
                        )
                        Text(
                            text = tile.app.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.BottomStart)
                        )
                    }
                }

                TileSize.WIDE -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        AppIconImage(
                            app = tile.app,
                            size = 46.dp
                        )
                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = tile.app.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap to open • Hold to resize",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Classic WP 8.1 corner action badges on Medium & Wide tiles in edit mode
        if (isSelectedForEdit && tile.size != TileSize.SMALL) {
            TileCornerBadge(
                icon = Icons.Rounded.Close,
                contentDescription = "Unpin ${tile.app.label}",
                onClick = onUnpin,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            )
            TileCornerBadge(
                icon = Icons.Rounded.AspectRatio,
                contentDescription = "Resize ${tile.app.label}",
                onClick = onCycleSize,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
            )
        }
    }
}

@Composable
private fun TileCornerBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(palette.flyoutTint)
            .border(hairlineDp, palette.accent, CircleShape)
            .fluentStylusHover(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.textPrimary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@Composable
private fun TileEditActionBar(
    tile: PinnedTile,
    onResize: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUnpin: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(12.dp)

    AcrylicSurface(
        shape = shape,
        tintColor = palette.flyoutTint,
        blurRadius = 26.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tile.app.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tile size: ${tile.size.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent
                )
            }

            EditBarIconButton(
                icon = Icons.Rounded.AspectRatio,
                contentDescription = "Cycle tile size",
                onClick = onResize
            )
            EditBarIconButton(
                icon = Icons.Rounded.ArrowUpward,
                contentDescription = "Move tile earlier",
                onClick = onMoveUp
            )
            EditBarIconButton(
                icon = Icons.Rounded.ArrowDownward,
                contentDescription = "Move tile later",
                onClick = onMoveDown
            )
            EditBarIconButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Unpin tile",
                onClick = onUnpin
            )
            EditBarIconButton(
                icon = Icons.Rounded.Check,
                contentDescription = "Finish editing",
                tintAccent = true,
                onClick = onDone
            )
        }
    }
}

@Composable
private fun EditBarIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tintAccent: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(8.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .clip(shape)
            .background(if (tintAccent) palette.accentSubtle else palette.cardFill)
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (tintAccent) palette.accent else palette.textPrimary,
            modifier = Modifier.size(17.dp)
        )
    }
}
