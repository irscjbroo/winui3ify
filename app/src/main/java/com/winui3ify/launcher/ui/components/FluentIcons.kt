package com.winui3ify.launcher.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.microsoft.fluent.mobile.icons.R as FluentR
import com.winui3ify.launcher.ui.theme.FluentMotion

/**
 * Curated references to official Microsoft Fluent System Icons (MIT licensed).
 * Every icon provides both Regular (outline) and Filled variants for WinUI 3 state transitions.
 */
object FluentIcons {
    val AppsRegular = FluentR.drawable.ic_fluent_apps_24_regular
    val AppsFilled = FluentR.drawable.ic_fluent_apps_24_filled

    val SearchRegular = FluentR.drawable.ic_fluent_search_24_regular
    val SearchFilled = FluentR.drawable.ic_fluent_search_24_filled

    val OptionsRegular = FluentR.drawable.ic_fluent_options_24_regular
    val OptionsFilled = FluentR.drawable.ic_fluent_options_24_filled

    val SettingsRegular = FluentR.drawable.ic_fluent_settings_24_regular
    val SettingsFilled = FluentR.drawable.ic_fluent_settings_24_filled

    val AlertRegular = FluentR.drawable.ic_fluent_alert_24_regular
    val AlertFilled = FluentR.drawable.ic_fluent_alert_24_filled
    val AlertOffRegular = FluentR.drawable.ic_fluent_alert_off_24_regular

    val WifiRegular = FluentR.drawable.ic_fluent_wifi_1_24_regular
    val WifiFilled = FluentR.drawable.ic_fluent_wifi_1_24_filled
    val WifiOffRegular = FluentR.drawable.ic_fluent_wifi_off_24_regular

    val BluetoothRegular = FluentR.drawable.ic_fluent_bluetooth_24_regular
    val BluetoothFilled = FluentR.drawable.ic_fluent_bluetooth_24_filled
    val BluetoothDisabledRegular = FluentR.drawable.ic_fluent_bluetooth_disabled_24_regular

    val MoonRegular = FluentR.drawable.ic_fluent_weather_moon_24_regular
    val MoonFilled = FluentR.drawable.ic_fluent_weather_moon_24_filled
    val SunnyRegular = FluentR.drawable.ic_fluent_weather_sunny_24_regular
    val SunnyFilled = FluentR.drawable.ic_fluent_weather_sunny_24_filled

    val BatteryChargeRegular = FluentR.drawable.ic_fluent_battery_charge_24_regular
    val BatteryChargeFilled = FluentR.drawable.ic_fluent_battery_charge_24_filled
    val BatteryFullRegular = FluentR.drawable.ic_fluent_battery_10_24_regular
    val BatteryFullFilled = FluentR.drawable.ic_fluent_battery_10_24_filled
    val BatteryMidRegular = FluentR.drawable.ic_fluent_battery_5_24_regular
    val BatteryWarningRegular = FluentR.drawable.ic_fluent_battery_warning_24_regular
    val BatteryWarningFilled = FluentR.drawable.ic_fluent_battery_warning_24_filled

    val CpuRegular = FluentR.drawable.ic_fluent_developer_board_24_regular
    val CpuFilled = FluentR.drawable.ic_fluent_developer_board_24_filled

    val ShieldRegular = FluentR.drawable.ic_fluent_shield_24_regular
    val ShieldFilled = FluentR.drawable.ic_fluent_shield_24_filled
    val ShieldCheckRegular = FluentR.drawable.ic_fluent_shield_checkmark_24_regular
    val ShieldCheckFilled = FluentR.drawable.ic_fluent_shield_checkmark_24_filled
    val ShieldErrorRegular = FluentR.drawable.ic_fluent_shield_error_24_regular
    val ShieldErrorFilled = FluentR.drawable.ic_fluent_shield_error_24_filled

    val PinRegular = FluentR.drawable.ic_fluent_pin_24_regular
    val PinFilled = FluentR.drawable.ic_fluent_pin_24_filled
    val PinOffRegular = FluentR.drawable.ic_fluent_pin_off_24_regular

    val ResizeRegular = FluentR.drawable.ic_fluent_resize_large_24_regular
    val ArrowLeftRegular = FluentR.drawable.ic_fluent_arrow_left_24_regular
    val ArrowRightRegular = FluentR.drawable.ic_fluent_arrow_right_24_regular
    val ArrowUpRegular = FluentR.drawable.ic_fluent_arrow_up_24_regular
    val ArrowDownRegular = FluentR.drawable.ic_fluent_arrow_down_24_regular
    val RefreshRegular = FluentR.drawable.ic_fluent_arrow_clockwise_24_regular
    val DismissRegular = FluentR.drawable.ic_fluent_dismiss_24_regular
    val CheckmarkRegular = FluentR.drawable.ic_fluent_checkmark_24_regular
    val ErrorCircleRegular = FluentR.drawable.ic_fluent_error_circle_24_regular

    val PlayRegular = FluentR.drawable.ic_fluent_play_24_regular
    val PlayFilled = FluentR.drawable.ic_fluent_play_24_filled
    val PauseRegular = FluentR.drawable.ic_fluent_pause_24_regular
    val PauseFilled = FluentR.drawable.ic_fluent_pause_24_filled
    val PreviousRegular = FluentR.drawable.ic_fluent_previous_24_regular
    val PreviousFilled = FluentR.drawable.ic_fluent_previous_24_filled
    val NextRegular = FluentR.drawable.ic_fluent_next_24_regular
    val NextFilled = FluentR.drawable.ic_fluent_next_24_filled
    val MusicRegular = FluentR.drawable.ic_fluent_music_note_2_24_regular
    val MusicFilled = FluentR.drawable.ic_fluent_music_note_2_24_filled
    val SpeakerRegular = FluentR.drawable.ic_fluent_speaker_2_24_regular
    val SpeakerFilled = FluentR.drawable.ic_fluent_speaker_2_24_filled
    val SpeakerOffRegular = FluentR.drawable.ic_fluent_speaker_off_24_regular
    val SpeakerOffFilled = FluentR.drawable.ic_fluent_speaker_off_24_filled
    val BrightnessRegular = FluentR.drawable.ic_fluent_brightness_high_24_regular
    val BrightnessFilled = FluentR.drawable.ic_fluent_brightness_high_24_filled

    val FontRegular = FluentR.drawable.ic_fluent_text_font_24_regular
    val FontFilled = FluentR.drawable.ic_fluent_text_font_24_filled
    val SparkleRegular = FluentR.drawable.ic_fluent_sparkle_24_regular
    val SparkleFilled = FluentR.drawable.ic_fluent_sparkle_24_filled
    val DeleteRegular = FluentR.drawable.ic_fluent_delete_24_regular
    val FolderOpenRegular = FluentR.drawable.ic_fluent_folder_open_24_regular
}

@Composable
fun FluentIcon(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Icon(
        painter = painterResource(id = iconRes),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

/**
 * Microsoft Fluent 2 stateful icon: renders Regular (outline) when inactive and smoothly
 * crossfades to Filled when active/enabled.
 */
@Composable
fun FluentStatefulIcon(
    @DrawableRes regularRes: Int,
    @DrawableRes filledRes: Int,
    isActive: Boolean,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Crossfade(
        targetState = isActive,
        animationSpec = tween(
            durationMillis = FluentMotion.ICON_STATE_DURATION_MS,
            easing = FluentMotion.StandardEasing
        ),
        label = "fluentStatefulIcon"
    ) { active ->
        Icon(
            painter = painterResource(id = if (active) filledRes else regularRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(size)
        )
    }
}
