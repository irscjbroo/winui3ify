package com.winui3ify.launcher.ui.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.winui3ify.launcher.ui.components.AcrylicSurface
import com.winui3ify.launcher.ui.components.FluentIcon
import com.winui3ify.launcher.ui.components.FluentIcons
import com.winui3ify.launcher.ui.components.fluentElevationBorder
import com.winui3ify.launcher.ui.components.fluentStylusHover
import com.winui3ify.launcher.ui.components.rememberFluentHaptics
import com.winui3ify.launcher.ui.theme.FluentShapes
import com.winui3ify.launcher.ui.theme.LocalFluentPalette
import com.winui3ify.launcher.ui.theme.fluentFlyoutEnter
import com.winui3ify.launcher.ui.theme.fluentFlyoutExit
import com.winui3ify.launcher.ui.theme.tabularNums
import com.winui3ify.launcher.viewmodel.LauncherNotification

@Composable
fun NotificationCenterFlyout(
    visible: Boolean,
    notifications: List<LauncherNotification>,
    onDismissItem: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fluentFlyoutEnter(14.dp),
        exit = fluentFlyoutExit(10.dp),
        modifier = modifier
    ) {
        NotificationCenterCard(
            notifications = notifications,
            onDismissItem = onDismissItem,
            onClearAll = onClearAll
        )
    }
}

@Composable
private fun NotificationCenterCard(
    notifications: List<LauncherNotification>,
    onDismissItem: (String) -> Unit,
    onClearAll: () -> Unit
) {
    val palette = LocalFluentPalette.current
    val haptics = rememberFluentHaptics()
    val hairlineDp = with(LocalDensity.current) { 1f.toDp() }

    AcrylicSurface(
        shape = FluentShapes.Flyout,
        tintColor = palette.flyoutTint,
        blurRadius = 28.dp,
        elevationShadow = 6.dp,
        modifier = Modifier
            .widthIn(min = 296.dp, max = 380.dp)
            .fillMaxWidth(0.94f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FluentIcon(
                        iconRes = if (notifications.isNotEmpty()) {
                            FluentIcons.AlertFilled
                        } else {
                            FluentIcons.AlertRegular
                        },
                        contentDescription = null,
                        tint = palette.accent,
                        size = 18.dp
                    )
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }

                if (notifications.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(FluentShapes.Control)
                            .background(palette.cardFill)
                            .fluentElevationBorder(FluentShapes.Control, palette.isDark)
                            .fluentStylusHover(FluentShapes.Control)
                            .clickable {
                                haptics.contextClick()
                                onClearAll()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        FluentIcon(
                            iconRes = FluentIcons.DeleteRegular,
                            contentDescription = "Clear all",
                            tint = palette.textSecondary,
                            size = 13.dp
                        )
                        Text(
                            text = "Clear all",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            HorizontalDivider(thickness = hairlineDp, color = palette.divider)

            if (notifications.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 16.dp)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.AlertOffRegular,
                        contentDescription = null,
                        tint = palette.textTertiary,
                        size = 24.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No new notifications",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    for (item in notifications) {
                        NotificationItemCard(
                            item = item,
                            onDismiss = {
                                haptics.tick()
                                onDismissItem(item.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    item: LauncherNotification,
    onDismiss: () -> Unit
) {
    val palette = LocalFluentPalette.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FluentShapes.Control)
            .background(palette.cardFill)
            .fluentElevationBorder(
                shape = FluentShapes.Control,
                isDarkTheme = palette.isDark,
                accentHighlight = if (item.isAccent) palette.accent else null
            )
            .fluentStylusHover(FluentShapes.Control)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = item.appTitle,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.timestampLabel,
                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                    color = palette.textTertiary
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(FluentShapes.Control)
                        .fluentStylusHover(FluentShapes.Control)
                        .clickable(onClick = onDismiss)
                ) {
                    FluentIcon(
                        iconRes = FluentIcons.DismissRegular,
                        contentDescription = "Dismiss notification",
                        tint = palette.textTertiary,
                        size = 12.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.body,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
