package com.winui3ify.launcher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.data.AppRepository
import com.winui3ify.launcher.data.PinnedAppsStore
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootShellManager
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.data.SystemMetricsProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LauncherUiState(
    val allApps: List<AppInfo> = emptyList(),
    val pinnedApps: List<AppInfo> = emptyList(),
    val pinnedKeys: Set<String> = emptySet(),
    val searchQuery: String = "",
    val isLoadingApps: Boolean = true,
    val isStartMenuOpen: Boolean = false,
    val isQuickSettingsOpen: Boolean = false,
    val quickSettings: QuickSettingsState = QuickSettingsState(),
    val systemMetrics: SystemMetrics = SystemMetrics()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val pinnedAppsStore = PinnedAppsStore(application)
    private val rootShellManager = RootShellManager(application)
    private val systemMetricsProvider = SystemMetricsProvider(application, rootShellManager)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var metricsPollingJob: Job? = null

    init {
        refreshInstalledApps()
        initializeRootAndStates(forceRetry = false)
        startMetricsPolling()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appRepository.loadLaunchableApps()
            val pinnedKeys = pinnedAppsStore.resolvePinnedKeys(apps)
            val appByKey = apps.associateBy { it.componentKey }
            val pinnedApps = pinnedKeys.mapNotNull { appByKey[it] }

            _uiState.update {
                it.copy(
                    allApps = apps,
                    pinnedApps = pinnedApps,
                    pinnedKeys = pinnedKeys.toSet(),
                    isLoadingApps = false
                )
            }
        }
    }

    fun launchApp(app: AppInfo) {
        closeAllFlyouts()
        appRepository.launchApp(app)
    }

    fun togglePin(app: AppInfo) {
        val currentState = _uiState.value
        val currentOrdered = currentState.pinnedApps.map { it.componentKey }
        val updatedKeys = pinnedAppsStore.togglePin(app.componentKey, currentOrdered)
        val appByKey = currentState.allApps.associateBy { it.componentKey }
        val updatedPinned = updatedKeys.mapNotNull { appByKey[it] }

        _uiState.update {
            it.copy(
                pinnedApps = updatedPinned,
                pinnedKeys = updatedKeys.toSet()
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleStartMenu() {
        _uiState.update { state ->
            val nextOpen = !state.isStartMenuOpen
            state.copy(
                isStartMenuOpen = nextOpen,
                isQuickSettingsOpen = false,
                searchQuery = if (nextOpen) state.searchQuery else ""
            )
        }
    }

    fun toggleQuickSettings() {
        val willOpen = !_uiState.value.isQuickSettingsOpen
        _uiState.update {
            it.copy(
                isQuickSettingsOpen = willOpen,
                isStartMenuOpen = false,
                searchQuery = ""
            )
        }
        if (willOpen) {
            refreshQuickSettingsStates()
            sampleMetricsOnce()
        }
    }

    fun closeAllFlyouts() {
        _uiState.update {
            it.copy(
                isStartMenuOpen = false,
                isQuickSettingsOpen = false,
                searchQuery = ""
            )
        }
    }

    fun retryRootRequest() {
        initializeRootAndStates(forceRetry = true)
    }

    fun toggleWifi() {
        val current = _uiState.value.quickSettings
        val target = !(current.wifiEnabled ?: false)
        executeToggle(
            key = TOGGLE_WIFI,
            optimisticUpdate = { it.copy(wifiEnabled = target) },
            action = { rootShellManager.setWifiEnabled(target) }
        )
    }

    fun toggleBluetooth() {
        val current = _uiState.value.quickSettings
        val target = !(current.bluetoothEnabled ?: false)
        executeToggle(
            key = TOGGLE_BLUETOOTH,
            optimisticUpdate = { it.copy(bluetoothEnabled = target) },
            action = { rootShellManager.setBluetoothEnabled(target) }
        )
    }

    fun toggleDarkMode() {
        val current = _uiState.value.quickSettings
        val target = !(current.darkModeEnabled ?: false)
        executeToggle(
            key = TOGGLE_DARK_MODE,
            optimisticUpdate = { it.copy(darkModeEnabled = target) },
            action = { rootShellManager.setDarkModeEnabled(target) }
        )
    }

    private fun initializeRootAndStates(forceRetry: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        rootStatus = RootStatus.CHECKING,
                        rootDetail = "Requesting root shell…",
                        lastError = null
                    )
                )
            }

            val (status, detail) = rootShellManager.ensureRootShell(forceRetry = forceRetry)
            val isGranted = status == RootStatus.GRANTED
            val (wifi, bluetooth, darkMode) = rootShellManager.readToggleStates(isGranted)

            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        rootStatus = status,
                        rootDetail = detail,
                        wifiEnabled = wifi,
                        bluetoothEnabled = bluetooth,
                        darkModeEnabled = darkMode,
                        lastError = null
                    )
                )
            }
            sampleMetricsOnce()
        }
    }

    private fun refreshQuickSettingsStates() {
        viewModelScope.launch {
            val isGranted = _uiState.value.quickSettings.rootStatus == RootStatus.GRANTED
            val (wifi, bluetooth, darkMode) = rootShellManager.readToggleStates(isGranted)
            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        wifiEnabled = wifi,
                        bluetoothEnabled = bluetooth,
                        darkModeEnabled = darkMode
                    )
                )
            }
        }
    }

    private fun executeToggle(
        key: String,
        optimisticUpdate: (QuickSettingsState) -> QuickSettingsState,
        action: suspend () -> Result<Unit>
    ) {
        val qs = _uiState.value.quickSettings
        if (qs.busyToggle != null) return
        if (qs.rootStatus != RootStatus.GRANTED) {
            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        lastError = "Root access is required. Tap Retry to request superuser access."
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    quickSettings = optimisticUpdate(
                        it.quickSettings.copy(busyToggle = key, lastError = null)
                    )
                )
            }

            val result = action()
            delay(350L)

            val (wifi, bluetooth, darkMode) = rootShellManager.readToggleStates(true)
            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        wifiEnabled = wifi,
                        bluetoothEnabled = bluetooth,
                        darkModeEnabled = darkMode,
                        busyToggle = null,
                        lastError = result.exceptionOrNull()?.message
                    )
                )
            }
        }
    }

    private fun startMetricsPolling() {
        metricsPollingJob?.cancel()
        metricsPollingJob = viewModelScope.launch {
            while (isActive) {
                sampleMetricsOnce()
                val intervalMs = if (_uiState.value.isQuickSettingsOpen) 2_000L else 10_000L
                delay(intervalMs)
            }
        }
    }

    private fun sampleMetricsOnce() {
        viewModelScope.launch {
            val isGranted = _uiState.value.quickSettings.rootStatus == RootStatus.GRANTED
            val metrics = systemMetricsProvider.sample(isGranted)
            _uiState.update { it.copy(systemMetrics = metrics) }
        }
    }

    override fun onCleared() {
        metricsPollingJob?.cancel()
        super.onCleared()
    }

    companion object {
        const val TOGGLE_WIFI = "wifi"
        const val TOGGLE_BLUETOOTH = "bluetooth"
        const val TOGGLE_DARK_MODE = "dark_mode"
    }
}
