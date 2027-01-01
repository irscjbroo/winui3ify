package com.winui3ify.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.winui3ify.launcher.ui.allapps.AllAppsPage
import com.winui3ify.launcher.ui.allapps.AlphabetJumpGridOverlay
import com.winui3ify.launcher.ui.components.LocalHazeState
import com.winui3ify.launcher.ui.components.WinUI3CommandBar
import com.winui3ify.launcher.ui.components.rememberFluentHaptics
import com.winui3ify.launcher.ui.notifications.NotificationCenterFlyout
import com.winui3ify.launcher.ui.quicksettings.QuickSettingsFlyout
import com.winui3ify.launcher.ui.settings.FluentSettingsFlyout
import com.winui3ify.launcher.ui.startscreen.StartScreenPage
import com.winui3ify.launcher.ui.startscreen.TileEditContextBar
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.fluentFlyoutEnter
import com.winui3ify.launcher.ui.theme.fluentFlyoutExit
import com.winui3ify.launcher.viewmodel.ActiveFlyout
import com.winui3ify.launcher.viewmodel.LauncherViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    homeReturnNonce: Int,
    onWallpaperBlurChange: (Int) -> Unit,
    onPreviewWindowBrightness: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    var focusSearchNonce by remember { mutableIntStateOf(0) }
    var jumpToLetterEvent by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var jumpNonce by remember { mutableIntStateOf(0) }

    val hazeState = rememberHazeState(blurEnabled = uiState.fluentSettings.transparencyEnabled)

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomFont(uri)
        }
    }

    val selectedEditTile = remember(uiState.pinnedTiles, uiState.selectedEditTileKey) {
        uiState.pinnedTiles.firstOrNull { it.app.componentKey == uiState.selectedEditTileKey }
    }

    val liveSnippetsByPackage = remember(uiState.notifications) {
        uiState.notifications
            .filter { !it.packageName.isNullOrBlank() }
            .associate { it.packageName!! to it.title }
    }

    val availableJumpLetters = remember(uiState.allApps, uiState.searchQuery) {
        val trimmed = uiState.searchQuery.trim()
        val matching = if (trimmed.isEmpty()) {
            uiState.allApps
        } else {
            uiState.allApps.filter { app ->
                app.label.contains(trimmed, ignoreCase = true) ||
                    app.packageName.contains(trimmed, ignoreCase = true)
            }
        }
        matching.map { it.sectionHeader }.toSet()
    }

    val hasActiveFlyout = uiState.activeFlyout != ActiveFlyout.NONE
    val hasActiveOverlay = hasActiveFlyout ||
        uiState.isJumpListOpen ||
        uiState.selectedEditTileKey != null

    // Hardware SurfaceFlinger real-time wallpaper blur behind All Apps & active flyouts
    val targetWallpaperBlurPx = when {
        !uiState.fluentSettings.transparencyEnabled -> 0
        hasActiveFlyout || uiState.isJumpListOpen -> 44
        pagerState.currentPage == 1 -> 36
        else -> 0
    }
    LaunchedEffect(targetWallpaperBlurPx) {
        onWallpaperBlurChange(targetWallpaperBlurPx)
    }

    LaunchedEffect(homeReturnNonce) {
        if (homeReturnNonce > 0) {
            viewModel.closeAllOverlays()
            viewModel.updateSearchQuery("")
            if (pagerState.currentPage != 0) {
                pagerState.animateScrollToPage(0)
            }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != 0) {
            viewModel.clearEditTile()
        } else {
            viewModel.setJumpListOpen(false)
        }
    }

    BackHandler(enabled = hasActiveOverlay || pagerState.currentPage != 0) {
        when {
            hasActiveFlyout -> viewModel.closeAllOverlays()
            uiState.isJumpListOpen -> viewModel.setJumpListOpen(false)
            uiState.selectedEditTileKey != null -> viewModel.clearEditTile()
            pagerState.currentPage != 0 -> {
                viewModel.updateSearchQuery("")
                coroutineScope.launch { pagerState.animateScrollToPage(0) }
            }
        }
    }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(modifier = modifier.fillMaxSize()) {
            // Haze backdrop source: live scrolling 2-page WP 8.1 panorama over the wallpaper.
            // Every floating Acrylic overlay below blurs this layer in real time via Haze.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .background(
                        if (uiState.fluentSettings.transparencyEnabled) {
                            palette.micaBackdropTint
                        } else {
                            palette.solidSurface.copy(alpha = 0.90f)
                        }
                    )
            ) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = !uiState.isJumpListOpen && !hasActiveFlyout,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> StartScreenPage(
                            pinnedTiles = uiState.pinnedTiles,
                            selectedEditTileKey = uiState.selectedEditTileKey,
                            quickSettings = uiState.quickSettings,
                            systemMetrics = uiState.systemMetrics,
                            liveSnippetsByPackage = liveSnippetsByPackage,
                            onAppClick = viewModel::launchApp,
                            onSelectEditTile = viewModel::selectEditTile,
                            onCycleTileSize = viewModel::cycleTileSize,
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
                            focusSearchNonce = focusSearchNonce,
                            jumpToLetterEvent = jumpToLetterEvent,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onAppClick = viewModel::launchApp,
                            onTogglePin = viewModel::togglePin,
                            onRefreshApps = viewModel::refreshInstalledApps,
                            onOpenJumpList = { viewModel.setJumpListOpen(true) },
                            onBackToStart = {
                                viewModel.updateSearchQuery("")
                                coroutineScope.launch { pagerState.animateScrollToPage(0) }
                            }
                        )
                    }
                }
            }

            // Floating Acrylic Tile Edit Context Bar above Haze source
            AnimatedVisibility(
                visible = selectedEditTile != null && pagerState.currentPage == 0,
                enter = fluentFlyoutEnter((-10).dp),
                exit = fluentFlyoutExit((-8).dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (selectedEditTile != null) {
                    TileEditContextBar(
                        tile = selectedEditTile,
                        onResize = {
                            haptics.tick()
                            viewModel.cycleTileSize(selectedEditTile.app.componentKey)
                        },
                        onMoveUp = {
                            haptics.tick()
                            viewModel.moveTile(selectedEditTile.app.componentKey, -1)
                        },
                        onMoveDown = {
                            haptics.tick()
                            viewModel.moveTile(selectedEditTile.app.componentKey, 1)
                        },
                        onUnpin = {
                            haptics.contextClick()
                            viewModel.togglePin(selectedEditTile.app)
                        },
                        onDone = {
                            haptics.tick()
                            viewModel.clearEditTile()
                        }
                    )
                }
            }

            // Floating Acrylic A–Z Jump Grid Overlay above Haze source
            AnimatedVisibility(
                visible = uiState.isJumpListOpen,
                enter = fluentFlyoutEnter(14.dp),
                exit = fluentFlyoutExit(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 68.dp)
            ) {
                AlphabetJumpGridOverlay(
                    availableLetters = availableJumpLetters,
                    onSelectLetter = { letter ->
                        haptics.tick()
                        viewModel.setJumpListOpen(false)
                        jumpNonce++
                        jumpToLetterEvent = letter to jumpNonce
                    },
                    onDismiss = {
                        haptics.tick()
                        viewModel.setJumpListOpen(false)
                    }
                )
            }

            // Tap-outside dismiss scrim for floating flyouts
            if (hasActiveFlyout) {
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

            // 1. Surface Duo 12L × WinUI 3 Quick Settings Flyout
            QuickSettingsFlyout(
                visible = uiState.activeFlyout == ActiveFlyout.QUICK_SETTINGS,
                state = uiState.quickSettings,
                metrics = uiState.systemMetrics,
                mediaState = uiState.mediaState,
                onToggleWifi = viewModel::toggleWifi,
                onToggleBluetooth = viewModel::toggleBluetooth,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onRetryRoot = viewModel::retryRootRequest,
                onBrightnessChange = { fraction ->
                    onPreviewWindowBrightness(fraction)
                    viewModel.setBrightness(fraction)
                },
                onMediaKey = viewModel::sendMediaKey,
                onVolumeChange = viewModel::setMediaVolume,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = 66.dp, start = 12.dp, end = 12.dp, top = 12.dp)
            )

            // 2. Notification Center Flyout
            NotificationCenterFlyout(
                visible = uiState.activeFlyout == ActiveFlyout.NOTIFICATIONS,
                notifications = uiState.notifications,
                onDismissItem = viewModel::dismissNotification,
                onClearAll = viewModel::clearAllNotifications,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = 66.dp, start = 12.dp, end = 12.dp, top = 12.dp)
            )

            // 3. Fluent Settings + System Injection Control Center Flyout
            FluentSettingsFlyout(
                visible = uiState.activeFlyout == ActiveFlyout.SETTINGS,
                settings = uiState.fluentSettings,
                fontFeedbackMessage = uiState.fontFeedbackMessage,
                rootStatus = uiState.quickSettings.rootStatus,
                hasOverlayPermission = uiState.hasOverlayPermission,
                xposedStatus = uiState.xposedStatus,
                injectionSettings = uiState.injectionSettings,
                injectionFeedback = uiState.injectionFeedback,
                hookDiagnostics = uiState.hookDiagnostics,
                onThemeModeChange = viewModel::setThemeMode,
                onToggleTransparency = viewModel::setTransparencyEnabled,
                onTileRadiusChange = viewModel::setLiveTileRadiusDp,
                onPickCustomFont = {
                    fontPickerLauncher.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "application/x-font-ttf",
                            "application/octet-stream",
                            "*/*"
                        )
                    )
                },
                onResetCustomFont = viewModel::resetCustomFont,
                onGrantOverlayViaRoot = viewModel::grantOverlayPermissionViaRoot,
                onToggleMasterInjection = { enabled ->
                    viewModel.updateInjectionSettings { it.copy(masterEnabled = enabled) }
                },
                onToggleQsIntercept = { enabled ->
                    viewModel.updateInjectionSettings { it.copy(interceptQuickSettings = enabled) }
                },
                onToggleVolumeIntercept = { enabled ->
                    viewModel.updateInjectionSettings { it.copy(interceptVolumeFlyout = enabled) }
                },
                onToggleClockPolish = { enabled ->
                    viewModel.updateInjectionSettings { it.copy(polishStatusBarClock = enabled) }
                },
                onToggleCornerTrigger = viewModel::setCornerTriggerEnabled,
                onTestGlobalQs = viewModel::testGlobalQuickSettings,
                onTestGlobalVolume = viewModel::testGlobalVolumeFlyout,
                onSoftRestartSystemUi = viewModel::softRestartSystemUi,
                onRefreshDiagnostics = viewModel::refreshHookDiagnostics,
                onClose = viewModel::closeAllOverlays,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = 66.dp, start = 12.dp, end = 12.dp, top = 12.dp)
            )

            // Docked bottom WinUI 3 Acrylic Command Bar extending into gesture bar inset
            WinUI3CommandBar(
                currentPage = pagerState.currentPage,
                activeFlyout = uiState.activeFlyout,
                notificationCount = uiState.notifications.size,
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
                onNotificationsClick = { viewModel.toggleFlyout(ActiveFlyout.NOTIFICATIONS) },
                onSettingsClick = { viewModel.toggleFlyout(ActiveFlyout.SETTINGS) },
                onQuickSettingsClick = { viewModel.toggleFlyout(ActiveFlyout.QUICK_SETTINGS) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
