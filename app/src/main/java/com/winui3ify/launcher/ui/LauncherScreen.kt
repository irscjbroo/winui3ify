package com.winui3ify.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.winui3ify.launcher.ui.quicksettings.QuickSettingsFlyout
import com.winui3ify.launcher.ui.startmenu.StartMenuFlyout
import com.winui3ify.launcher.ui.taskbar.Win11Taskbar
import com.winui3ify.launcher.viewmodel.LauncherViewModel

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasOpenFlyout = uiState.isStartMenuOpen || uiState.isQuickSettingsOpen

    BackHandler(enabled = hasOpenFlyout) {
        viewModel.closeAllFlyouts()
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Transparent desktop scrim over live wallpaper; tapping dismisses open flyouts
        if (hasOpenFlyout) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { viewModel.closeAllFlyouts() }
                    )
            )
        }

        // Start Menu flyout anchored above the bottom taskbar
        StartMenuFlyout(
            visible = uiState.isStartMenuOpen,
            allApps = uiState.allApps,
            pinnedApps = uiState.pinnedApps,
            pinnedKeys = uiState.pinnedKeys,
            searchQuery = uiState.searchQuery,
            isLoadingApps = uiState.isLoadingApps,
            rootStatus = uiState.quickSettings.rootStatus,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onAppClick = viewModel::launchApp,
            onTogglePin = viewModel::togglePin,
            onRefreshApps = viewModel::refreshInstalledApps,
            onOpenQuickSettings = viewModel::toggleQuickSettings,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 66.dp, start = 8.dp, end = 8.dp, top = 12.dp)
        )

        // Root Quick Settings flyout anchored bottom-right above the taskbar tray
        QuickSettingsFlyout(
            visible = uiState.isQuickSettingsOpen,
            state = uiState.quickSettings,
            metrics = uiState.systemMetrics,
            onToggleWifi = viewModel::toggleWifi,
            onToggleBluetooth = viewModel::toggleBluetooth,
            onToggleDarkMode = viewModel::toggleDarkMode,
            onRetryRoot = viewModel::retryRootRequest,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 66.dp, end = 10.dp, start = 10.dp, top = 12.dp)
        )

        // Bottom frosted WinUI 3 Taskbar
        Win11Taskbar(
            pinnedApps = uiState.pinnedApps,
            isStartMenuOpen = uiState.isStartMenuOpen,
            isQuickSettingsOpen = uiState.isQuickSettingsOpen,
            quickSettingsState = uiState.quickSettings,
            systemMetrics = uiState.systemMetrics,
            onStartClick = viewModel::toggleStartMenu,
            onAppClick = viewModel::launchApp,
            onAppLongClick = viewModel::togglePin,
            onQuickSettingsClick = viewModel::toggleQuickSettings,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
