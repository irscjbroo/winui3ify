package com.winui3ify.launcher.ui.startscreen

import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import com.winui3ify.launcher.ui.components.FluentIcon
import com.winui3ify.launcher.ui.components.FluentIcons
import com.winui3ify.launcher.ui.components.FluentStatefulIcon
import com.winui3ify.launcher.ui.components.MicaSurface
import com.winui3ify.launcher.ui.components.fluentElevationBorder
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.components.rememberFluentHaptics
import com.winui3ify.launcher.ui.theme.FluentMotion
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.LocalFluentSettings
import com.winui3ify.launcher.ui.theme.tabularNums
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
    liveSnippetsByPackage: Map<String, String>,
    onAppClick: (AppInfo) -> Unit,
    onSelectEditTile: (String?) -> Unit,
    onCycleTileSize: (String) -> Unit,
    onUnpinApp: (AppInfo) -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val settings = LocalFluentSettings.current
    val haptics = rememberFluentHaptics()
    val scrollState = rememberScrollState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val tileItems = remember(pinnedTiles) {
        buildList {
            add(StartTileItem.ClockTelemetryHero)
            add(StartTileItem.RootQuickHero)
            pinnedTiles.forEach { add(StartTileItem.AppLiveTile(it)) }
        }
    }
    val packedGrid = remember(tileItems) { packStartTiles(tileItems, GRID_COLUMNS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                enabled = selectedEditTileKey != null,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onSelectEditTile(null) }
            )
            .statusBarsPadding()
            .verticalScroll(scrollState)
            // Classic WP 8.1 asymmetric right gutter + clear bottom clearance above docked command bar
            .padding(
                start = 14.dp,
                end = 18.dp,
                top = if (selectedEditTileKey != null) 72.dp else 12.dp,
                bottom = navBarBottom + 78.dp
            )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val unitSize = (maxWidth - TILE_GAP * (GRID_COLUMNS - 1)) / GRID_COLUMNS
            val totalHeight = if (packedGrid.totalRows > 0) {
                unitSize * packedGrid.totalRows + TILE_GAP * (packedGrid.totalRows - 1)
            } else {
                0.dp
            }
            val liveTileShape = FluentShapes.liveTile(settings.liveTileRadiusDp)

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
                        animationSpec = tween(
                            durationMillis = FluentMotion.STANDARD_DURATION_MS,
                            easing = FluentMotion.StandardEasing
                        ),
                        label = "tileEditAlpha"
                    )
                    val tileScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.02f else 1f,
                        animationSpec = tween(
                            durationMillis = FluentMotion.STANDARD_DURATION_MS,
                            easing = FluentMotion.StandardEasing
                        ),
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
                                    shape = liveTileShape,
                                    onClick = {
                                        if (isEditModeActive) onSelectEditTile(null)
                                        else {
                                            haptics.tick()
                                            onOpenQuickSettings()
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            StartTileItem.RootQuickHero -> {
                                RootQuickStatusLiveTile(
                                    quickSettings = quickSettings,
                                    shape = liveTileShape,
                                    onClick = {
                                        if (isEditModeActive) onSelectEditTile(null)
                                        else {
                                            haptics.tick()
                                            onOpenQuickSettings()
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            is StartTileItem.AppLiveTile -> {
                                AppLiveTileView(
                                    tile = item.pinnedTile,
                                    shape = liveTileShape,
                                    isSelectedForEdit = isSelected,
                                    liveNotificationSnippet = liveSnippetsByPackage[item.pinnedTile.app.packageName],
                                    onClick = {
                                        if (isEditModeActive) {
                                            haptics.tick()
                                            if (isSelected) onSelectEditTile(null)
                                            else onSelectEditTile(item.pinnedTile.app.componentKey)
                                        } else {
                                            onAppClick(item.pinnedTile.app)
                                        }
                                    },
                                    onLongClick = {
                                        haptics.contextClick()
                                        onSelectEditTile(item.pinnedTile.app.componentKey)
                                    },
                                    onCycleSize = {
                                        haptics.tick()
                                        onCycleTileSize(item.pinnedTile.app.componentKey)
                                    },
                                    onUnpin = {
                                        haptics.contextClick()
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

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            MicaSurface(
                shape = FluentShapes.Control,
                tintColor = palette.micaTileTint,
                modifier = Modifier
                    .fluentStylusHover(shape = FluentShapes.Control)
                    .clickable {
                        haptics.tick()
                        onOpenAllApps()
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 9.dp, bottom = 9.dp)
                ) {
                    Text(
                        text = "All apps",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textPrimary
                    )
                    FluentIcon(
                        iconRes = FluentIcons.ArrowRightRegular,
                        contentDescription = "Open All apps",
                        tint = palette.accent,
                        size = 16.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockTelemetryLiveTile(
    metrics: SystemMetrics,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalFluentPalette.current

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
    val amPmFormat = remember { SimpleDateFormat("a", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEEE, MMM d", Locale.getDefault()) }

    val date = remember(nowMillis) { Date(nowMillis) }
    val timeText = timeFormat.format(date)
    val amPmText = if (is24Hour) "" else amPmFormat.format(date)
    val dateText = dateFormat.format(date)

    val batteryIconRes = when {
        metrics.isCharging -> FluentIcons.BatteryChargeFilled
        metrics.batteryPercent >= 90 -> FluentIcons.BatteryFullFilled
        metrics.batteryPercent <= 15 -> FluentIcons.BatteryWarningFilled
        else -> FluentIcons.BatteryMidRegular
    }

    val telemetrySummary = buildString {
        if (metrics.cpuUsagePercent != null) {
            append("CPU ${metrics.cpuUsagePercent}%")
        } else if (metrics.cpuFreqMhz != null) {
            append("${metrics.cpuFreqMhz}MHz")
        } else {
            append("${metrics.cpuCores}c")
        }
        if (metrics.ramTotalMb > 0) {
            append(" • RAM ${metrics.ramUsedPercent}%")
        }
    }

    MicaSurface(
        shape = shape,
        tintColor = palette.micaTileAccentTint,
        modifier = modifier
            .fluentStylusHover(shape = shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displaySmall.tabularNums(),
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FluentIcon(
                        iconRes = batteryIconRes,
                        contentDescription = "Battery",
                        tint = if (metrics.batteryPercent <= 15 && !metrics.isCharging) {
                            palette.statusDanger
                        } else {
                            palette.accent
                        },
                        size = 15.dp
                    )
                    Text(
                        text = "${metrics.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = palette.textPrimary,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.CpuRegular,
                        contentDescription = "CPU and RAM",
                        tint = palette.textSecondary,
                        size = 14.dp
                    )
                    Text(
                        text = telemetrySummary,
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RootQuickStatusLiveTile(
    quickSettings: QuickSettingsState,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    val (statusLabel, statusTint, shieldRegular, shieldFilled) = when (quickSettings.rootStatus) {
        RootStatus.GRANTED -> Quadruple(
            "Root Active",
            palette.statusSuccess,
            FluentIcons.ShieldCheckRegular,
            FluentIcons.ShieldCheckFilled
        )
        RootStatus.CHECKING -> Quadruple(
            "Checking…",
            palette.statusWarning,
            FluentIcons.ShieldRegular,
            FluentIcons.ShieldFilled
        )
        RootStatus.DENIED -> Quadruple(
            "No Root",
            palette.statusDanger,
            FluentIcons.ShieldErrorRegular,
            FluentIcons.ShieldErrorFilled
        )
    }

    MicaSurface(
        shape = shape,
        tintColor = palette.micaTileTint,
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
                FluentStatefulIcon(
                    regularRes = shieldRegular,
                    filledRes = shieldFilled,
                    isActive = quickSettings.rootStatus == RootStatus.GRANTED,
                    contentDescription = statusLabel,
                    tint = statusTint,
                    size = 19.dp
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusTint)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FluentStatefulIcon(
                    regularRes = if (quickSettings.wifiEnabled == false) FluentIcons.WifiOffRegular else FluentIcons.WifiRegular,
                    filledRes = FluentIcons.WifiFilled,
                    isActive = quickSettings.wifiEnabled == true,
                    contentDescription = "Wi-Fi",
                    tint = if (quickSettings.wifiEnabled == true) palette.accent else palette.textTertiary,
                    size = 16.dp
                )
                FluentStatefulIcon(
                    regularRes = if (quickSettings.bluetoothEnabled == false) FluentIcons.BluetoothDisabledRegular else FluentIcons.BluetoothRegular,
                    filledRes = FluentIcons.BluetoothFilled,
                    isActive = quickSettings.bluetoothEnabled == true,
                    contentDescription = "Bluetooth",
                    tint = if (quickSettings.bluetoothEnabled == true) palette.accent else palette.textTertiary,
                    size = 16.dp
                )
                FluentStatefulIcon(
                    regularRes = FluentIcons.SunnyRegular,
                    filledRes = FluentIcons.MoonFilled,
                    isActive = quickSettings.darkModeEnabled == true,
                    contentDescription = "Theme",
                    tint = if (quickSettings.darkModeEnabled == true) palette.accent else palette.textSecondary,
                    size = 16.dp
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

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppLiveTileView(
    tile: PinnedTile,
    shape: androidx.compose.ui.graphics.Shape,
    isSelectedForEdit: Boolean,
    liveNotificationSnippet: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onCycleSize: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    Box(modifier = modifier) {
        MicaSurface(
            shape = shape,
            tintColor = palette.micaTileTint,
            accentBorder = if (isSelectedForEdit) palette.accent else null,
            modifier = Modifier
                .fillMaxSize()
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
                            size = 28.dp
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
                            size = 38.dp,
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
                    if (!liveNotificationSnippet.isNullOrBlank()) {
                        // Active Live Tile notification layout
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            AppIconImage(
                                app = tile.app,
                                size = 44.dp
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
                                    text = liveNotificationSnippet,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        // Clean WP 8.1 × WinUI 3 Wide Tile: centered icon + bottom-left crisp label, no filler text
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            AppIconImage(
                                app = tile.app,
                                size = 46.dp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(bottom = 12.dp)
                            )
                            Text(
                                text = tile.app.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.BottomStart)
                            )
                        }
                    }
                }
            }
        }

        if (isSelectedForEdit && tile.size != TileSize.SMALL) {
            TileCornerBadge(
                iconRes = FluentIcons.PinOffRegular,
                contentDescription = "Unpin ${tile.app.label}",
                onClick = onUnpin,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
            )
            TileCornerBadge(
                iconRes = FluentIcons.ResizeRegular,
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
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(26.dp)
            .clip(FluentShapes.Control)
            .background(palette.solidCardSurface)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = palette.accent
            )
            .fluentStylusHover(FluentShapes.Control)
            .clickable(onClick = onClick)
    ) {
        FluentIcon(
            iconRes = iconRes,
            contentDescription = contentDescription,
            tint = palette.textPrimary,
            size = 14.dp
        )
    }
}

@Composable
fun TileEditContextBar(
    tile: PinnedTile,
    onResize: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUnpin: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 24.dp,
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
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Size: ${tile.size.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent
                )
            }

            EditBarIconButton(
                iconRes = FluentIcons.ResizeRegular,
                contentDescription = "Cycle tile size",
                onClick = onResize
            )
            EditBarIconButton(
                iconRes = FluentIcons.ArrowUpRegular,
                contentDescription = "Move tile earlier",
                onClick = onMoveUp
            )
            EditBarIconButton(
                iconRes = FluentIcons.ArrowDownRegular,
                contentDescription = "Move tile later",
                onClick = onMoveDown
            )
            EditBarIconButton(
                iconRes = FluentIcons.PinOffRegular,
                contentDescription = "Unpin tile",
                onClick = onUnpin
            )
            EditBarIconButton(
                iconRes = FluentIcons.CheckmarkRegular,
                contentDescription = "Done editing",
                tintAccent = true,
                onClick = onDone
            )
        }
    }
}

@Composable
private fun EditBarIconButton(
    iconRes: Int,
    contentDescription: String,
    tintAccent: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(34.dp)
            .clip(FluentShapes.Control)
            .background(if (tintAccent) palette.accentSubtle else palette.inactiveTileFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (tintAccent) palette.accent else null
            )
            .fluentStylusHover(shape = FluentShapes.Control)
            .clickable(onClick = onClick)
    ) {
        FluentIcon(
            iconRes = iconRes,
            contentDescription = contentDescription,
            tint = if (tintAccent) palette.accent else palette.textPrimary,
            size = 17.dp
        )
    }
}
