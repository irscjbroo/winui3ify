package com.winui3ify.launcher.data

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light");

    companion object {
        fun fromNameOrDefault(name: String?): AppThemeMode {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SYSTEM
        }
    }
}

data class FluentSettingsState(
    val transparencyEnabled: Boolean = true,
    val liveTileRadiusDp: Float = DEFAULT_LIVE_TILE_RADIUS_DP,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val customFontName: String? = null,
    val customFontPath: String? = null
) {
    companion object {
        const val DEFAULT_LIVE_TILE_RADIUS_DP = 6f
        const val MIN_LIVE_TILE_RADIUS_DP = 0f
        const val MAX_LIVE_TILE_RADIUS_DP = 16f
    }
}

class FluentPreferencesStore(private val context: Context) {

    private val customFontFile: File
        get() = File(context.filesDir, CUSTOM_FONT_FILENAME)

    private fun unlockedPrefs(): android.content.SharedPreferences? {
        if (!com.winui3ify.launcher.xposed.XposedConfig.isUserUnlocked(context)) return null
        return runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }.getOrNull()
    }

    fun load(): FluentSettingsState {
        val prefs = unlockedPrefs() ?: return FluentSettingsState()
        val transparency = prefs.getBoolean(KEY_TRANSPARENCY, true)
        val radius = prefs.getFloat(
            KEY_TILE_RADIUS_DP,
            FluentSettingsState.DEFAULT_LIVE_TILE_RADIUS_DP
        ).coerceIn(
            FluentSettingsState.MIN_LIVE_TILE_RADIUS_DP,
            FluentSettingsState.MAX_LIVE_TILE_RADIUS_DP
        )
        val themeMode = AppThemeMode.fromNameOrDefault(prefs.getString(KEY_THEME_MODE, null))

        val savedFontName = prefs.getString(KEY_CUSTOM_FONT_NAME, null)
        val fontFile = customFontFile
        val hasValidFont = savedFontName != null && fontFile.exists() && fontFile.length() > 0L

        return FluentSettingsState(
            transparencyEnabled = transparency,
            liveTileRadiusDp = radius,
            themeMode = themeMode,
            customFontName = if (hasValidFont) savedFontName else null,
            customFontPath = if (hasValidFont) fontFile.absolutePath else null
        )
    }

    fun setTransparencyEnabled(enabled: Boolean): FluentSettingsState {
        unlockedPrefs()?.edit()?.putBoolean(KEY_TRANSPARENCY, enabled)?.apply()
        return load()
    }

    fun setLiveTileRadiusDp(radiusDp: Float): FluentSettingsState {
        val clamped = radiusDp.coerceIn(
            FluentSettingsState.MIN_LIVE_TILE_RADIUS_DP,
            FluentSettingsState.MAX_LIVE_TILE_RADIUS_DP
        )
        unlockedPrefs()?.edit()?.putFloat(KEY_TILE_RADIUS_DP, clamped)?.apply()
        return load()
    }

    fun setThemeMode(mode: AppThemeMode): FluentSettingsState {
        unlockedPrefs()?.edit()?.putString(KEY_THEME_MODE, mode.name)?.apply()
        return load()
    }

    suspend fun importCustomFont(uri: Uri): Result<FluentSettingsState> = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "font_candidate.ttf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to read selected font file")

            val parsed = runCatching { Typeface.createFromFile(tempFile) }.getOrNull()
            if (parsed == null || parsed == Typeface.DEFAULT) {
                tempFile.delete()
                error("Selected file is not a valid TrueType (.ttf) font")
            }

            tempFile.copyTo(customFontFile, overwrite = true)
            tempFile.delete()

            val displayName = resolveDisplayName(uri) ?: "Custom Font.ttf"
            unlockedPrefs()?.edit()?.putString(KEY_CUSTOM_FONT_NAME, displayName)?.apply()
            load()
        }
    }

    fun clearCustomFont(): FluentSettingsState {
        runCatching { customFontFile.delete() }
        unlockedPrefs()?.edit()?.remove(KEY_CUSTOM_FONT_NAME)?.apply()
        return load()
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
    }

    private companion object {
        const val PREFS_NAME = "winui3ify_fluent_settings"
        const val KEY_TRANSPARENCY = "transparency_effects"
        const val KEY_TILE_RADIUS_DP = "live_tile_radius_dp"
        const val KEY_THEME_MODE = "app_theme_mode"
        const val KEY_CUSTOM_FONT_NAME = "custom_font_name"
        const val CUSTOM_FONT_FILENAME = "custom_ui_font.ttf"
    }
}
