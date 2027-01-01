package com.winui3ify.launcher.data

import androidx.compose.ui.graphics.ImageBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: ImageBitmap?
) {
    val componentKey: String
        get() = "$packageName/$activityName"

    val sectionHeader: String
        get() {
            val first = label.trim().firstOrNull() ?: return "#"
            return if (first.isLetter()) first.uppercaseChar().toString() else "#"
        }
}
