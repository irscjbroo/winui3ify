package com.winui3ify.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.winui3ify.launcher.ui.allapps.AllAppsPage
import com.winui3ify.launcher.ui.components.WinUI3CommandBar
import com.winui3ify.launcher.ui.quicksettings.QuickSettingsFlyout
import com.winui3ify.launcher.ui.startscreen.StartScreenPage
import com.winui3ify.launcher.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    homeReturnNonce: Int,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    var focusSearchNonce by remember { mutableIntStateOf(0) }

    // Pressing Home returns cleanly to the WP 8.1 Start Screen and closes overlays
    LaunchedEffect(homeReturnNonce) {
        if (homeReturnNonce > 0) {
            viewModel.closeAllOverlays()
            viewModel.updateSearchQuery("")
            if (pagerState.currentPage != 0) {
                pagerState.animateScrollToPage(0)
            }
        }
    }

    // Clear tile edit mode when swiping over to All Apps
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != 0) {
            viewModel.clearEditTile()
        } else {
            viewModel.setJumpListOpen(false)
        }
    }

    val hasActiveOverlay = uiState.isQuickSettingsOpen ||
        uiState.isJumpListOpen ||
        uiState.selectedEditTileKey != null

    BackHandler(enabled = hasActiveOverlay || pagerState.currentPage != 0) {
        when {
            uiState.isQuickSettingsOpen -> viewModel.closeAllOverlays()
            uiState.isJumpListOpen -> viewModel.setJumpListOpen(false)
            uiState.selectedEditTileKey != null -> viewModel.clearEditTile()
            pagerState.currentPage != 0 -> {
                viewModel.updateSearchQuery("")
                coroutineScope.launch { pagerState.animateScrollToPage(0) }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Two-page Windows Phone 8.1 horizontal panorama:
        // Page 0: 6-column WinUI 3 Frosted Glass Live Tile Start Screen
        // Page 1: Alphabetical All Apps list with A-Z Jump Grid & WinUI 3 Search
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !uiState.isJumpListOpen && !uiState.isQuickSettingsOpen,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) { page ->
            when (page) {
                0 -> StartScreenPage(
                    pinnedTiles = uiState.pinnedTiles,
                    selectedEditTileKey = uiState.selectedEditTileKey,
                    quickSettings = uiState.quickSettings,
                    systemMetrics = uiState.systemMetrics,
                    onAppClick = viewModel::launchApp,
                    onSelectEditTile = viewModel::selectEditTile,
                    onCycleTileSize = viewModel::cycleTileSize,
                    onMoveTile = viewModel::moveTile,
                    onUnpinApp = viewModel::togglePin,
                    onOpenQuickSettings = viewModel::openQuickSettings,
                    onOpenAllApps = {
                        viewModel.clearEditTile()
                        coroutineScope.launch { pagerState.animateScrollToPage(1) }
                    }
                )

                else -> AllAppsPage(
                    allApps = uiState.allApps,
                    pinnedKeys = uiState.pinnedKeys,
                    searchQuery = uiState.searchQuery,
                    isLoadingApps = uiState.isLoadingApps,
                    isJumpListOpen = uiState.isJumpListOpen,
                    focusSearchNonce = focusSearchNonce,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onAppClick = viewModel::launchApp,
                    onTogglePin = viewModel::togglePin,
                    onRefreshApps = viewModel::refreshInstalledApps,
                    onSetJumpListOpen = viewModel::setJumpListOpen,
                    onBackToStart = {
                        viewModel.updateSearchQuery("")
                        coroutineScope.launch { pagerState.animateScrollToPage(0) }
                    }
                )
            }
        }

        // Scrim behind Quick Settings flyout so tapping outside dismisses it cleanly
        if (uiState.isQuickSettingsOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closeAllOverlays() }
                    )
            )
        }

        // Root Quick Settings flyout anchored above the WinUI 3 floating command bar
        QuickSettingsFlyout(
            visible = uiState.isQuickSettingsOpen,
            state = uiState.quickSettings,
            metrics = uiState.systemMetrics,
            onToggleWifi = viewModel::toggleWifi,
            onToggleBluetooth = viewModel::toggleBluetooth,
            onToggleDarkMode = viewModel::toggleDarkMode,
            onRetryRoot = viewModel::retryRootRequest,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 78.dp, start = 14.dp, end = 14.dp, top = 12.dp)
        )

        // Bottom WinUI 3 Frosted Acrylic Floating Command Bar
        WinUI3CommandBar(
            currentPage = pagerState.currentPage,
            isQuickSettingsOpen = uiState.isQuickSettingsOpen,
            quickSettings = uiState.quickSettings,
            systemMetrics = uiState.systemMetrics,
            onStartClick = {
                viewModel.closeAllOverlays()
                viewModel.updateSearchQuery("")
                coroutineScope.launch { pagerState.animateScrollToPage(0) }
            },
            onAllAppsClick = {
                viewModel.closeAllOverlays()
                coroutineScope.launch { pagerState.animateScrollToPage(1) }
            },
            onSearchClick = {
                viewModel.closeAllOverlays()
                coroutineScope.launch {
                    pagerState.animateScrollToPage(1)
                    focusSearchNonce++
                }
            },
            onQuickSettingsClick = viewModel::toggleQuickSettings,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
