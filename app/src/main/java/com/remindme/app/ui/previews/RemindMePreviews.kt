package com.remindme.app.ui.previews

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.PersonDetails
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.domain.models.SubscriptionDetails
import com.remindme.app.domain.models.TaskDetails
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.NotificationPrefsEditor
import com.remindme.app.ui.designsystem.components.RemindMeDestructiveButton
import com.remindme.app.ui.designsystem.components.RemindMeEmptyStateCompact
import com.remindme.app.ui.designsystem.components.RemindMeOfflineBanner
import com.remindme.app.ui.designsystem.components.RemindMeOutlinedButton
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTonalButton
import com.remindme.app.ui.designsystem.theme.RemindMeTheme
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.ChannelPref
import com.remindme.app.ui.preferences.ColorPalettePreset
import com.remindme.app.ui.preferences.ContentDensity
import com.remindme.app.ui.preferences.MotionPreference
import com.remindme.app.ui.preferences.ThemeMode
import com.remindme.app.ui.screens.dashboard.CalendarSection
import com.remindme.app.ui.screens.dashboard.UpcomingSection
import com.remindme.app.ui.screens.settings.AppearanceSettingsScreen
import java.time.LocalDate
import java.time.LocalDateTime

@Preview(name = "Phone Light", widthDp = 360, heightDp = 760, showBackground = true)
@Preview(
    name = "Phone Dark AMOLED",
    widthDp = 360,
    heightDp = 760,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "Large Font 200%", widthDp = 360, heightDp = 760, fontScale = 2.0f, showBackground = true)
@Preview(name = "Tablet Expanded", widthDp = 1000, heightDp = 720, showBackground = true)
annotation class RemindMeDevicePreviews

private fun sampleOccurrences(today: LocalDate): List<ReminderOccurrence> {
    val now = LocalDateTime.now()
    val personItem = ReminderItem(
        id = "p-1",
        userId = "u-1",
        category = CategoryType.PERSON,
        name = "Maya Lin",
        createdAt = now,
        updatedAt = now,
        personDetails = PersonDetails(
            birthdate = today.plusDays(2).minusYears(28).toString(),
            relationship = "friend"
        )
    )
    val subItem = ReminderItem(
        id = "s-1",
        userId = "u-1",
        category = CategoryType.SUBSCRIPTION,
        name = "Cloud Drive",
        createdAt = now,
        updatedAt = now,
        subscriptionDetails = SubscriptionDetails(
            billingAmount = 9.99,
            billingCurrency = "USD",
            renewalDate = today.plusDays(5).toString(),
            cycle = "monthly"
        )
    )
    val taskItem = ReminderItem(
        id = "t-1",
        userId = "u-1",
        category = CategoryType.TASK,
        name = "Renew Passport",
        createdAt = now,
        updatedAt = now,
        taskDetails = TaskDetails(dueAt = today.atTime(9, 0).toString())
    )
    return listOf(
        ReminderOccurrence(date = today, item = taskItem, status = OccurrenceStatus.TODAY),
        ReminderOccurrence(date = today.plusDays(2), item = personItem, status = OccurrenceStatus.UPCOMING),
        ReminderOccurrence(date = today.plusDays(5), item = subItem, status = OccurrenceStatus.UPCOMING),
        ReminderOccurrence(date = today.minusDays(1), item = taskItem, status = OccurrenceStatus.MISSED_PAST)
    )
}

@RemindMeDevicePreviews
@Composable
private fun DesignSystemShowcasePreview() {
    RemindMeTheme(
        preferences = AppearancePreferences(
            themeMode = ThemeMode.LIGHT,
            useDynamicColor = false,
            colorPalette = ColorPalettePreset.COBALT
        )
    ) {
        Surface {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpacingTokens.lg),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)
            ) {
                RemindMeOfflineBanner(visible = true)
                RemindMePrimaryButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Save Reminder")
                }
                RemindMeTonalButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Open Settings")
                }
                RemindMeOutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Sign Out")
                }
                RemindMeDestructiveButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Delete Account")
                }
                RemindMeTextField(
                    value = "Alex Rivera",
                    onValueChange = {},
                    label = "Full Name"
                )
                RemindMePickerTile(
                    label = "Timezone",
                    value = "America/New_York",
                    onClick = {},
                    leadingIcon = AppIcons.Public
                )
                RemindMeEmptyStateCompact(
                    iconRes = AppIcons.Notifications,
                    message = "All caught up"
                )
            }
        }
    }
}

@RemindMeDevicePreviews
@Composable
private fun DashboardComponentsPreview() {
    val today = LocalDate.of(2026, 5, 14)
    val occs = sampleOccurrences(today)
    RemindMeTheme(
        preferences = AppearancePreferences(
            themeMode = ThemeMode.DARK,
            useDynamicColor = false,
            colorPalette = ColorPalettePreset.OCEAN
        )
    ) {
        Surface {
            Column(
                modifier = Modifier.padding(SpacingTokens.lg),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.lg)
            ) {
                CalendarSection(
                    currentMonth = today.withDayOfMonth(1),
                    occurrences = occs,
                    selectedDate = today.plusDays(2),
                    onSelectDate = {},
                    onMonthChange = {}
                )
                UpcomingSection(
                    occurrences = occs,
                    onMarkDone = { _, _ -> },
                    onSnooze = { _, _ -> },
                    onPreview = {},
                    onEdit = {}
                )
            }
        }
    }
}

@Preview(name = "AMOLED Compact Notification Prefs", widthDp = 360, showBackground = true)
@Composable
private fun AmoledCompactNotificationPrefsPreview() {
    RemindMeTheme(
        preferences = AppearancePreferences(
            themeMode = ThemeMode.AMOLED,
            useDynamicColor = false,
            colorPalette = ColorPalettePreset.SAGE,
            contentDensity = ContentDensity.COMPACT,
            motionPreference = MotionPreference.REDUCED
        )
    ) {
        Surface {
            Column(modifier = Modifier.padding(SpacingTokens.lg)) {
                NotificationPrefsEditor(
                    matrix = mapOf(
                        "email" to ChannelPref(enabled = true, leadTime = "morning_of", offsetDays = 1),
                        "push" to ChannelPref(enabled = true, leadTime = "custom", customTime = "08:30"),
                        "telegram" to ChannelPref(enabled = false),
                        "in_app" to ChannelPref(enabled = true, leadTime = "at_time")
                    ),
                    onChanged = {},
                    targetDate = LocalDateTime.of(2026, 6, 1, 9, 0)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Preview(name = "Appearance Customizer Tablet", widthDp = 960, heightDp = 720, showBackground = true)
@Composable
private fun AppearanceSettingsTabletPreview() {
    RemindMeTheme(
        preferences = AppearancePreferences(
            themeMode = ThemeMode.LIGHT,
            useDynamicColor = false,
            colorPalette = ColorPalettePreset.VIOLET
        )
    ) {
        AppearanceSettingsScreen(onBack = {})
    }
}
