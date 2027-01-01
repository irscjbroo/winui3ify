package com.winui3ify.launcher.ui.startmenu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.AppIconImage
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

@Composable
fun StartMenuFlyout(
    visible: Boolean,
    allApps: List<AppInfo>,
    pinnedApps: List<AppInfo>,
    pinnedKeys: Set<String>,
    searchQuery: String,
    isLoadingApps: Boolean,
    rootStatus: RootStatus,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onTogglePin: (AppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            initialOffsetY = { it / 6 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(tween(150)) + scaleIn(
            initialScale = 0.96f,
            animationSpec = tween(160)
        ),
        exit = slideOutVertically(
            targetOffsetY = { it / 8 },
            animationSpec = tween(130)
        ) + fadeOut(tween(110)),
        modifier = modifier
    ) {
        StartMenuCard(
            allApps = allApps,
            pinnedApps = pinnedApps,
            pinnedKeys = pinnedKeys,
            searchQuery = searchQuery,
            isLoadingApps = isLoadingApps,
            rootStatus = rootStatus,
            onSearchQueryChange = onSearchQueryChange,
            onAppClick = onAppClick,
            onTogglePin = onTogglePin,
            onRefreshApps = onRefreshApps,
            onOpenQuickSettings = onOpenQuickSettings
        )
    }
}

@Composable
private fun StartMenuCard(
    allApps: List<AppInfo>,
    pinnedApps: List<AppInfo>,
    pinnedKeys: Set<String>,
    searchQuery: String,
    isLoadingApps: Boolean,
    rootStatus: RootStatus,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onTogglePin: (AppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenQuickSettings: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    var allAppsOnlyMode by remember { mutableStateOf(false) }

    val trimmedQuery = searchQuery.trim()
    val filteredApps = remember(allApps, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            allApps
        } else {
            allApps.filter { app ->
                app.label.contains(trimmedQuery, ignoreCase = true) ||
                    app.packageName.contains(trimmedQuery, ignoreCase = true)
            }
        }
    }

    val groupedAlphabetical = remember(filteredApps) {
        filteredApps.groupBy { it.sectionHeader }
    }

    AcrylicSurface(
        shape = RoundedCornerShape(14.dp),
        tintColor = palette.flyoutTint,
        blurRadius = 30.dp,
        modifier = Modifier
            .widthIn(min = 300.dp, max = 520.dp)
            .fillMaxWidth(0.94f)
            .heightIn(min = 360.dp, max = 590.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top Fluent search box
            FluentSearchBox(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 12.dp)
            )

            // Main scrollable body (Pinned tiles + Alphabetical All Apps)
            if (isLoadingApps && allApps.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    CircularProgressIndicator(
                        color = palette.accent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Pinned section when not actively searching and not in All-Apps-only focus mode
                    if (trimmedQuery.isEmpty() && !allAppsOnlyMode) {
                        item(key = "header_pinned") {
                            SectionHeaderRow(
                                title = "Pinned",
                                actionLabel = "All apps",
                                isBackAction = false,
                                onActionClick = { allAppsOnlyMode = true }
                            )
                        }

                        if (pinnedApps.isEmpty()) {
                            item(key = "empty_pinned") {
                                Text(
                                    text = "Pin any app below to show it in Start and on the Taskbar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                )
                            }
                        } else {
                            val pinnedRows = pinnedApps.chunked(4)
                            items(
                                items = pinnedRows,
                                key = { row -> "pinned_row_${row.joinToString("_") { it.componentKey }}" }
                            ) { rowApps ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                ) {
                                    for (app in rowApps) {
                                        StartPinnedTile(
                                            app = app,
                                            onClick = { onAppClick(app) },
                                            onLongClick = { onTogglePin(app) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        item(key = "divider_pinned_all") {
                            HorizontalDivider(
                                thickness = hairlineDp,
                                color = palette.divider,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }

                    // All Apps / Search Results section header
                    item(key = "header_all_apps") {
                        if (trimmedQuery.isNotEmpty()) {
                            Text(
                                text = "Search results (${filteredApps.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                            )
                        } else {
                            SectionHeaderRow(
                                title = "All apps",
                                actionLabel = if (allAppsOnlyMode) "Back" else null,
                                isBackAction = allAppsOnlyMode,
                                onActionClick = { allAppsOnlyMode = false }
                            )
                        }
                    }

                    if (filteredApps.isEmpty()) {
                        item(key = "no_matches") {
                            Text(
                                text = "No apps match \"$trimmedQuery\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(vertical = 20.dp, horizontal = 4.dp)
                            )
                        }
                    } else {
                        groupedAlphabetical.forEach { (letter, appsInSection) ->
                            item(key = "section_$letter") {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.accent,
                                    modifier = Modifier.padding(
                                        start = 8.dp,
                                        top = 8.dp,
                                        bottom = 2.dp
                                    )
                                )
                            }

                            items(
                                items = appsInSection,
                                key = { "all_${it.componentKey}" }
                            ) { app ->
                                AllAppsRowItem(
                                    app = app,
                                    isPinned = app.componentKey in pinnedKeys,
                                    onClick = { onAppClick(app) },
                                    onTogglePin = { onTogglePin(app) }
                                )
                            }
                        }
                    }
                }
            }

            // Start Menu footer bar
            HorizontalDivider(
                thickness = hairlineDp,
                color = palette.divider
            )

            StartMenuFooter(
                appCount = allApps.size,
                rootStatus = rootStatus,
                onRefreshApps = onRefreshApps,
                onOpenQuickSettings = onOpenQuickSettings
            )
        }
    }
}

@Composable
private fun FluentSearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(8.dp)
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }
    var isFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.searchFill)
            .border(
                width = hairlineDp,
                color = if (isFocused) palette.accent.copy(alpha = 0.65f) else palette.hairlineStroke,
                shape = shape
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search apps",
                tint = if (isFocused) palette.accent else palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.weight(1f)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search for apps…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textTertiary
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = palette.textPrimary
                    ),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .fluentStylusHover(RoundedCornerShape(4.dp))
                        .clickable { onQueryChange("") }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Signature Windows 11 bottom accent line on focused input
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFocused) 2.dp else 1.dp)
                .background(
                    if (isFocused) palette.accent else palette.hairlineStroke
                )
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String?,
    isBackAction: Boolean,
    onActionClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val pillShape = RoundedCornerShape(6.dp)
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary
        )

        if (actionLabel != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(pillShape)
                    .background(palette.cardFill)
                    .border(hairlineDp, palette.hairlineStroke, pillShape)
                    .fluentStylusHover(pillShape)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                if (isBackAction) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )
                if (!isBackAction) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StartPinnedTile(
    app: AppInfo,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(8.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(shape)
            .fluentStylusHover(shape = shape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 6.dp, vertical = 10.dp)
    ) {
        AppIconImage(
            app = app,
            size = 34.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AllAppsRowItem(
    app: AppInfo,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val rowShape = RoundedCornerShape(6.dp)
    val pinShape = RoundedCornerShape(6.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .fluentStylusHover(shape = rowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp)
    ) {
        AppIconImage(
            app = app,
            size = 26.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(pinShape)
                .fluentStylusHover(shape = pinShape)
                .clickable(onClick = onTogglePin)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = if (isPinned) "Unpin ${app.label}" else "Pin ${app.label}",
                tint = if (isPinned) palette.accent else palette.textTertiary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun StartMenuFooter(
    appCount: Int,
    rootStatus: RootStatus,
    onRefreshApps: () -> Unit,
    onOpenQuickSettings: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val chipShape = RoundedCornerShape(6.dp)

    val (rootLabel, rootTint) = when (rootStatus) {
        RootStatus.GRANTED -> "Root active" to palette.statusSuccess
        RootStatus.CHECKING -> "Checking root…" to palette.statusWarning
        RootStatus.DENIED -> "No root" to palette.statusDanger
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardFill.copy(alpha = palette.cardFill.alpha * 0.5f))
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(chipShape)
                .fluentStylusHover(chipShape)
                .clickable(onClick = onOpenQuickSettings)
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = rootLabel,
                tint = rootTint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "WinUI3ify • $rootLabel",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$appCount apps",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textTertiary
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(chipShape)
                    .fluentStylusHover(chipShape)
                    .clickable(onClick = onRefreshApps)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh installed apps",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
