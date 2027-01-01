package com.winui3ify.launcher.ui.allapps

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winui3ify.launcher.data.AppInfo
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

private val JUMP_ALPHABET: List<String> = listOf("#") + ('A'..'Z').map { it.toString() }

private sealed interface AllAppsListEntry {
    val key: String

    data class LetterHeader(val letter: String) : AllAppsListEntry {
        override val key: String = "letter_$letter"
    }

    data class AppRow(val app: AppInfo) : AllAppsListEntry {
        override val key: String = "app_${app.componentKey}"
    }
}

@Composable
fun AllAppsPage(
    allApps: List<AppInfo>,
    pinnedKeys: Set<String>,
    searchQuery: String,
    isLoadingApps: Boolean,
    focusSearchNonce: Int,
    jumpToLetterEvent: Pair<String, Int>?,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onTogglePin: (AppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onOpenJumpList: () -> Unit,
    onBackToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val settings = LocalFluentSettings.current
    val haptics = rememberFluentHaptics()
    val listState = rememberLazyListState()
    val searchFocusRequester = remember { FocusRequester() }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(focusSearchNonce) {
        if (focusSearchNonce > 0) {
            runCatching { searchFocusRequester.requestFocus() }
        }
    }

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

    val entries = remember(filteredApps) {
        buildList {
            filteredApps.groupBy { it.sectionHeader }.forEach { (letter, apps) ->
                add(AllAppsListEntry.LetterHeader(letter))
                apps.forEach { add(AllAppsListEntry.AppRow(it)) }
            }
        }
    }

    val letterIndexMap = remember(entries) {
        buildMap {
            entries.forEachIndexed { index, entry ->
                if (entry is AllAppsListEntry.LetterHeader) {
                    put(entry.letter, index)
                }
            }
        }
    }

    LaunchedEffect(jumpToLetterEvent) {
        val letter = jumpToLetterEvent?.first ?: return@LaunchedEffect
        letterIndexMap[letter]?.let { targetIndex ->
            listState.animateScrollToItem(targetIndex)
        }
    }

    // Soft full-height frosted cool-slate Mica/Acrylic scrim so labels stay effortlessly
    // readable over any high-contrast wallpaper (solid fallback when Transparency is off)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (settings.transparencyEnabled) palette.allAppsScrim else palette.solidSurface
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // WP 8.1 / Fluent display title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp)
        ) {
            Text(
                text = "all apps",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Light
                ),
                color = palette.textPrimary
            )
            Text(
                text = "${allApps.size} installed",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }

        // Top control row with Windows 11 6dp TextBox search bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            MicaSurface(
                shape = FluentShapes.SearchBox,
                tintColor = palette.cardFill,
                modifier = Modifier
                    .size(40.dp)
                    .fluentStylusHover(FluentShapes.SearchBox)
                    .clickable {
                        haptics.tick()
                        onBackToStart()
                    }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    FluentIcon(
                        iconRes = FluentIcons.ArrowLeftRegular,
                        contentDescription = "Back to Start Screen",
                        tint = palette.textPrimary,
                        size = 18.dp
                    )
                }
            }

            Windows11SearchTextBox(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                focusRequester = searchFocusRequester,
                modifier = Modifier.weight(1f)
            )

            MicaSurface(
                shape = FluentShapes.SearchBox,
                tintColor = palette.cardFill,
                modifier = Modifier
                    .size(40.dp)
                    .fluentStylusHover(FluentShapes.SearchBox)
                    .clickable {
                        haptics.tick()
                        onRefreshApps()
                    }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    FluentIcon(
                        iconRes = FluentIcons.RefreshRegular,
                        contentDescription = "Refresh installed apps",
                        tint = palette.textSecondary,
                        size = 18.dp
                    )
                }
            }
        }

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
        } else if (entries.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Text(
                    text = "No apps match \"$trimmedQuery\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = navBarBottom + 78.dp
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(
                    items = entries,
                    key = { it.key }
                ) { entry ->
                    when (entry) {
                        is AllAppsListEntry.LetterHeader -> {
                            WP81LetterSectionTile(
                                letter = entry.letter,
                                onClick = {
                                    haptics.tick()
                                    onOpenJumpList()
                                }
                            )
                        }

                        is AllAppsListEntry.AppRow -> {
                            FramelessFluentAppRow(
                                app = entry.app,
                                isPinned = entry.app.componentKey in pinnedKeys,
                                onClick = { onAppClick(entry.app) },
                                onTogglePin = {
                                    haptics.contextClick()
                                    onTogglePin(entry.app)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Windows 11 TextBox search input: 6dp rounded corners, cool elevated slate fill,
 * crisp 1dp subtle translucent bottom highlight at rest, and 2dp luminous Fluent cyan
 * underline along the bottom edge when focused.
 */
@Composable
private fun Windows11SearchTextBox(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    var isFocused by remember { mutableStateOf(false) }

    val underlineColor by animateColorAsState(
        targetValue = if (isFocused) palette.accent else palette.searchRestUnderline,
        animationSpec = tween(
            durationMillis = FluentMotion.STANDARD_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "win11SearchUnderline"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(FluentShapes.SearchBox)
            .background(palette.searchFill)
            .fluentElevationBorder(FluentShapes.SearchBox, palette.isDark)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
        ) {
            FluentStatefulIcon(
                regularRes = FluentIcons.SearchRegular,
                filledRes = FluentIcons.SearchFilled,
                isActive = isFocused || query.isNotEmpty(),
                contentDescription = "Search apps",
                tint = if (isFocused) palette.accent else palette.textSecondary,
                size = 17.dp
            )
            Spacer(modifier = Modifier.width(9.dp))
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier.weight(1f)
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps…",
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
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(FluentShapes.Control)
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable { onQueryChange("") }
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.DismissRegular,
                        contentDescription = "Clear search",
                        tint = palette.textSecondary,
                        size = 14.dp
                    )
                }
            }
        }

        // Signature Windows 11 TextBox bottom focus accent underline (2dp focused / 1dp rest)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(if (isFocused) 2.dp else 1.dp)
                .background(underlineColor)
        )
    }
}

@Composable
private fun WP81LetterSectionTile(
    letter: String,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp)
    ) {
        MicaSurface(
            shape = FluentShapes.SearchBox,
            tintColor = palette.micaTileAccentTint,
            accentBorder = palette.accent,
            modifier = Modifier
                .size(38.dp)
                .fluentStylusHover(FluentShapes.SearchBox)
                .clickable(onClick = onClick)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = palette.accent
                )
            }
        }
    }
}

/**
 * Frameless Windows 11 Start / All Apps list row: app icons render cleanly directly on the
 * frosted backdrop without dark translucent boxes behind them.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FramelessFluentAppRow(
    app: AppInfo,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val palette = LocalFluentPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(FluentShapes.Control)
            .fluentStylusHover(FluentShapes.Control)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onTogglePin
            )
            .padding(vertical = 7.dp, horizontal = 6.dp)
    ) {
        AppIconImage(
            app = app,
            size = 34.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(FluentShapes.Control)
                .fluentStylusHover(FluentShapes.Control)
                .clickable(onClick = onTogglePin)
        ) {
            FluentStatefulIcon(
                regularRes = FluentIcons.PinRegular,
                filledRes = FluentIcons.PinFilled,
                isActive = isPinned,
                contentDescription = if (isPinned) "Unpin ${app.label}" else "Pin ${app.label} to Start",
                tint = if (isPinned) palette.accent else palette.textTertiary,
                size = 16.dp
            )
        }
    }
}

@Composable
fun AlphabetJumpGridOverlay(
    availableLetters: Set<String>,
    onSelectLetter: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 28.dp,
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Text(
                    text = "Jump to letter",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(FluentShapes.Control)
                        .background(palette.inactiveTileFill)
                        .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable(onClick = onDismiss)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.DismissRegular,
                        contentDescription = "Close jump list",
                        tint = palette.textPrimary,
                        size = 16.dp
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(
                    items = JUMP_ALPHABET,
                    key = { "jump_$it" }
                ) { letter ->
                    val isAvailable = letter in availableLetters

                    Box(
                        contentAlignment = Alignment.BottomStart,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .alpha(if (isAvailable) 1f else 0.26f)
                            .clip(FluentShapes.Control)
                            .background(
                                if (isAvailable) palette.micaTileAccentTint else palette.inactiveTileFill
                            )
                            .fluentElevationBorder(
                                shape = FluentShapes.Control,
                                isDarkTheme = palette.isDark,
                                accentHighlight = if (isAvailable) palette.accent else null
                            )
                            .fluentStylusHover(shape = FluentShapes.Control, enabled = isAvailable)
                            .then(
                                if (isAvailable) {
                                    Modifier.clickable { onSelectLetter(letter) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(10.dp)
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Light
                            ),
                            color = if (isAvailable) palette.accent else palette.textTertiary
                        )
                    }
                }
            }
        }
    }
}
