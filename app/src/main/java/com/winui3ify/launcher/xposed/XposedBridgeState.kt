package com.winui3ify.launcher.xposed

import android.content.Context
import android.util.Log
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

data class XposedFrameworkStatus(
    val isActive: Boolean = false,
    val frameworkName: String = "Not Connected",
    val frameworkVersion: String = "",
    val apiVersion: Int = 0
)

/**
 * Direct-Boot-safe coordinator for `libxposed:service` (`XposedServiceHelper`), remote
 * preferences mirroring, and live hook diagnostic log state.
 */
object XposedBridgeState {

    private val initialized = AtomicBoolean(false)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var activeService: XposedService? = null

    private val _frameworkStatus = MutableStateFlow(XposedFrameworkStatus())
    val frameworkStatus: StateFlow<XposedFrameworkStatus> = _frameworkStatus.asStateFlow()

    private val _diagnostics = MutableStateFlow<List<String>>(emptyList())
    val diagnostics: StateFlow<List<String>> = _diagnostics.asStateFlow()

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val dpsContext = context.applicationContext.createDeviceProtectedStorageContext()
        appContext = dpsContext

        // Load previously recorded SystemUI hook diagnostics safely from Device Protected Storage
        runCatching {
            val saved = SystemInjectionPrefsStore(dpsContext).loadDiagnostics()
            if (saved.isNotEmpty()) {
                _diagnostics.value = saved
            }
        }

        // Register Direct-Boot-safe Modern Xposed API 102 service listener
        runCatching {
            XposedServiceHelper.registerListener(object : XposedServiceHelper.OnServiceListener {
                override fun onServiceBind(service: XposedService) {
                    activeService = service
                    val name = runCatching { service.frameworkName }.getOrDefault("LSPosed")
                    val version = runCatching { service.frameworkVersion }.getOrDefault("")
                    val api = runCatching { service.apiVersion }.getOrDefault(XposedService.API_102)
                    _frameworkStatus.value = XposedFrameworkStatus(
                        isActive = true,
                        frameworkName = name,
                        frameworkVersion = version,
                        apiVersion = api
                    )
                    // Push current Device Protected Storage toggles into Xposed RemotePreferences
                    val current = SystemInjectionPrefsStore(dpsContext).load()
                    pushSettingsToRemote(service, current)
                    Log.i(XposedConfig.TAG, "Bound XposedService: $name $version (API $api)")
                }

                override fun onServiceDied(service: XposedService) {
                    if (activeService === service) {
                        activeService = null
                    }
                    _frameworkStatus.value = XposedFrameworkStatus(
                        isActive = false,
                        frameworkName = "Disconnected",
                        frameworkVersion = "",
                        apiVersion = 0
                    )
                }
            })
        }.onFailure { err ->
            Log.w(XposedConfig.TAG, "XposedServiceHelper registration skipped: ${err.message}")
        }
    }

    fun syncSettingsToRemote(settings: SystemInjectionSettings) {
        val service = activeService ?: return
        pushSettingsToRemote(service, settings)
    }

    fun updateDiagnostics(context: Context, lines: List<String>) {
        if (lines.isEmpty()) return
        val dpsContext = context.applicationContext.createDeviceProtectedStorageContext()
        SystemInjectionPrefsStore(dpsContext).saveDiagnostics(lines)
        _diagnostics.value = lines.takeLast(60)
    }

    private fun pushSettingsToRemote(service: XposedService, settings: SystemInjectionSettings) {
        runCatching {
            val remotePrefs = service.getRemotePreferences(XposedConfig.PREFS_GROUP)
            remotePrefs.edit()
                .putBoolean(XposedConfig.KEY_MASTER_ENABLED, settings.masterEnabled)
                .putBoolean(XposedConfig.KEY_INTERCEPT_QS, settings.interceptQuickSettings)
                .putBoolean(XposedConfig.KEY_INTERCEPT_VOLUME, settings.interceptVolumeFlyout)
                .putBoolean(XposedConfig.KEY_POLISH_CLOCK, settings.polishStatusBarClock)
                .apply()
        }.onFailure { err ->
            Log.w(XposedConfig.TAG, "Unable to sync RemotePreferences: ${err.message}")
        }
    }
}
