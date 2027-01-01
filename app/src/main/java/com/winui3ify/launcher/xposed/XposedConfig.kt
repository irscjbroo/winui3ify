package com.winui3ify.launcher.xposed

import android.content.Context
import android.content.SharedPreferences
import android.os.UserManager

/**
 * Shared constants and Direct-Boot-safe storage for Modern Xposed API 102 SystemUI injection.
 *
 * All module switches are stored in Device Protected Storage (`createDeviceProtectedStorageContext`)
 * and mirrored into `XposedService.getRemotePreferences` so LSPosed and Direct Boot services
 * can safely read/write them before the user unlocks the device after reboot.
 */
object XposedConfig {
    const val TAG = "WinUI3ifyXposed"
    const val SYSTEMUI_PACKAGE = "com.android.systemui"
    const val LAUNCHER_PACKAGE = "com.winui3ify.launcher"

    const val PREFS_GROUP = "winui3ify_xposed_config"
    const val DPS_PREFS_NAME = "winui3ify_system_injection_dps"

    const val KEY_MASTER_ENABLED = "master_injection_enabled"
    const val KEY_INTERCEPT_QS = "intercept_global_qs"
    const val KEY_INTERCEPT_VOLUME = "intercept_global_volume"
    const val KEY_POLISH_CLOCK = "polish_statusbar_clock"
    const val KEY_CORNER_TRIGGER = "overlay_corner_trigger_enabled"
    const val KEY_DIAGNOSTICS_LOG = "hook_diagnostics_log"

    const val ACTION_SHOW_GLOBAL_QS = "com.winui3ify.launcher.ACTION_SHOW_GLOBAL_QS"
    const val ACTION_SHOW_GLOBAL_VOLUME = "com.winui3ify.launcher.ACTION_SHOW_GLOBAL_VOLUME"
    const val ACTION_HOOK_DIAGNOSTICS = "com.winui3ify.launcher.ACTION_HOOK_DIAGNOSTICS"
    const val EXTRA_DIAGNOSTICS_LINES = "extra_diagnostics_lines"
    const val EXTRA_VOLUME_STREAM = "extra_volume_stream"

    fun isUserUnlocked(context: Context): Boolean {
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
        return userManager?.isUserUnlocked ?: true
    }

    fun deviceProtectedPrefs(context: Context): SharedPreferences {
        val dpsContext = context.createDeviceProtectedStorageContext()
        return dpsContext.getSharedPreferences(DPS_PREFS_NAME, Context.MODE_PRIVATE)
    }
}

data class SystemInjectionSettings(
    val masterEnabled: Boolean = false,
    val interceptQuickSettings: Boolean = false,
    val interceptVolumeFlyout: Boolean = false,
    val polishStatusBarClock: Boolean = false,
    val cornerTriggerEnabled: Boolean = false
)

class SystemInjectionPrefsStore(private val context: Context) {

    private val prefs: SharedPreferences
        get() = XposedConfig.deviceProtectedPrefs(context)

    fun load(): SystemInjectionSettings {
        val p = prefs
        return SystemInjectionSettings(
            masterEnabled = p.getBoolean(XposedConfig.KEY_MASTER_ENABLED, false),
            interceptQuickSettings = p.getBoolean(XposedConfig.KEY_INTERCEPT_QS, false),
            interceptVolumeFlyout = p.getBoolean(XposedConfig.KEY_INTERCEPT_VOLUME, false),
            polishStatusBarClock = p.getBoolean(XposedConfig.KEY_POLISH_CLOCK, false),
            cornerTriggerEnabled = p.getBoolean(XposedConfig.KEY_CORNER_TRIGGER, false)
        )
    }

    fun save(settings: SystemInjectionSettings) {
        prefs.edit()
            .putBoolean(XposedConfig.KEY_MASTER_ENABLED, settings.masterEnabled)
            .putBoolean(XposedConfig.KEY_INTERCEPT_QS, settings.interceptQuickSettings)
            .putBoolean(XposedConfig.KEY_INTERCEPT_VOLUME, settings.interceptVolumeFlyout)
            .putBoolean(XposedConfig.KEY_POLISH_CLOCK, settings.polishStatusBarClock)
            .putBoolean(XposedConfig.KEY_CORNER_TRIGGER, settings.cornerTriggerEnabled)
            .apply()
    }

    fun loadDiagnostics(): List<String> {
        val raw = prefs.getString(XposedConfig.KEY_DIAGNOSTICS_LOG, "").orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split('\n').filter { it.isNotBlank() }
    }

    fun saveDiagnostics(lines: List<String>) {
        prefs.edit()
            .putString(XposedConfig.KEY_DIAGNOSTICS_LOG, lines.takeLast(60).joinToString("\n"))
            .apply()
    }
}
