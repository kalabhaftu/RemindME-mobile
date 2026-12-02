package com.remindme.app.ui.preferences

import androidx.compose.runtime.Immutable

@Immutable
data class ChannelPref(
    val enabled: Boolean = true,
    val leadTime: String = "morning_of",
    val customTime: String = "",
    val offsetDays: Int = 0
)

object NotificationPrefDefaults {
    val channels = listOf("email", "push", "telegram", "in_app")
    val leadTimeKeys = listOf("at_time", "morning_of", "noon_of", "evening_of", "custom")
    val offsetDayOptions = listOf(0, 1, 3, 7, 14)
}
