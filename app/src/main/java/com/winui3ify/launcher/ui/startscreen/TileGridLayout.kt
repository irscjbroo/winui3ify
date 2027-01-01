package com.winui3ify.launcher.ui.startscreen

import com.winui3ify.launcher.data.PinnedTile
import com.winui3ify.launcher.data.TileSize

sealed interface StartTileItem {
    val key: String
    val colSpan: Int
    val rowSpan: Int

    data object ClockTelemetryHero : StartTileItem {
        override val key: String = "hero_clock_telemetry"
        override val colSpan: Int = TileSize.WIDE.colSpan
        override val rowSpan: Int = TileSize.WIDE.rowSpan
    }

    data object RootQuickHero : StartTileItem {
        override val key: String = "hero_root_quick"
        override val colSpan: Int = TileSize.MEDIUM.colSpan
        override val rowSpan: Int = TileSize.MEDIUM.rowSpan
    }

    data class AppLiveTile(val pinnedTile: PinnedTile) : StartTileItem {
        override val key: String = pinnedTile.app.componentKey
        override val colSpan: Int = pinnedTile.size.colSpan
        override val rowSpan: Int = pinnedTile.size.rowSpan
    }
}

data class PlacedStartTile(
    val item: StartTileItem,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val rowSpan: Int
)

data class PackedTileGrid(
    val placements: List<PlacedStartTile>,
    val totalRows: Int
)

/**
 * Deterministic Windows Phone 8.1 6-column Start Screen bin-packer.
 *
 * Packs Small (1x1), Medium (2x2), and Wide (4x2) tiles tightly into a 6-unit grid
 * matching WP 8.1's "Show more tiles" Start Screen mosaic without overlaps or clipped rows.
 */
fun packStartTiles(
    items: List<StartTileItem>,
    columns: Int = 6
): PackedTileGrid {
    val occupancy = ArrayList<BooleanArray>()

    fun ensureRow(row: Int) {
        while (occupancy.size <= row) {
            occupancy.add(BooleanArray(columns))
        }
    }

    fun canPlace(col: Int, row: Int, colSpan: Int, rowSpan: Int): Boolean {
        if (col + colSpan > columns) return false
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                if (occupancy[r][c]) return false
            }
        }
        return true
    }

    fun markOccupied(col: Int, row: Int, colSpan: Int, rowSpan: Int) {
        for (r in row until row + rowSpan) {
            ensureRow(r)
            for (c in col until col + colSpan) {
                occupancy[r][c] = true
            }
        }
    }

    val placements = ArrayList<PlacedStartTile>(items.size)
    var maxRow = 0

    for (item in items) {
        val spanC = item.colSpan.coerceAtMost(columns)
        val spanR = item.rowSpan.coerceAtLeast(1)
        var placed = false
        var row = 0

        while (!placed) {
            ensureRow(row)
            for (col in 0..(columns - spanC)) {
                if (canPlace(col, row, spanC, spanR)) {
                    markOccupied(col, row, spanC, spanR)
                    placements.add(
                        PlacedStartTile(
                            item = item,
                            col = col,
                            row = row,
                            colSpan = spanC,
                            rowSpan = spanR
                        )
                    )
                    if (row + spanR > maxRow) {
                        maxRow = row + spanR
                    }
                    placed = true
                    break
                }
            }
            if (!placed) row++
        }
    }

    return PackedTileGrid(placements = placements, totalRows = maxRow)
}
