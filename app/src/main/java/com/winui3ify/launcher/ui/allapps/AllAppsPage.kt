package com.winui3ify.launcher.ui.allapps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.AppIconImage
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import kotlinx.coroutines.launch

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
    isJumpListOpen: Boolean,
    focusSearchNonce: Int,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onTogglePin: (AppInfo) -> Unit,
    onRefreshApps: () -> Unit,
    onSetJumpListOpen: (Boolean) -> Unit,
    onBackToStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val searchFocusRequester = remember { FocusRequester() }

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

    Box(modifier = modifier.fillMaxSize()) {
        // Frosted WinUI 3 subtle backdrop panel keeping wallpaper visible underneath
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Top WP 8.1 / WinUI 3 All Apps Header + Search Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp)
            ) {
                val buttonShape = RoundedCornerShape(10.dp)
                AcrylicSurface(
                    shape = buttonShape,
                    tintColor = palette.tileTint,
                    blurRadius = 22.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .fluentStylusHover(buttonShape)
                        .clickable(onClick = onBackToStart)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Start Screen",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                WinUI3SearchField(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange,
                    focusRequester = searchFocusRequester,
                    modifier = Modifier.weight(1f)
                )

                AcrylicSurface(
                    shape = buttonShape,
                    tintColor = palette.tileTint,
                    blurRadius = 22.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .fluentStylusHover(buttonShape)
                        .clickable(onClick = onRefreshApps)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh apps",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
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
                        modifier = Modifier.size(30.dp)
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
                    contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                    onClick = { onSetJumpListOpen(true) }
                                )
                            }

                            is AllAppsListEntry.AppRow -> {
                                WP81FluentAppRow(
                                    app = entry.app,
                                    isPinned = entry.app.componentKey in pinnedKeys,
                                    onClick = { onAppClick(entry.app) },
                                    onTogglePin = { onTogglePin(entry.app) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Signature Windows Phone 8.1 A–Z Jump List Overlay styled in WinUI 3 Frosted Glass
        AnimatedVisibility(
            visible = isJumpListOpen,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.94f, animationSpec = tween(160)),
            exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.96f, animationSpec = tween(120)),
            modifier = Modifier.fillMaxSize()
        ) {
            AlphabetJumpGridOverlay(
                availableLetters = letterIndexMap.keys,
                onSelectLetter = { letter ->
                    onSetJumpListOpen(false)
                    letterIndexMap[letter]?.let { targetIndex ->
                        coroutineScope.launch {
                            listState.animateScrollToItem(targetIndex)
                        }
                    }
                },
                onDismiss = { onSetJumpListOpen(false) }
            )
        }
    }
}

@Composable
private fun WinUI3SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(10.dp)
    var isFocused by remember { mutableStateOf(false) }

    AcrylicSurface(
        shape = shape,
        tintColor = palette.searchFill,
        blurRadius = 22.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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
                    val clearShape = RoundedCornerShape(6.dp)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(clearShape)
                            .fluentStylusHover(clearShape)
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

            // Signature WinUI 3 bottom accent focus strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isFocused) 2.dp else 1.dp)
                    .background(if (isFocused) palette.accent else palette.hairlineStroke)
            )
        }
    }
}

@Composable
private fun WP81LetterSectionTile(
    letter: String,
    onClick: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(9.dp)
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp)
    ) {
        AcrylicSurface(
            shape = shape,
            tintColor = palette.tileTintAccent,
            blurRadius = 22.dp,
            modifier = Modifier
                .size(40.dp)
                .border(hairlineDp, palette.accent.copy(alpha = 0.65f), shape)
                .fluentStylusHover(shape)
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WP81FluentAppRow(
    app: AppInfo,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val rowShape = RoundedCornerShape(10.dp)
    val iconTileShape = RoundedCornerShape(9.dp)
    val pinShape = RoundedCornerShape(8.dp)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .fluentStylusHover(rowShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onTogglePin
            )
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        // WP 8.1 square app icon block reimagined in WinUI 3 Acrylic glass
        AcrylicSurface(
            shape = iconTileShape,
            tintColor = palette.tileTint,
            blurRadius = 20.dp,
            modifier = Modifier.size(42.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                AppIconImage(
                    app = app,
                    size = 28.dp
                )
            }
        }

        Spacer(modifier = Modifier.width(13.dp))

        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(pinShape)
                .fluentStylusHover(pinShape)
                .clickable(onClick = onTogglePin)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = if (isPinned) "Unpin ${app.label}" else "Pin ${app.label} to Start",
                tint = if (isPinned) palette.accent else palette.textTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun AlphabetJumpGridOverlay(
    availableLetters: Set<String>,
    onSelectLetter: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    AcrylicSurface(
        shape = RoundedCornerShape(0.dp),
        tintColor = palette.flyoutTint,
        blurRadius = 32.dp,
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 104.dp)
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
                val closeShape = RoundedCornerShape(8.dp)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(closeShape)
                        .background(palette.cardFill)
                        .fluentStylusHover(closeShape)
                        .clickable(onClick = onDismiss)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close jump list",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(
                    items = JUMP_ALPHABET,
                    key = { "jump_$it" }
                ) { letter ->
                    val isAvailable = letter in availableLetters
                    val tileShape = RoundedCornerShape(10.dp)

                    Box(
                        contentAlignment = Alignment.BottomStart,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .alpha(if (isAvailable) 1f else 0.28f)
                            .clip(tileShape)
                            .background(
                                if (isAvailable) palette.tileTintAccent else palette.cardFill
                            )
                            .border(
                                width = hairlineDp,
                                color = if (isAvailable) {
                                    palette.accent.copy(alpha = 0.6f)
                                } else {
                                    palette.hairlineStroke
                                },
                                shape = tileShape
                            )
                            .fluentStylusHover(shape = tileShape, enabled = isAvailable)
                            .then(
                                if (isAvailable) {
                                    Modifier.clickable { onSelectLetter(letter) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(12.dp)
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
