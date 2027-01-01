package com.winui3ify.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.data.AppInfo
import com.winui3ify.launcher.ui.theme.LocalFluentPalette

/**
 * Windows 11-inspired 4-pane Fluent Start button logo.
 */
@Composable
fun Windows11StartIcon(
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    isActive: Boolean = false
) {
    val topLeftColor = if (isActive) Color(0xFF7AD7FF) else Color(0xFF60CDFF)
    val topRightColor = if (isActive) Color(0xFF5DCBFF) else Color(0xFF45BDFB)
    val bottomLeftColor = if (isActive) Color(0xFF3CB7F7) else Color(0xFF289CE8)
    val bottomRightColor = if (isActive) Color(0xFF219BE8) else Color(0xFF147FD0)

    Canvas(modifier = modifier.size(size)) {
        val gap = this.size.width * 0.085f
        val paneWidth = (this.size.width - gap) / 2f
        val paneHeight = (this.size.height - gap) / 2f
        val corner = CornerRadius(this.size.width * 0.09f, this.size.width * 0.09f)

        drawRoundRect(
            brush = Brush.linearGradient(listOf(topLeftColor, topRightColor)),
            topLeft = Offset(0f, 0f),
            size = Size(paneWidth, paneHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(topRightColor, bottomLeftColor)),
            topLeft = Offset(paneWidth + gap, 0f),
            size = Size(paneWidth, paneHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(bottomLeftColor, bottomRightColor)),
            topLeft = Offset(0f, paneHeight + gap),
            size = Size(paneWidth, paneHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            brush = Brush.linearGradient(listOf(bottomRightColor, Color(0xFF0E68B8))),
            topLeft = Offset(paneWidth + gap, paneHeight + gap),
            size = Size(paneWidth, paneHeight),
            cornerRadius = corner
        )
    }
}

@Composable
fun AppIconImage(
    app: AppInfo,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val palette = LocalFluentPalette.current
    val shape = RoundedCornerShape(size * 0.22f)

    if (app.icon != null) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(shape)
                .background(palette.accentSubtle)
        ) {
            Text(
                text = app.sectionHeader,
                style = MaterialTheme.typography.titleSmall,
                color = palette.accent
            )
        }
    }
}
