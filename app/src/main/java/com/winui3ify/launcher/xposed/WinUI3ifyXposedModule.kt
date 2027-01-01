package com.winui3ify.launcher.xposed

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.AudioManager
import android.os.Build
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.TextView
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface
import java.lang.reflect.Method
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/**
 * Modern Xposed API 102 module scoped strictly to `com.android.systemui`.
 *
 * Design principles:
 * - Zero constructor logic; all initialization occurs in [onModuleLoaded] / [onPackageLoaded].
 * - Calls [detach] immediately for any process other than `com.android.systemui`.
 * - Uses strictly the API 102 interceptor-chain model with [XposedInterface.ExceptionMode.PROTECTIVE].
 * - Every Android 16 QPR2 SystemUI class/method lookup is defensively wrapped in try/catch and
 *   fails open to stock SystemUI with zero crashes if a ROM/QPR2 signature differs.
 * - Master Injection Kill Switch defaults to OFF until enabled inside Fluent Settings.
 */
class WinUI3ifyXposedModule : XposedModule() {

    private val hooksInstalled = AtomicBoolean(false)
    private val diagnosticsBroadcastSent = AtomicBoolean(false)
    private val diagnosticLines = CopyOnWriteArrayList<String>()

    @Volatile
    private var attachedProcessName: String = ""

    @Volatile
    private var cachedRemotePrefs: SharedPreferences? = null

    // Top-right swipe tracking state (UI thread only inside SystemUI touch dispatch)
    private var trackingTopRightSwipe = false
    private var swipeConsumed = false
    private var downX = 0f
    private var downY = 0f

    override fun onModuleLoaded(param: XposedModuleInterface.ModuleLoadedParam) {
        attachedProcessName = param.processName
        if (param.isSystemServer || param.processName != XposedConfig.SYSTEMUI_PACKAGE) {
            detach()
            return
        }

        recordDiagnostic(
            "Loaded in ${param.processName} (API ${getApiVersion()}, SDK ${Build.VERSION.SDK_INT})"
        )
        runCatching {
            cachedRemotePrefs = getRemotePreferences(XposedConfig.PREFS_GROUP)
            recordDiagnostic("RemotePreferences bound: ${XposedConfig.PREFS_GROUP}")
        }.onFailure { err ->
            recordDiagnostic("FALLBACK: RemotePreferences unavailable (${err.javaClass.simpleName})")
        }
    }

    override fun onPackageLoaded(param: XposedModuleInterface.PackageLoadedParam) {
        if (param.packageName != XposedConfig.SYSTEMUI_PACKAGE) {
            if (attachedProcessName != XposedConfig.SYSTEMUI_PACKAGE) {
                detach()
            }
            return
        }
        installSystemUiHooksOnce(param.defaultClassLoader, phase = "onPackageLoaded")
    }

    override fun onPackageReady(param: XposedModuleInterface.PackageReadyParam) {
        if (param.packageName != XposedConfig.SYSTEMUI_PACKAGE) return
        installSystemUiHooksOnce(param.classLoader, phase = "onPackageReady")
    }

    private fun installSystemUiHooksOnce(classLoader: ClassLoader, phase: String) {
        if (!hooksInstalled.compareAndSet(false, true)) return

        recordDiagnostic("Installing defensive SystemUI hooks ($phase)…")
        installQuickSettingsSwipeHook(classLoader)
        installVolumeDialogHook(classLoader)
        installStatusBarClockHook(classLoader)
        installDiagnosticsContextBridge(classLoader)
        tryBroadcastDiagnosticsFromCurrentApp()
    }

    // -------------------------------------------------------------------------
    // 1. Top-Right 45% Quick Settings Swipe Intercept (Left 55% untouched)
    // -------------------------------------------------------------------------

    private fun installQuickSettingsSwipeHook(classLoader: ClassLoader) {
        val candidates = listOf(
            "com.android.systemui.shade.NotificationShadeWindowView" to listOf("onInterceptTouchEvent", "dispatchTouchEvent"),
            "com.android.systemui.shade.ShadeWindowView" to listOf("onInterceptTouchEvent", "dispatchTouchEvent"),
            "com.android.systemui.statusbar.phone.StatusBarWindowView" to listOf("onInterceptTouchEvent", "dispatchTouchEvent"),
            "com.android.systemui.shade.NotificationPanelViewController" to listOf("handleExternalInterceptTouchEvent", "onTouchEvent"),
            "com.android.systemui.shade.ShadeViewController" to listOf("handleExternalInterceptTouchEvent", "onTouchEvent"),
            "com.android.systemui.shade.QuickSettingsControllerImpl" to listOf("onInterceptTouchEvent", "onTouchEvent")
        )

        var hookedAny = false
        for ((className, methodNames) in candidates) {
            val clazz = loadClassOrNull(classLoader, className)
            if (clazz == null) {
                recordDiagnostic("QS probe MISS: $className")
                continue
            }

            val method = findMotionEventMethod(clazz, methodNames)
            if (method == null) {
                recordDiagnostic("QS probe CLASS OK / METHOD MISS: $className (${methodNames.joinToString()})")
                continue
            }

            val installed = runCatching {
                hook(method)
                    .setPriority(XposedInterface.PRIORITY_DEFAULT)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept { chain ->
                        handleShadeTouchIntercept(chain)
                    }
                true
            }.onFailure { err ->
                recordDiagnostic("QS hook ERROR on $className#${method.name}: ${err.message}")
            }.getOrDefault(false)

            if (installed) {
                recordDiagnostic("QS hook MATCHED: $className#${method.name}")
                hookedAny = true
                break
            }
        }

        if (!hookedAny) {
            recordDiagnostic("QS hook FALLBACK: no compatible Android 16 QPR2 shade touch method matched (stock QS preserved)")
        }
    }

    private fun handleShadeTouchIntercept(chain: XposedInterface.Chain): Any? {
        if (!isFeatureEnabled(XposedConfig.KEY_INTERCEPT_QS)) {
            trackingTopRightSwipe = false
            swipeConsumed = false
            return chain.proceed()
        }

        val event = chain.args.firstOrNull { it is MotionEvent } as? MotionEvent
            ?: return chain.proceed()

        val context = resolveContextFromTarget(chain.thisObject)
            ?: return chain.proceed()

        val metrics = context.resources.displayMetrics
        val screenWidth = metrics.widthPixels.toFloat().coerceAtLeast(1f)
        val statusBarBandPx = (48f * metrics.density).coerceAtLeast(96f)
        val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                swipeConsumed = false
                val x = event.rawX
                val y = event.rawY
                // Strictly right 45% of top status bar band; left 55% ALWAYS stays stock Notifications
                val isTopRightBand = x >= screenWidth * 0.55f && y <= statusBarBandPx
                trackingTopRightSwipe = isTopRightBand
                downX = x
                downY = y
                return chain.proceed()
            }

            MotionEvent.ACTION_MOVE -> {
                if (!trackingTopRightSwipe) return chain.proceed()
                if (swipeConsumed) return true

                val dy = event.rawY - downY
                val dx = abs(event.rawX - downX)
                if (dy > touchSlop && dy > dx * 1.15f) {
                    val launched = dispatchOverlayTrigger(
                        context = context,
                        action = XposedConfig.ACTION_SHOW_GLOBAL_QS
                    )
                    if (launched) {
                        swipeConsumed = true
                        trackingTopRightSwipe = false
                        return true
                    }
                    // Fail open to stock QS if trigger failed
                    trackingTopRightSwipe = false
                }
                return chain.proceed()
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val wasConsumed = swipeConsumed
                trackingTopRightSwipe = false
                swipeConsumed = false
                if (wasConsumed) return true
                return chain.proceed()
            }

            else -> return chain.proceed()
        }
    }

    // -------------------------------------------------------------------------
    // 2. Global WinUI 3 Volume Flyout Intercept (`VolumeDialogImpl`)
    // -------------------------------------------------------------------------

    private fun installVolumeDialogHook(classLoader: ClassLoader) {
        val className = "com.android.systemui.volume.VolumeDialogImpl"
        val clazz = loadClassOrNull(classLoader, className)
        if (clazz == null) {
            recordDiagnostic("Volume hook FALLBACK: $className not found (stock Volume preserved)")
            return
        }

        val targetMethods = buildList {
            for (methodName in listOf("showH", "onShowRequested")) {
                clazz.declaredMethods
                    .filter { it.name == methodName }
                    .forEach { add(it) }
            }
        }

        if (targetMethods.isEmpty()) {
            recordDiagnostic("Volume hook FALLBACK: no showH/onShowRequested on $className")
            return
        }

        var hookedCount = 0
        for (method in targetMethods) {
            runCatching {
                hook(method)
                    .setPriority(XposedInterface.PRIORITY_DEFAULT)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept { chain ->
                        if (!isFeatureEnabled(XposedConfig.KEY_INTERCEPT_VOLUME)) {
                            return@intercept chain.proceed()
                        }

                        val context = resolveContextFromTarget(chain.thisObject)
                            ?: return@intercept chain.proceed()

                        val dispatched = dispatchOverlayTrigger(
                            context = context,
                            action = XposedConfig.ACTION_SHOW_GLOBAL_VOLUME,
                            volumeStream = AudioManager.STREAM_MUSIC
                        )
                        if (dispatched) {
                            // Suppress stock SystemUI volume popup cleanly
                            null
                        } else {
                            // Fail open immediately to stock volume popup
                            chain.proceed()
                        }
                    }
                hookedCount++
                recordDiagnostic("Volume hook MATCHED: $className#${method.name}(${method.parameterCount} args)")
            }.onFailure { err ->
                recordDiagnostic("Volume hook ERROR on $className#${method.name}: ${err.message}")
            }
        }

        if (hookedCount == 0) {
            recordDiagnostic("Volume hook FALLBACK: failed to attach hooks on $className")
        }
    }

    // -------------------------------------------------------------------------
    // 3. Status Bar Clock Polish (`com.android.systemui.statusbar.policy.Clock`)
    // -------------------------------------------------------------------------

    private fun installStatusBarClockHook(classLoader: ClassLoader) {
        val className = "com.android.systemui.statusbar.policy.Clock"
        val clazz = loadClassOrNull(classLoader, className)
        if (clazz == null) {
            recordDiagnostic("Clock hook FALLBACK: $className not found")
            return
        }

        val methods = clazz.declaredMethods.filter { it.name == "updateClock" }
        if (methods.isEmpty()) {
            recordDiagnostic("Clock hook FALLBACK: updateClock not found on $className")
            return
        }

        var hookedCount = 0
        for (method in methods) {
            runCatching {
                hook(method)
                    .setPriority(XposedInterface.PRIORITY_DEFAULT)
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept { chain ->
                        val result = chain.proceed()
                        if (isFeatureEnabled(XposedConfig.KEY_POLISH_CLOCK)) {
                            val clockView = chain.thisObject as? TextView
                            if (clockView != null) {
                                if (clockView.fontFeatureSettings != "tnum") {
                                    clockView.fontFeatureSettings = "tnum"
                                }
                                if (abs(clockView.letterSpacing - 0.02f) > 0.001f) {
                                    clockView.letterSpacing = 0.02f
                                }
                            }
                        }
                        result
                    }
                hookedCount++
                recordDiagnostic("Clock hook MATCHED: $className#${method.name}(${method.parameterCount} args)")
            }.onFailure { err ->
                recordDiagnostic("Clock hook ERROR on $className#${method.name}: ${err.message}")
            }
        }

        if (hookedCount == 0) {
            recordDiagnostic("Clock hook FALLBACK: failed to attach updateClock hooks")
        }
    }

    // -------------------------------------------------------------------------
    // Diagnostics & Helper Utilities
    // -------------------------------------------------------------------------

    private fun installDiagnosticsContextBridge(classLoader: ClassLoader) {
        runCatching {
            val appOnCreate = Application::class.java.getDeclaredMethod("onCreate")
            hook(appOnCreate)
                .setPriority(XposedInterface.PRIORITY_LOWEST)
                .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                .intercept { chain ->
                    val res = chain.proceed()
                    val app = chain.thisObject as? Context
                    if (app != null && diagnosticsBroadcastSent.compareAndSet(false, true)) {
                        broadcastDiagnostics(app)
                    }
                    res
                }
        }.onFailure {
            // Non-critical diagnostic helper; safe to ignore
        }
    }

    private fun tryBroadcastDiagnosticsFromCurrentApp() {
        runCatching {
            val activityThread = Class.forName("android.app.ActivityThread")
            val currentApp = activityThread
                .getDeclaredMethod("currentApplication")
                .invoke(null) as? Context
            if (currentApp != null && diagnosticsBroadcastSent.compareAndSet(false, true)) {
                broadcastDiagnostics(currentApp)
            }
        }
    }

    private fun broadcastDiagnostics(context: Context) {
        runCatching {
            val intent = Intent(XposedConfig.ACTION_HOOK_DIAGNOSTICS).apply {
                component = ComponentName(
                    XposedConfig.LAUNCHER_PACKAGE,
                    SystemInjectionReceiver::class.java.name
                )
                putStringArrayListExtra(
                    XposedConfig.EXTRA_DIAGNOSTICS_LINES,
                    ArrayList(diagnosticLines)
                )
            }
            context.sendBroadcast(intent)
        }
    }

    private fun dispatchOverlayTrigger(
        context: Context,
        action: String,
        volumeStream: Int? = null
    ): Boolean {
        return runCatching {
            val intent = Intent(action).apply {
                component = ComponentName(
                    XposedConfig.LAUNCHER_PACKAGE,
                    SystemInjectionReceiver::class.java.name
                )
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                if (volumeStream != null) {
                    putExtra(XposedConfig.EXTRA_VOLUME_STREAM, volumeStream)
                }
            }
            context.sendBroadcast(intent)
            true
        }.onFailure { err ->
            log(Log.WARN, XposedConfig.TAG, "Overlay trigger broadcast failed ($action)", err)
        }.getOrDefault(false)
    }

    private fun isFeatureEnabled(featureKey: String): Boolean {
        val prefs = remotePrefs() ?: return false
        val masterOn = runCatching {
            prefs.getBoolean(XposedConfig.KEY_MASTER_ENABLED, false)
        }.getOrDefault(false)
        if (!masterOn) return false

        return runCatching {
            prefs.getBoolean(featureKey, false)
        }.getOrDefault(false)
    }

    private fun remotePrefs(): SharedPreferences? {
        cachedRemotePrefs?.let { return it }
        return runCatching {
            getRemotePreferences(XposedConfig.PREFS_GROUP).also { cachedRemotePrefs = it }
        }.getOrNull()
    }

    private fun loadClassOrNull(classLoader: ClassLoader, name: String): Class<*>? {
        return runCatching { Class.forName(name, false, classLoader) }.getOrNull()
    }

    private fun findMotionEventMethod(clazz: Class<*>, candidateNames: List<String>): Method? {
        for (methodName in candidateNames) {
            val found = runCatching {
                clazz.declaredMethods.firstOrNull { method ->
                    method.name == methodName &&
                        method.parameterTypes.any { MotionEvent::class.java.isAssignableFrom(it) }
                }
            }.getOrNull()
            if (found != null) return found
        }
        return null
    }

    private fun resolveContextFromTarget(target: Any?): Context? {
        if (target == null) return null
        if (target is Context) return target
        if (target is View) return target.context

        // Reflectively inspect common SystemUI controller fields (`mContext`, `mView`)
        return runCatching {
            var clazz: Class<*>? = target.javaClass
            while (clazz != null && clazz != Any::class.java) {
                for (field in clazz.declaredFields) {
                    if (Context::class.java.isAssignableFrom(field.type)) {
                        field.isAccessible = true
                        val value = field.get(target) as? Context
                        if (value != null) return@runCatching value
                    }
                    if (View::class.java.isAssignableFrom(field.type)) {
                        field.isAccessible = true
                        val view = field.get(target) as? View
                        if (view != null) return@runCatching view.context
                    }
                }
                clazz = clazz.superclass
            }
            null
        }.getOrNull()
    }

    private fun recordDiagnostic(message: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val line = "[$ts] $message"
        diagnosticLines.add(line)
        runCatching { log(Log.INFO, XposedConfig.TAG, line) }
    }
}
