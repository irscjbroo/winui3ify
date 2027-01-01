package com.winui3ify.launcher.data

import android.content.Context

enum class TileSize(val colSpan: Int, val rowSpan: Int, val label: String) {
    SMALL(1, 1, "Small"),
    MEDIUM(2, 2, "Medium"),
    WIDE(4, 2, "Wide");

    fun next(): TileSize = when (this) {
        SMALL -> MEDIUM
        MEDIUM -> WIDE
        WIDE -> SMALL
    }

    companion object {
        fun fromNameOrDefault(name: String?): TileSize {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}

data class PinnedTileConfig(
    val componentKey: String,
    val size: TileSize = TileSize.MEDIUM
)

data class PinnedTile(
    val app: AppInfo,
    val size: TileSize = TileSize.MEDIUM
)

class PinnedAppsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun resolvePinnedTiles(installedApps: List<AppInfo>): List<PinnedTileConfig> {
        val installedByKey = installedApps.associateBy { it.componentKey }
        if (!prefs.contains(KEY_PINNED_TILES) && !prefs.contains(LEGACY_KEY_PINNED_COMPONENTS)) {
            val defaults = pickSmartDefaultTiles(installedApps)
            savePinnedTiles(defaults)
            return defaults
        }

        val raw = prefs.getString(KEY_PINNED_TILES, null)
            ?: prefs.getString(LEGACY_KEY_PINNED_COMPONENTS, "").orEmpty()

        val parsed = raw
            .split('\n')
            .mapNotNull { line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@mapNotNull null
                val parts = trimmed.split('|')
                val key = parts[0].trim()
                if (key !in installedByKey) return@mapNotNull null
                val size = TileSize.fromNameOrDefault(parts.getOrNull(1))
                PinnedTileConfig(componentKey = key, size = size)
            }
            .distinctBy { it.componentKey }

        if (!prefs.contains(KEY_PINNED_TILES) && parsed.isNotEmpty()) {
            savePinnedTiles(parsed)
        }

        return parsed
    }

    fun togglePin(
        componentKey: String,
        currentConfigs: List<PinnedTileConfig>
    ): List<PinnedTileConfig> {
        val exists = currentConfigs.any { it.componentKey == componentKey }
        val updated = if (exists) {
            currentConfigs.filterNot { it.componentKey == componentKey }
        } else {
            currentConfigs + PinnedTileConfig(componentKey = componentKey, size = TileSize.MEDIUM)
        }
        savePinnedTiles(updated)
        return updated
    }

    fun cycleTileSize(
        componentKey: String,
        currentConfigs: List<PinnedTileConfig>
    ): List<PinnedTileConfig> {
        val updated = currentConfigs.map { config ->
            if (config.componentKey == componentKey) {
                config.copy(size = config.size.next())
            } else {
                config
            }
        }
        savePinnedTiles(updated)
        return updated
    }

    fun moveTile(
        componentKey: String,
        delta: Int,
        currentConfigs: List<PinnedTileConfig>
    ): List<PinnedTileConfig> {
        val index = currentConfigs.indexOfFirst { it.componentKey == componentKey }
        if (index < 0) return currentConfigs
        val targetIndex = (index + delta).coerceIn(0, currentConfigs.lastIndex)
        if (targetIndex == index) return currentConfigs

        val mutable = currentConfigs.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(targetIndex, item)
        savePinnedTiles(mutable)
        return mutable
    }

    private fun savePinnedTiles(configs: List<PinnedTileConfig>) {
        val serialized = configs.joinToString("\n") { "${it.componentKey}|${it.size.name}" }
        prefs.edit()
            .putString(KEY_PINNED_TILES, serialized)
            .apply()
    }

    private fun pickSmartDefaultTiles(installedApps: List<AppInfo>): List<PinnedTileConfig> {
        val preferredKeywords = listOf(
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
            "settings",
            "files",
            "documentsui",
            "gallery",
            "photos",
            "termux",
            "fdroid",
            "music",
            "clock",
            "calendar"
        )

        val pickedKeys = LinkedHashSet<String>()
        for (keyword in preferredKeywords) {
            if (pickedKeys.size >= DEFAULT_TILE_COUNT) break
            val match = installedApps.firstOrNull { app ->
                app.componentKey !in pickedKeys &&
                    (app.packageName.contains(keyword, ignoreCase = true) ||
                        app.label.contains(keyword, ignoreCase = true))
            }
            if (match != null) {
                pickedKeys.add(match.componentKey)
            }
        }

        for (app in installedApps) {
            if (pickedKeys.size >= DEFAULT_TILE_COUNT) break
            pickedKeys.add(app.componentKey)
        }

        // Authentic WP 8.1 6-column mosaic rhythm:
        // Row A: Wide (4x2) + Medium (2x2)
        // Row B: Medium (2x2) + Medium (2x2) + 4 Small (1x1) packed into a 2x2 block
        val sizePattern = listOf(
            TileSize.WIDE,
            TileSize.MEDIUM,
            TileSize.MEDIUM,
            TileSize.MEDIUM,
            TileSize.SMALL,
            TileSize.SMALL,
            TileSize.SMALL,
            TileSize.SMALL,
            TileSize.MEDIUM,
            TileSize.WIDE
        )

        return pickedKeys.toList().mapIndexed { idx, key ->
            PinnedTileConfig(
                componentKey = key,
                size = sizePattern.getOrElse(idx) { TileSize.MEDIUM }
            )
        }
    }

    private companion object {
        const val PREFS_NAME = "winui3ify_pinned_apps"
        const val KEY_PINNED_TILES = "pinned_tiles_v2"
        const val LEGACY_KEY_PINNED_COMPONENTS = "pinned_components"
        const val DEFAULT_TILE_COUNT = 10
    }
}
