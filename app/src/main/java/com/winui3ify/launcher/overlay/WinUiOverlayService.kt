package com.winui3ify.launcher.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.winui3ify.launcher.R
import com.winui3ify.launcher.data.FluentPreferencesStore
import com.winui3ify.launcher.data.FluentSettingsState
import com.winui3ify.launcher.data.QuickSettingsState
import com.winui3ify.launcher.data.RootShellManager
import com.winui3ify.launcher.data.RootStatus
import com.winui3ify.launcher.data.SystemMetrics
import com.winui3ify.launcher.data.SystemMetricsProvider
import com.winui3ify.launcher.ui.quicksettings.QuickSettingsCard
import com.winui3ify.launcher.ui.theme.WinUI3ifyTheme
import com.winui3ify.launcher.viewmodel.LauncherViewModel
import com.winui3ify.launcher.viewmodel.MediaControlState
import com.winui3ify.launcher.xposed.SystemInjectionPrefsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Global WinUI 3 system overlay controller running over any app via `TYPE_APPLICATION_OVERLAY`
 * with native Android 14+ behind-window blur (`FLAG_BLUR_BEHIND` + `blurBehindRadius = 48`).
 *
 * Hosts:
 * - Global frosted WinUI 3 Quick Settings + Surface Duo 12L sliders + Media Card
 * - Compact auto-hiding (2.5s) WinUI 3 Volume Flyout
 * - Optional invisible top-right corner swipe trigger strip for testing without Xposed
 */
class WinUiOverlayService : Service(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var windowManager: WindowManager
    private lateinit var rootShellManager: RootShellManager
    private lateinit var metricsProvider: SystemMetricsProvider
    private lateinit var fluentPrefsStore: FluentPreferencesStore
    private var audioManager: AudioManager? = null

    private var activeOverlayView: View? = null
    private var activeOverlayMode: OverlayMode = OverlayMode.NONE
    private var cornerTriggerView: View? = null

    private var volumeAutoHideJob: Job? = null
    private var metricsPollJob: Job? = null
    private var brightnessCommitJob: Job? = null
    private var lastNonZeroVolumeFraction: Float = 0.5f

    private val fluentSettingsFlow = MutableStateFlow(FluentSettingsState())
    private val quickSettingsFlow = MutableStateFlow(QuickSettingsState())
    private val metricsFlow = MutableStateFlow(SystemMetrics())
    private val mediaStateFlow = MutableStateFlow(MediaControlState())
    private val volumeStreamFlow = MutableStateFlow(AudioManager.STREAM_MUSIC)

    private enum class OverlayMode {
        NONE,
        QUICK_SETTINGS,
        VOLUME
    }

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        rootShellManager = RootShellManager(applicationContext)
        metricsProvider = SystemMetricsProvider(applicationContext, rootShellManager)
        fluentPrefsStore = FluentPreferencesStore(applicationContext)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        ensureForegroundNotification()
        refreshOverlayStateAsync()

        // Restore optional corner trigger strip if enabled in Device Protected Storage
        val injectionSettings = SystemInjectionPrefsStore(applicationContext).load()
        if (injectionSettings.cornerTriggerEnabled) {
            attachCornerTriggerStrip()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureForegroundNotification()
        fluentSettingsFlow.value = fluentPrefsStore.load()

        when (intent?.action) {
            ACTION_SHOW_QUICK_SETTINGS -> {
                if (activeOverlayMode == OverlayMode.QUICK_SETTINGS) {
                    dismissActiveOverlay()
                } else {
                    showQuickSettingsOverlay()
                }
            }

            ACTION_SHOW_VOLUME_FLYOUT -> {
                val stream = intent.getIntExtra(EXTRA_VOLUME_STREAM, AudioManager.STREAM_MUSIC)
                volumeStreamFlow.value = stream
                showVolumeFlyoutOverlay()
            }

            ACTION_SET_CORNER_TRIGGER -> {
                val enabled = intent.getBooleanExtra(EXTRA_CORNER_TRIGGER_ENABLED, false)
                if (enabled) {
                    attachCornerTriggerStrip()
                } else {
                    detachCornerTriggerStrip()
                }
            }

            ACTION_HIDE_ALL -> {
                dismissActiveOverlay()
            }
        }

        stopSelfIfCompletelyIdle()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        volumeAutoHideJob?.cancel()
        metricsPollJob?.cancel()
        brightnessCommitJob?.cancel()
        dismissActiveOverlay()
        detachCornerTriggerStrip()
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun showQuickSettingsOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "SYSTEM_ALERT_WINDOW permission not granted; skipping global Quick Settings")
            return
        }

        dismissActiveOverlay()
        refreshOverlayStateAsync()
        startMetricsPolling()

        val settings = fluentSettingsFlow.value
        val blurRadius = if (settings.transparencyEnabled) BLUR_BEHIND_RADIUS_PX else 0

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_BLUR_BEHIND or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            blurBehindRadius = blurRadius
        }

        val container = createDismissableOverlayContainer(
            onBackPressed = { dismissActiveOverlay() },
            onOutsideTouch = { dismissActiveOverlay() }
        ) {
            val fSettings by fluentSettingsFlow.collectAsState()
            val qsState by quickSettingsFlow.collectAsState()
            val metrics by metricsFlow.collectAsState()
            val media by mediaStateFlow.collectAsState()

            WinUI3ifyTheme(fluentSettings = fSettings) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { dismissActiveOverlay() }
                        )
                        .statusBarsPadding()
                        .padding(top = 18.dp, start = 12.dp, end = 12.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Consume clicks on the card itself so they do not dismiss the overlay
                    Box(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                    ) {
                        QuickSettingsCard(
                            state = qsState,
                            metrics = metrics,
                            mediaState = media,
                            onToggleWifi = ::toggleWifi,
                            onToggleBluetooth = ::toggleBluetooth,
                            onToggleDarkMode = ::toggleDarkMode,
                            onRetryRoot = { refreshOverlayStateAsync(forceRetryRoot = true) },
                            onBrightnessChange = ::updateBrightness,
                            onMediaKey = ::dispatchMediaKey,
                            onVolumeChange = { updateVolume(AudioManager.STREAM_MUSIC, it) }
                        )
                    }
                }
            }
        }

        runCatching {
            windowManager.addView(container, layoutParams)
            activeOverlayView = container
            activeOverlayMode = OverlayMode.QUICK_SETTINGS
        }.onFailure { err ->
            Log.e(TAG, "Failed to attach global Quick Settings overlay", err)
        }
    }

    private fun showVolumeFlyoutOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Log.w(TAG, "SYSTEM_ALERT_WINDOW permission not granted; skipping global Volume flyout")
            return
        }

        refreshMediaVolume(volumeStreamFlow.value)

        if (activeOverlayMode == OverlayMode.VOLUME && activeOverlayView != null) {
            scheduleVolumeAutoHide()
            return
        }

        dismissActiveOverlay()

        val settings = fluentSettingsFlow.value
        val blurRadius = if (settings.transparencyEnabled) BLUR_BEHIND_RADIUS_PX else 0
        val topOffsetPx = (48 * resources.displayMetrics.density).toInt()

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_BLUR_BEHIND or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = topOffsetPx
            blurBehindRadius = blurRadius
        }

        val container = createDismissableOverlayContainer(
            onBackPressed = { dismissActiveOverlay() },
            onOutsideTouch = { dismissActiveOverlay() }
        ) {
            val fSettings by fluentSettingsFlow.collectAsState()
            val media by mediaStateFlow.collectAsState()
            val stream by volumeStreamFlow.collectAsState()

            WinUI3ifyTheme(fluentSettings = fSettings) {
                GlobalVolumeFlyoutCard(
                    streamLabel = streamDisplayName(stream),
                    volumeFraction = media.volumeFraction,
                    isMuted = media.volumeFraction <= 0.005f,
                    onVolumeChange = { fraction ->
                        scheduleVolumeAutoHide()
                        updateVolume(stream, fraction)
                    },
                    onToggleMute = {
                        scheduleVolumeAutoHide()
                        toggleMute(stream)
                    },
                    onDismiss = { dismissActiveOverlay() },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        runCatching {
            windowManager.addView(container, layoutParams)
            activeOverlayView = container
            activeOverlayMode = OverlayMode.VOLUME
            scheduleVolumeAutoHide()
        }.onFailure { err ->
            Log.e(TAG, "Failed to attach global Volume flyout overlay", err)
        }
    }

    private fun scheduleVolumeAutoHide() {
        volumeAutoHideJob?.cancel()
        volumeAutoHideJob = serviceScope.launch {
            delay(VOLUME_AUTO_HIDE_MS)
            if (activeOverlayMode == OverlayMode.VOLUME) {
                dismissActiveOverlay()
            }
        }
    }

    private fun dismissActiveOverlay() {
        volumeAutoHideJob?.cancel()
        metricsPollJob?.cancel()
        val view = activeOverlayView ?: return
        activeOverlayView = null
        activeOverlayMode = OverlayMode.NONE
        runCatching { windowManager.removeViewImmediate(view) }
            .onFailure { runCatching { windowManager.removeView(view) } }
        stopSelfIfCompletelyIdle()
    }

    private fun attachCornerTriggerStrip() {
        if (cornerTriggerView != null || !Settings.canDrawOverlays(this)) return

        val density = resources.displayMetrics.density
        val stripWidth = (96 * density).toInt()
        val stripHeight = (34 * density).toInt()
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop

        val triggerView = object : View(this) {
            private var startX = 0f
            private var startY = 0f
            private var fired = false

            override fun onTouchEvent(event: MotionEvent): Boolean {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.rawX
                        startY = event.rawY
                        fired = false
                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {
                        if (!fired) {
                            val dy = event.rawY - startY
                            val dx = abs(event.rawX - startX)
                            if (dy > touchSlop && dy > dx * 1.15f) {
                                fired = true
                                showQuickSettingsOverlay()
                            }
                        }
                        return true
                    }

                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        fired = false
                        return true
                    }
                }
                return super.onTouchEvent(event)
            }
        }

        val params = WindowManager.LayoutParams(
            stripWidth,
            stripHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
        }

        runCatching {
            windowManager.addView(triggerView, params)
            cornerTriggerView = triggerView
        }.onFailure { err ->
            Log.w(TAG, "Unable to attach top-right corner trigger strip", err)
        }
    }

    private fun detachCornerTriggerStrip() {
        val view = cornerTriggerView ?: return
        cornerTriggerView = null
        runCatching { windowManager.removeViewImmediate(view) }
            .onFailure { runCatching { windowManager.removeView(view) } }
        stopSelfIfCompletelyIdle()
    }

    private fun stopSelfIfCompletelyIdle() {
        if (activeOverlayView == null && cornerTriggerView == null) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun createDismissableOverlayContainer(
        onBackPressed: () -> Unit,
        onOutsideTouch: () -> Unit,
        content: @androidx.compose.runtime.Composable () -> Unit
    ): FrameLayout {
        val root = object : FrameLayout(this) {
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    onBackPressed()
                    return true
                }
                return super.dispatchKeyEvent(event)
            }

            override fun onTouchEvent(event: MotionEvent): Boolean {
                if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
                    onOutsideTouch()
                    return true
                }
                return super.onTouchEvent(event)
            }
        }

        root.setViewTreeLifecycleOwner(this)
        root.setViewTreeSavedStateRegistryOwner(this)
        root.setViewTreeViewModelStoreOwner(this)

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setContent(content)
        }
        root.addView(
            composeView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
        )
        return root
    }

    // --- Quick Settings / Volume / Root Operations inside Overlay ---

    private fun refreshOverlayStateAsync(forceRetryRoot: Boolean = false) {
        serviceScope.launch {
            val (status, detail) = rootShellManager.ensureRootShell(forceRetry = forceRetryRoot)
            val isGranted = status == RootStatus.GRANTED
            val (wifi, bt, dark) = rootShellManager.readToggleStates(isGranted)
            val brightness = rootShellManager.readBrightnessFraction(isGranted)
            quickSettingsFlow.update {
                it.copy(
                    rootStatus = status,
                    rootDetail = detail,
                    wifiEnabled = wifi,
                    bluetoothEnabled = bt,
                    darkModeEnabled = dark,
                    brightnessFraction = brightness,
                    lastError = null
                )
            }
            refreshMediaVolume(volumeStreamFlow.value)
            metricsFlow.value = metricsProvider.sample(isGranted)
        }
    }

    private fun startMetricsPolling() {
        metricsPollJob?.cancel()
        metricsPollJob = serviceScope.launch {
            while (isActive && activeOverlayMode == OverlayMode.QUICK_SETTINGS) {
                val isGranted = quickSettingsFlow.value.rootStatus == RootStatus.GRANTED
                metricsFlow.value = metricsProvider.sample(isGranted)
                delay(2_000L)
            }
        }
    }

    private fun toggleWifi() {
        val target = !(quickSettingsFlow.value.wifiEnabled ?: false)
        runRootToggle(
            key = LauncherViewModel.TOGGLE_WIFI,
            optimistic = { it.copy(wifiEnabled = target) },
            action = { rootShellManager.setWifiEnabled(target) }
        )
    }

    private fun toggleBluetooth() {
        val target = !(quickSettingsFlow.value.bluetoothEnabled ?: false)
        runRootToggle(
            key = LauncherViewModel.TOGGLE_BLUETOOTH,
            optimistic = { it.copy(bluetoothEnabled = target) },
            action = { rootShellManager.setBluetoothEnabled(target) }
        )
    }

    private fun toggleDarkMode() {
        val target = !(quickSettingsFlow.value.darkModeEnabled ?: false)
        runRootToggle(
            key = LauncherViewModel.TOGGLE_DARK_MODE,
            optimistic = { it.copy(darkModeEnabled = target) },
            action = { rootShellManager.setDarkModeEnabled(target) }
        )
    }

    private fun runRootToggle(
        key: String,
        optimistic: (QuickSettingsState) -> QuickSettingsState,
        action: suspend () -> Result<Unit>
    ) {
        val current = quickSettingsFlow.value
        if (current.busyToggle != null) return
        if (current.rootStatus != RootStatus.GRANTED) {
            quickSettingsFlow.update {
                it.copy(lastError = "Root access required — tap the status chip above to retry.")
            }
            return
        }
        serviceScope.launch {
            quickSettingsFlow.update { optimistic(it.copy(busyToggle = key, lastError = null)) }
            val result = action()
            delay(350L)
            val (wifi, bt, dark) = rootShellManager.readToggleStates(true)
            quickSettingsFlow.update {
                it.copy(
                    wifiEnabled = wifi,
                    bluetoothEnabled = bt,
                    darkModeEnabled = dark,
                    busyToggle = null,
                    lastError = result.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun updateBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        quickSettingsFlow.update { it.copy(brightnessFraction = clamped) }
        val isGranted = quickSettingsFlow.value.rootStatus == RootStatus.GRANTED
        brightnessCommitJob?.cancel()
        brightnessCommitJob = serviceScope.launch {
            delay(45L)
            rootShellManager.setSystemBrightness(clamped, isGranted)
        }
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val am = audioManager ?: return
        val now = SystemClock.uptimeMillis()
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
        am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        serviceScope.launch {
            delay(180L)
            refreshMediaVolume(AudioManager.STREAM_MUSIC)
        }
    }

    private fun updateVolume(stream: Int, fraction: Float) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val clamped = fraction.coerceIn(0f, 1f)
        if (clamped > 0.02f) lastNonZeroVolumeFraction = clamped
        val target = (clamped * max).toInt()
        am.setStreamVolume(stream, target, 0)
        mediaStateFlow.update { it.copy(volumeFraction = clamped) }
    }

    private fun toggleMute(stream: Int) {
        val current = mediaStateFlow.value.volumeFraction
        if (current > 0.01f) {
            lastNonZeroVolumeFraction = current
            updateVolume(stream, 0f)
        } else {
            updateVolume(stream, lastNonZeroVolumeFraction.coerceAtLeast(0.25f))
        }
    }

    private fun refreshMediaVolume(stream: Int) {
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val current = am.getStreamVolume(stream)
        val frac = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
        if (frac > 0.02f) lastNonZeroVolumeFraction = frac
        val playing = am.isMusicActive
        mediaStateFlow.value = MediaControlState(
            isPlaying = playing,
            volumeFraction = frac,
            statusLabel = if (playing) "Now playing" else "Ready for playback"
        )
    }

    private fun streamDisplayName(stream: Int): String = when (stream) {
        AudioManager.STREAM_RING -> "Ring"
        AudioManager.STREAM_ALARM -> "Alarm"
        AudioManager.STREAM_NOTIFICATION -> "Notification"
        AudioManager.STREAM_VOICE_CALL -> "Call"
        else -> "Media"
    }

    private fun ensureForegroundNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(NOTIFICATION_CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "WinUI3ify Global Overlays",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps WinUI 3 global Quick Settings and Volume overlays responsive"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }

        val notification = Notification.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("WinUI3ify Overlays Active")
            .setContentText("Ready for global Quick Settings & Volume flyouts")
            .setOngoing(true)
            .build()

        runCatching {
            startForeground(
                FOREGROUND_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        }.onFailure { err ->
            Log.w(TAG, "Unable to promote WinUiOverlayService to foreground: ${err.message}")
        }
    }

    companion object {
        private const val TAG = "WinUiOverlayService"
        private const val NOTIFICATION_CHANNEL_ID = "winui3ify_global_overlays"
        private const val FOREGROUND_NOTIFICATION_ID = 3101
        private const val BLUR_BEHIND_RADIUS_PX = 48
        private const val VOLUME_AUTO_HIDE_MS = 2_500L

        const val ACTION_SHOW_QUICK_SETTINGS = "com.winui3ify.launcher.overlay.SHOW_QS"
        const val ACTION_SHOW_VOLUME_FLYOUT = "com.winui3ify.launcher.overlay.SHOW_VOLUME"
        const val ACTION_SET_CORNER_TRIGGER = "com.winui3ify.launcher.overlay.SET_CORNER_TRIGGER"
        const val ACTION_HIDE_ALL = "com.winui3ify.launcher.overlay.HIDE_ALL"

        const val EXTRA_CORNER_TRIGGER_ENABLED = "extra_corner_trigger_enabled"
        const val EXTRA_VOLUME_STREAM = "extra_volume_stream"

        fun showQuickSettings(context: Context) {
            val intent = Intent(context, WinUiOverlayService::class.java).apply {
                action = ACTION_SHOW_QUICK_SETTINGS
            }
            startSafely(context, intent)
        }

        fun showVolumeFlyout(context: Context, stream: Int = AudioManager.STREAM_MUSIC) {
            val intent = Intent(context, WinUiOverlayService::class.java).apply {
                action = ACTION_SHOW_VOLUME_FLYOUT
                putExtra(EXTRA_VOLUME_STREAM, stream)
            }
            startSafely(context, intent)
        }

        fun setCornerTrigger(context: Context, enabled: Boolean) {
            val intent = Intent(context, WinUiOverlayService::class.java).apply {
                action = ACTION_SET_CORNER_TRIGGER
                putExtra(EXTRA_CORNER_TRIGGER_ENABLED, enabled)
            }
            startSafely(context, intent)
        }

        private fun startSafely(context: Context, intent: Intent) {
            runCatching {
                context.startForegroundService(intent)
            }.onFailure {
                runCatching { context.startService(intent) }
            }
        }
    }
}
