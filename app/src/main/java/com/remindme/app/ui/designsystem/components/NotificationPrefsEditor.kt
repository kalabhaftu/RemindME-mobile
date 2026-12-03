package com.remindme.app.ui.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.remindme.app.R
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.ChannelPref
import com.remindme.app.ui.preferences.NotificationPrefDefaults
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationPrefsEditor(
    matrix: Map<String, ChannelPref>,
    onChanged: (Map<String, ChannelPref>) -> Unit,
    modifier: Modifier = Modifier,
    targetDate: LocalDateTime? = null
) {
    val spacing = RemindMeThemeTokens.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
    ) {
        NotificationPrefDefaults.channels.forEach { channel ->
            val pref = matrix[channel] ?: ChannelPref()
            ChannelPreferenceCard(
                channel = channel,
                pref = pref,
                targetDate = targetDate,
                onPrefChange = { updated ->
                    onChanged(matrix.toMutableMap().apply { put(channel, updated) })
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChannelPreferenceCard(
    channel: String,
    pref: ChannelPref,
    targetDate: LocalDateTime?,
    onPrefChange: (ChannelPref) -> Unit
) {
    var showLeadSheet by remember { mutableStateOf(false) }
    var showOffsetSheet by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val channelLabel = localizedChannelLabel(channel)
    val channelIcon = channelIconRes(channel)

    RemindMeCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RemindMeSwitchRow(
                title = channelLabel,
                checked = pref.enabled,
                onCheckedChange = { enabled -> onPrefChange(pref.copy(enabled = enabled)) },
                iconRes = channelIcon
            )

            AnimatedVisibility(visible = pref.enabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = SpacingTokens.lg,
                            end = SpacingTokens.lg,
                            bottom = SpacingTokens.lg
                        ),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                    ) {
                        RemindMePickerTile(
                            label = stringResource(R.string.notif_when_label),
                            value = localizedLeadTimeShort(pref.leadTime, pref.customTime),
                            onClick = { showLeadSheet = true },
                            modifier = Modifier.weight(1f)
                        )

                        if (pref.leadTime != "at_time" && pref.leadTime != "custom") {
                            RemindMePickerTile(
                                label = stringResource(R.string.notif_advance_label),
                                value = localizedOffsetDayLabel(pref.offsetDays),
                                onClick = { showOffsetSheet = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (pref.leadTime == "custom") {
                        val formattedTime = if (pref.customTime.isNotBlank()) {
                            formatTime12h(pref.customTime)
                        } else {
                            stringResource(R.string.notif_custom_time_default)
                        }
                        RemindMePickerTile(
                            label = stringResource(R.string.notif_custom_time_label),
                            value = stringResource(R.string.notif_custom_time_value, formattedTime),
                            onClick = { showTimePicker = true },
                            leadingIcon = AppIcons.AccessTime
                        )
                    }
                }
            }
        }
    }

    if (showLeadSheet) {
        val labels = NotificationPrefDefaults.leadTimeKeys.associateWith { key ->
            localizedLeadTimeDescription(
                key = key,
                targetDate = targetDate,
                offsetDays = pref.offsetDays,
                customTime = pref.customTime
            )
        }
        PickerBottomSheet(
            title = stringResource(R.string.notif_when_dialog_title),
            items = NotificationPrefDefaults.leadTimeKeys,
            selectedItem = pref.leadTime,
            itemLabel = { key -> labels[key] ?: key },
            itemKey = { it },
            onSelect = { selected ->
                val offsetDays = if (selected == "at_time") 0 else pref.offsetDays
                onPrefChange(pref.copy(leadTime = selected, offsetDays = offsetDays))
            },
            onDismiss = { showLeadSheet = false }
        )
    }

    if (showOffsetSheet) {
        val labels = NotificationPrefDefaults.offsetDayOptions.associateWith { days ->
            localizedOffsetDayLabel(days)
        }
        PickerBottomSheet(
            title = stringResource(R.string.notif_advance_dialog_title),
            items = NotificationPrefDefaults.offsetDayOptions,
            selectedItem = pref.offsetDays,
            itemLabel = { days -> labels[days] ?: days.toString() },
            itemKey = { it },
            onSelect = { selected -> onPrefChange(pref.copy(offsetDays = selected)) },
            onDismiss = { showOffsetSheet = false }
        )
    }

    if (showTimePicker) {
        val now = LocalTime.now()
        val timePickerState = rememberTimePickerState(
            initialHour = pref.customTime.substringBefore(":").toIntOrNull() ?: now.hour,
            initialMinute = pref.customTime.substringAfter(":").toIntOrNull() ?: now.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            shape = ShapeTokens.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(text = stringResource(R.string.notif_custom_time_title)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                    onPrefChange(pref.copy(customTime = formatted))
                    showTimePicker = false
                }) {
                    Text(text = stringResource(R.string.action_done))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun localizedChannelLabel(channel: String): String = when (channel) {
    "email" -> stringResource(R.string.notif_channel_email)
    "push" -> stringResource(R.string.notif_channel_push)
    "telegram" -> stringResource(R.string.notif_channel_telegram)
    "in_app" -> stringResource(R.string.notif_channel_in_app)
    else -> channel.uppercase(Locale.ROOT)
}

@DrawableRes
private fun channelIconRes(channel: String): Int = when (channel) {
    "email" -> AppIcons.Email
    "push" -> AppIcons.Notifications
    "telegram" -> AppIcons.Send
    "in_app" -> AppIcons.Smartphone
    else -> AppIcons.Notifications
}

@Composable
private fun localizedLeadTimeShort(key: String, customTime: String): String = when (key) {
    "at_time" -> stringResource(R.string.notif_lead_at_time_short)
    "morning_of" -> stringResource(R.string.notif_lead_morning_short)
    "noon_of" -> stringResource(R.string.notif_lead_noon_short)
    "evening_of" -> stringResource(R.string.notif_lead_evening_short)
    "custom" -> if (customTime.isNotBlank()) {
        stringResource(R.string.notif_lead_custom_with_time, formatTime12h(customTime))
    } else {
        stringResource(R.string.notif_lead_custom_short)
    }
    else -> key
}

@Composable
private fun localizedOffsetDayLabel(days: Int): String = when (days) {
    0 -> stringResource(R.string.notif_offset_on_day)
    1 -> stringResource(R.string.notif_offset_1_day)
    3 -> stringResource(R.string.notif_offset_3_days)
    7 -> stringResource(R.string.notif_offset_7_days)
    14 -> stringResource(R.string.notif_offset_14_days)
    else -> stringResource(R.string.notif_offset_fallback_days, days)
}

@Composable
private fun localizedLeadTimeDescription(
    key: String,
    targetDate: LocalDateTime?,
    offsetDays: Int,
    customTime: String
): String {
    val formatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val dateText = targetDate?.minusDays(offsetDays.toLong())?.format(formatter)
    val eventDateText = targetDate?.format(formatter)

    return when (key) {
        "at_time" -> if (eventDateText != null) {
            stringResource(R.string.notif_lead_at_time_desc_date, eventDateText)
        } else {
            stringResource(R.string.notif_lead_at_time_desc)
        }
        "morning_of" -> if (dateText != null) {
            stringResource(R.string.notif_lead_morning_desc_date, dateText)
        } else {
            stringResource(R.string.notif_lead_morning_desc)
        }
        "noon_of" -> if (dateText != null) {
            stringResource(R.string.notif_lead_noon_desc_date, dateText)
        } else {
            stringResource(R.string.notif_lead_noon_desc)
        }
        "evening_of" -> if (dateText != null) {
            stringResource(R.string.notif_lead_evening_desc_date, dateText)
        } else {
            stringResource(R.string.notif_lead_evening_desc)
        }
        "custom" -> {
            val formattedTime = if (customTime.isNotBlank()) formatTime12h(customTime) else "3:00 PM"
            if (dateText != null) {
                stringResource(R.string.notif_lead_custom_desc_date, formattedTime, dateText)
            } else {
                stringResource(R.string.notif_lead_custom_desc)
            }
        }
        else -> key
    }
}

private fun formatTime12h(time: String): String {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return "9:00 AM"
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)
}
