package com.remindme.app.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.PersonDetails
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.domain.models.TaskDetails
import com.remindme.app.ui.designsystem.theme.RemindMeTheme
import com.remindme.app.ui.screens.dashboard.CalendarSection
import com.remindme.app.ui.screens.dashboard.UpcomingSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/** Compose UI tests covering rewritten Calendar and Upcoming dashboard components. */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun calendarSection_switchesModesAndMeetsTouchTargets() {
        val today = LocalDate.of(2026, 5, 14)
        var selectedDate: LocalDate? = null

        composeTestRule.setContent {
            RemindMeTheme {
                CalendarSection(
                    currentMonth = today.withDayOfMonth(1),
                    occurrences = emptyList(),
                    selectedDate = selectedDate,
                    onSelectDate = { selectedDate = it },
                    onMonthChange = {}
                )
            }
        }

        val prevCd = composeTestRule.activity.getString(R.string.calendar_prev)
        val nextCd = composeTestRule.activity.getString(R.string.calendar_next)
        composeTestRule.onNodeWithContentDescription(prevCd)
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithContentDescription(nextCd)
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.calendar_view_agenda))
            .performClick()
        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.calendar_no_events_agenda))
            .assertIsDisplayed()
    }

    @Test
    fun upcomingSection_filtersAndTriggersTaskActions() {
        val today = LocalDate.now()
        val now = LocalDateTime.now()
        var markedDoneId: String? = null
        var snoozedId: String? = null

        val taskItem = ReminderItem(
            id = "task-today",
            userId = "u1",
            category = CategoryType.TASK,
            name = "Submit taxes",
            createdAt = now,
            updatedAt = now,
            taskDetails = TaskDetails(dueAt = today.atTime(9, 0).toString())
        )
        val nextWeekPerson = ReminderItem(
            id = "person-later",
            userId = "u1",
            category = CategoryType.PERSON,
            name = "Elena",
            createdAt = now,
            updatedAt = now,
            personDetails = PersonDetails(birthdate = today.plusDays(12).minusYears(30).toString())
        )
        val occs = listOf(
            ReminderOccurrence(today, taskItem, OccurrenceStatus.TODAY),
            ReminderOccurrence(today.plusDays(12), nextWeekPerson, OccurrenceStatus.UPCOMING)
        )

        composeTestRule.setContent {
            RemindMeTheme {
                UpcomingSection(
                    occurrences = occs,
                    onMarkDone = { id, _ -> markedDoneId = id },
                    onSnooze = { id, _ -> snoozedId = id },
                    onPreview = {},
                    onEdit = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Submit taxes").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(composeTestRule.activity.getString(R.string.action_mark_done))
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertEquals("task-today", markedDoneId)

        composeTestRule.onNodeWithContentDescription(composeTestRule.activity.getString(R.string.action_snooze))
            .performClick()
        assertEquals("task-today", snoozedId)

        composeTestRule.onNodeWithText(composeTestRule.activity.getString(R.string.upcoming_filter_month))
            .performClick()
        composeTestRule.onNodeWithText("Elena").assertIsDisplayed()
        assertTrue(markedDoneId != null)
    }
}
