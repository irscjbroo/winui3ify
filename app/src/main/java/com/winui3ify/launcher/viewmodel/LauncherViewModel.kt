package com.winui3ify.launcher.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.data.AppRepository
import com.winui3ify.launcher.data.AppThemeMode
import com.winui3ify.launcher.data.FluentPreferencesStore
import com.winui3ify.launcher.data.FluentSettingsState
import com.winui3ify.launcher.data.PinnedAppsStore
import com.winui3ify.launcher.data.PinnedTile
import com.winui3ify.launcher.data.PinnedTileConfig
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootShellManager
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.data.SystemMetricsProvider
import com.winui3ify.launcher.overlay.WinUiOverlayService
import com.winui3ify.launcher.xposed.SystemInjectionPrefsStore
import com.winui3ify.launcher.xposed.SystemInjectionSettings
import com.winui3ify.launcher.xposed.XposedBridgeState
import com.winui3ify.launcher.xposed.XposedFrameworkStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ActiveFlyout {
    NONE,
    QUICK_SETTINGS,
    NOTIFICATIONS,
    SETTINGS
}

data class LauncherNotification(
    val id: String,
    val appTitle: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val packageName: String? = null,
    val isAccent: Boolean = false
)

data class MediaControlState(
    val isPlaying: Boolean = false,
    val volumeFraction: Float = 0.5f,
    val statusLabel: String = "System Media"
)

data class LauncherUiState(
    val allApps: List<AppInfo> = emptyList(),
    val pinnedTiles: List<PinnedTile> = emptyList(),
    val pinnedKeys: Set<String> = emptySet(),
    val selectedEditTileKey: String? = null,
    val searchQuery: String = "",
    val isLoadingApps: Boolean = true,
    val activeFlyout: ActiveFlyout = ActiveFlyout.NONE,
    val isJumpListOpen: Boolean = false,
    val quickSettings: QuickSettingsState = QuickSettingsState(),
    val systemMetrics: SystemMetrics = SystemMetrics(),
    val fluentSettings: FluentSettingsState = FluentSettingsState(),
    val fontFeedbackMessage: String? = null,
    val mediaState: MediaControlState = MediaControlState(),
    val notifications: List<LauncherNotification> = emptyList(),
    val injectionSettings: SystemInjectionSettings = SystemInjectionSettings(),
    val xposedStatus: XposedFrameworkStatus = XposedFrameworkStatus(),
    val hasOverlayPermission: Boolean = false,
    val injectionFeedback: String? = null,
    val hookDiagnostics: List<String> = emptyList()
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val appRepository = AppRepository(application)
    private val pinnedAppsStore = PinnedAppsStore(application)
    private val fluentPreferencesStore = FluentPreferencesStore(application)
    private val injectionPrefsStore = SystemInjectionPrefsStore(application)
    private val rootShellManager = RootShellManager(application)
    private val systemMetricsProvider = SystemMetricsProvider(application, rootShellManager)
    private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            fluentSettings = fluentPreferencesStore.load(),
            mediaState = readMediaState(),
            injectionSettings = injectionPrefsStore.load(),
            xposedStatus = XposedBridgeState.frameworkStatus.value,
            hasOverlayPermission = Settings.canDrawOverlays(application),
            hookDiagnostics = XposedBridgeState.diagnostics.value
        )
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var metricsPollingJob: Job? = null
    private var brightnessCommitJob: Job? = null

    init {
        refreshInstalledApps()
        initializeRootAndStates(forceRetry = false)
        startMetricsPolling()
        observeXposedBridge()
    }

    private fun observeXposedBridge() {
        viewModelScope.launch {
            XposedBridgeState.frameworkStatus.collect { status ->
                _uiState.update { it.copy(xposedStatus = status) }
            }
        }
        viewModelScope.launch {
            XposedBridgeState.diagnostics.collect { lines ->
                if (lines.isNotEmpty()) {
                    _uiState.update { it.copy(hookDiagnostics = lines) }
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appRepository.loadLaunchableApps()
            val configs = pinnedAppsStore.resolvePinnedTiles(apps)
            applyConfigs(apps, configs)
        }
    }

    fun launchApp(app: AppInfo) {
        closeAllOverlays()
        appRepository.launchApp(app)
    }

    fun togglePin(app: AppInfo) {
        val currentState = _uiState.value
        val currentConfigs = currentState.pinnedTiles.map {
            PinnedTileConfig(it.app.componentKey, it.size)
        }
        val updatedConfigs = pinnedAppsStore.togglePin(app.componentKey, currentConfigs)
        applyConfigs(currentState.allApps, updatedConfigs)
        if (_uiState.value.selectedEditTileKey == app.componentKey) {
            _uiState.update { it.copy(selectedEditTileKey = null) }
        }
    }

    fun cycleTileSize(componentKey: String) {
        val currentState = _uiState.value
        val currentConfigs = currentState.pinnedTiles.map {
            PinnedTileConfig(it.app.componentKey, it.size)
        }
        val updatedConfigs = pinnedAppsStore.cycleTileSize(componentKey, currentConfigs)
        applyConfigs(currentState.allApps, updatedConfigs)
    }

    fun moveTile(componentKey: String, delta: Int) {
        val currentState = _uiState.value
        val currentConfigs = currentState.pinnedTiles.map {
            PinnedTileConfig(it.app.componentKey, it.size)
        }
        val updatedConfigs = pinnedAppsStore.moveTile(componentKey, delta, currentConfigs)
        applyConfigs(currentState.allApps, updatedConfigs)
    }

    fun selectEditTile(componentKey: String?) {
        _uiState.update { state ->
            state.copy(
                selectedEditTileKey = if (state.selectedEditTileKey == componentKey) null else componentKey,
                activeFlyout = ActiveFlyout.NONE
            )
        }
    }

    fun clearEditTile() {
        _uiState.update { it.copy(selectedEditTileKey = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setJumpListOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isJumpListOpen = open,
                activeFlyout = if (open) ActiveFlyout.NONE else it.activeFlyout
            )
        }
    }

    fun toggleFlyout(target: ActiveFlyout) {
        val next = if (_uiState.value.activeFlyout == target) ActiveFlyout.NONE else target
        _uiState.update {
            it.copy(
                activeFlyout = next,
                isJumpListOpen = false,
                selectedEditTileKey = null,
                fontFeedbackMessage = if (next == ActiveFlyout.SETTINGS) it.fontFeedbackMessage else null,
                injectionFeedback = if (next == ActiveFlyout.SETTINGS) it.injectionFeedback else null,
                hasOverlayPermission = Settings.canDrawOverlays(appContext)
            )
        }
        if (next == ActiveFlyout.QUICK_SETTINGS) {
            refreshQuickSettingsStates()
            refreshMediaState()
            sampleMetricsOnce()
        } else if (next == ActiveFlyout.SETTINGS) {
            refreshHookDiagnostics()
        }
    }

    fun openQuickSettings() {
        if (_uiState.value.activeFlyout == ActiveFlyout.QUICK_SETTINGS) return
        toggleFlyout(ActiveFlyout.QUICK_SETTINGS)
    }

    fun closeAllOverlays() {
        _uiState.update {
            it.copy(
                activeFlyout = ActiveFlyout.NONE,
                isJumpListOpen = false,
                selectedEditTileKey = null,
                fontFeedbackMessage = null,
                injectionFeedback = null
            )
        }
    }

    // --- Fluent Settings ---

    fun setTransparencyEnabled(enabled: Boolean) {
        val updated = fluentPreferencesStore.setTransparencyEnabled(enabled)
        _uiState.update { it.copy(fluentSettings = updated) }
    }

    fun setLiveTileRadiusDp(radiusDp: Float) {
        val updated = fluentPreferencesStore.setLiveTileRadiusDp(radiusDp)
        _uiState.update { it.copy(fluentSettings = updated) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        val updated = fluentPreferencesStore.setThemeMode(mode)
        _uiState.update { it.copy(fluentSettings = updated) }
    }

    fun importCustomFont(uri: Uri) {
        viewModelScope.launch {
            val result = fluentPreferencesStore.importCustomFont(uri)
            result.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        fluentSettings = updated,
                        fontFeedbackMessage = "Loaded ${updated.customFontName ?: "custom font"}"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        fontFeedbackMessage = err.message ?: "Unable to load selected font file"
                    )
                }
            }
        }
    }

    fun resetCustomFont() {
        val updated = fluentPreferencesStore.clearCustomFont()
        _uiState.update {
            it.copy(
                fluentSettings = updated,
                fontFeedbackMessage = "Restored bundled Selawik font"
            )
        }
    }

    // --- System Injection & Global Overlays ---

    fun refreshOverlayPermission() {
        _uiState.update { it.copy(hasOverlayPermission = Settings.canDrawOverlays(appContext)) }
    }

    fun grantOverlayPermissionViaRoot() {
        viewModelScope.launch {
            val result = rootShellManager.grantOverlayPermission()
            delay(180L)
            val granted = Settings.canDrawOverlays(appContext)
            _uiState.update {
                it.copy(
                    hasOverlayPermission = granted,
                    injectionFeedback = when {
                        granted -> "Overlay permission granted via KernelSU root"
                        result.isFailure -> result.exceptionOrNull()?.message
                            ?: "Root unavailable — grant overlay permission in Android Settings"
                        else -> "Updated appops; verify overlay permission"
                    }
                )
            }
        }
    }

    fun updateInjectionSettings(transform: (SystemInjectionSettings) -> SystemInjectionSettings) {
        val updated = transform(_uiState.value.injectionSettings)
        injectionPrefsStore.save(updated)
        XposedBridgeState.syncSettingsToRemote(updated)
        _uiState.update { it.copy(injectionSettings = updated) }
    }

    fun setCornerTriggerEnabled(enabled: Boolean) {
        updateInjectionSettings { it.copy(cornerTriggerEnabled = enabled) }
        if (Settings.canDrawOverlays(appContext)) {
            WinUiOverlayService.setCornerTrigger(appContext, enabled)
            _uiState.update {
                it.copy(
                    injectionFeedback = if (enabled) {
                        "Invisible top-right swipe strip active over all apps"
                    } else {
                        "Top-right corner trigger strip disabled"
                    }
                )
            }
        } else if (enabled) {
            _uiState.update {
                it.copy(injectionFeedback = "Grant Overlay Permission first to activate the corner trigger")
            }
        }
    }

    fun testGlobalQuickSettings() {
        if (!Settings.canDrawOverlays(appContext)) {
            _uiState.update {
                it.copy(injectionFeedback = "Grant Overlay Permission first to launch Global Quick Settings")
            }
            return
        }
        closeAllOverlays()
        WinUiOverlayService.showQuickSettings(appContext)
    }

    fun testGlobalVolumeFlyout() {
        if (!Settings.canDrawOverlays(appContext)) {
            _uiState.update {
                it.copy(injectionFeedback = "Grant Overlay Permission first to launch Global Volume Flyout")
            }
            return
        }
        closeAllOverlays()
        WinUiOverlayService.showVolumeFlyout(appContext)
    }

    fun softRestartSystemUi() {
        viewModelScope.launch {
            val result = rootShellManager.softRestartSystemUi()
            _uiState.update {
                it.copy(
                    injectionFeedback = if (result.isSuccess) {
                        "Soft-restarted SystemUI"
                    } else {
                        result.exceptionOrNull()?.message ?: "Root required to soft-restart SystemUI"
                    }
                )
            }
        }
    }

    fun refreshHookDiagnostics() {
        viewModelScope.launch {
            val saved = injectionPrefsStore.loadDiagnostics()
            val logcatLines = if (_uiState.value.quickSettings.rootStatus == RootStatus.GRANTED) {
                rootShellManager.readXposedDiagnosticsLogcat()
            } else {
                emptyList()
            }
            val merged = (saved + logcatLines).distinct().takeLast(50)
            if (merged.isNotEmpty()) {
                _uiState.update { it.copy(hookDiagnostics = merged) }
            }
        }
    }

    // --- Notifications ---

    fun dismissNotification(id: String) {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.filterNot { it.id == id })
        }
    }

    fun clearAllNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    // --- Media & Brightness Sliders ---

    fun setBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        _uiState.update {
            it.copy(quickSettings = it.quickSettings.copy(brightnessFraction = clamped))
        }
        val isGranted = _uiState.value.quickSettings.rootStatus == RootStatus.GRANTED
        brightnessCommitJob?.cancel()
        brightnessCommitJob = viewModelScope.launch {
            delay(45L)
            rootShellManager.setSystemBrightness(clamped, isGranted)
        }
    }

    fun sendMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        viewModelScope.launch {
            delay(180L)
            refreshMediaState()
        }
    }

    fun setMediaVolume(fraction: Float) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val clamped = fraction.coerceIn(0f, 1f)
        val target = (clamped * max).toInt()
        am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        _uiState.update {
            it.copy(mediaState = it.mediaState.copy(volumeFraction = clamped))
        }
    }

    private fun refreshMediaState() {
        _uiState.update { it.copy(mediaState = readMediaState()) }
    }

    private fun readMediaState(): MediaControlState {
        val am = audioManager ?: return MediaControlState()
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val active = am.isMusicActive
        return MediaControlState(
            isPlaying = active,
            volumeFraction = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f),
            statusLabel = if (active) "Now playing" else "Ready for playback"
        )
    }

    // --- Root Quick Settings ---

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

    private fun applyConfigs(apps: List<AppInfo>, configs: List<PinnedTileConfig>) {
        val appByKey = apps.associateBy { it.componentKey }
        val pinnedTiles = configs.mapNotNull { config ->
            appByKey[config.componentKey]?.let { app ->
                PinnedTile(app = app, size = config.size)
            }
        }
        _uiState.update {
            it.copy(
                allApps = apps,
                pinnedTiles = pinnedTiles,
                pinnedKeys = pinnedTiles.map { tile -> tile.app.componentKey }.toSet(),
                isLoadingApps = false
            )
        }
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

            // Auto-grant SYSTEM_ALERT_WINDOW via libsu when root is available
            if (isGranted && !Settings.canDrawOverlays(appContext)) {
                rootShellManager.grantOverlayPermission()
            }

            val (wifi, bluetooth, darkMode) = rootShellManager.readToggleStates(isGranted)
            val brightness = rootShellManager.readBrightnessFraction(isGranted)
            val overlayGranted = Settings.canDrawOverlays(appContext)

            // Restore corner trigger strip if previously enabled and overlay permission is ready
            val inj = injectionPrefsStore.load()
            if (inj.cornerTriggerEnabled && overlayGranted) {
                WinUiOverlayService.setCornerTrigger(appContext, true)
            }

            val timeLabel = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            val initialNotifications = buildList {
                add(
                    LauncherNotification(
                        id = "root_shell_status",
                        appTitle = "WinUI3ify Shell",
                        title = if (isGranted) "KernelSU / Root shell active" else "Root access not granted",
                        body = detail,
                        timestampLabel = timeLabel,
                        isAccent = isGranted
                    )
                )
                add(
                    LauncherNotification(
                        id = "fluent_tips",
                        appTitle = "System Injection",
                        title = "Global Overlays & Xposed API 102 ready",
                        body = "Open Fluent Settings → System Injection to test global overlays or enable SystemUI hooks.",
                        timestampLabel = timeLabel
                    )
                )
            }

            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        rootStatus = status,
                        rootDetail = detail,
                        wifiEnabled = wifi,
                        bluetoothEnabled = bluetooth,
                        darkModeEnabled = darkMode,
                        brightnessFraction = brightness,
                        lastError = null
                    ),
                    hasOverlayPermission = overlayGranted,
                    notifications = if (it.notifications.isEmpty()) initialNotifications else it.notifications
                )
            }
            sampleMetricsOnce()
            refreshHookDiagnostics()
        }
    }

    private fun refreshQuickSettingsStates() {
        viewModelScope.launch {
            val isGranted = _uiState.value.quickSettings.rootStatus == RootStatus.GRANTED
            val (wifi, bluetooth, darkMode) = rootShellManager.readToggleStates(isGranted)
            val brightness = rootShellManager.readBrightnessFraction(isGranted)
            _uiState.update {
                it.copy(
                    quickSettings = it.quickSettings.copy(
                        wifiEnabled = wifi,
                        bluetoothEnabled = bluetooth,
                        darkModeEnabled = darkMode,
                        brightnessFraction = brightness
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
                        lastError = "Root access required — tap the status chip above to retry."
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
                val intervalMs = if (_uiState.value.activeFlyout == ActiveFlyout.QUICK_SETTINGS) {
                    2_000L
                } else {
                    5_000L
                }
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
        brightnessCommitJob?.cancel()
        super.onCleared()
    }

    companion object {
        const val TOGGLE_WIFI = "wifi"
        const val TOGGLE_BLUETOOTH = "bluetooth"
        const val TOGGLE_DARK_MODE = "dark_mode"
    }
}
