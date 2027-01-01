package com.winui3ify.launcher.data

import android.content.Context

class PinnedAppsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun resolvePinnedKeys(installedApps: List<AppInfo>): List<String> {
        val installedByKey = installedApps.associateBy { it.componentKey }
        if (!prefs.contains(KEY_PINNED_COMPONENTS)) {
            val defaults = pickSmartDefaults(installedApps)
            savePinnedKeys(defaults)
            return defaults
        }

        val saved = prefs.getString(KEY_PINNED_COMPONENTS, "")
            .orEmpty()
            .split('\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it in installedByKey }

        return saved
    }

    fun togglePin(componentKey: String, currentKeys: List<String>): List<String> {
        val updated = if (componentKey in currentKeys) {
            currentKeys.filterNot { it == componentKey }
        } else {
            currentKeys + componentKey
        }
        savePinnedKeys(updated)
        return updated
    }

    private fun savePinnedKeys(keys: List<String>) {
        prefs.edit()
            .putString(KEY_PINNED_COMPONENTS, keys.joinToString("\n"))
            .apply()
    }

    private fun pickSmartDefaults(installedApps: List<AppInfo>): List<String> {
        val preferredKeywords = listOf(
            "settings",
            "browser",
            "firefox",
            "chrome",
            "chromium",
            "vanadium",
            "messaging",
            "sms",
            "dialer",
            "phone",
            "camera",
            "files",
            "documentsui",
            "termux",
            "fdroid"
        )

        val picked = LinkedHashSet<String>()
        for (keyword in preferredKeywords) {
            if (picked.size >= DEFAULT_PIN_COUNT) break
            val match = installedApps.firstOrNull { app ->
                app.componentKey !in picked &&
                    (app.packageName.contains(keyword, ignoreCase = true) ||
                        app.label.contains(keyword, ignoreCase = true))
            }
            if (match != null) {
                picked.add(match.componentKey)
            }
        }

        for (app in installedApps) {
            if (picked.size >= DEFAULT_PIN_COUNT) break
            picked.add(app.componentKey)
        }

        return picked.toList()
    }

    private companion object {
        const val PREFS_NAME = "winui3ify_pinned_apps"
        const val KEY_PINNED_COMPONENTS = "pinned_components"
        const val DEFAULT_PIN_COUNT = 6
    }
}
