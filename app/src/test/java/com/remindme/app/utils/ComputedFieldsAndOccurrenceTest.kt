package com.remindme.app.utils

import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.PersonDetails
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.domain.models.TaskDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ComputedFieldsAndOccurrenceTest {

    @Test
    fun calculatesAgeAndBirthdayCountdownAcrossLeapYear() {
        val leapBirthdate = LocalDate.of(2000, 2, 29)
        val todayNonLeap = LocalDate.of(2025, 2, 27)
        assertEquals(1, ComputedFields.calculateDaysToBirthday(leapBirthdate, todayNonLeap))
        assertEquals(24, ComputedFields.calculateAge(leapBirthdate, todayNonLeap))
        assertEquals("Pisces", ComputedFields.getZodiacSign(leapBirthdate))
    }

    @Test
    fun calculatesZodiacSignsCorrectly() {
        assertEquals("Aries", ComputedFields.getZodiacSign(LocalDate.of(1995, 3, 25)))
        assertEquals("Capricorn", ComputedFields.getZodiacSign(LocalDate.of(1995, 1, 5)))
        assertEquals("Scorpio", ComputedFields.getZodiacSign(LocalDate.of(1995, 11, 2)))
    }

    @Test
    fun occurrenceCalculatorClassifiesTodayUpcomingAndMissed() {
        val today = LocalDate.of(2026, 5, 10)
        val now = LocalDateTime.of(2026, 5, 1, 9, 0)
        val overdueTask = ReminderItem(
            id = "task-1",
            userId = "user-1",
            category = CategoryType.TASK,
            name = "Pay water bill",
            createdAt = now,
            updatedAt = now,
            taskDetails = TaskDetails(dueAt = "2026-05-08T09:00:00Z")
        )
        val birthdayTomorrow = ReminderItem(
            id = "person-1",
            userId = "user-1",
            category = CategoryType.PERSON,
            name = "Jordan",
            createdAt = now,
            updatedAt = now,
            personDetails = PersonDetails(birthdate = "1998-05-11")
        )

        val occurrences = OccurrenceCalculator.generateOccurrences(
            items = listOf(overdueTask, birthdayTomorrow),
            startDate = today.minusDays(5),
            endDate = today.plusDays(10),
            today = today
        )

        val taskOcc = occurrences.first { it.item.id == "task-1" }
        val personOcc = occurrences.first { it.item.id == "person-1" }
        assertEquals(OccurrenceStatus.MISSED_PAST, taskOcc.status)
        assertEquals(OccurrenceStatus.UPCOMING, personOcc.status)
    }

    @Test
    fun dashboardRangeIncludesUpcomingDatesAcrossMonthBoundary() {
        val today = LocalDate.of(2026, 12, 28)
        val startDate = LocalDate.of(2026, 12, 1)
        val endDate = DashboardOccurrenceRange.endDate(startDate, today)
        val reportedDecemberTask = ReminderItem(
            id = "december-18-task",
            userId = "user-1",
            category = CategoryType.TASK,
            name = "December 18 reminder",
            createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            updatedAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            taskDetails = TaskDetails(dueAt = "2026-12-18T09:00:00Z")
        )
        val task = ReminderItem(
            id = "new-year-task",
            userId = "user-1",
            category = CategoryType.TASK,
            name = "January reminder",
            createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            updatedAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            taskDetails = TaskDetails(dueAt = "2027-01-03T09:00:00Z")
        )

        val occurrences = OccurrenceCalculator.generateOccurrences(
            items = listOf(reportedDecemberTask, task),
            startDate = startDate,
            endDate = endDate,
            today = today
        )

        assertEquals(LocalDate.of(2027, 1, 27), endDate)
        assertEquals(
            listOf(LocalDate.of(2026, 12, 18), LocalDate.of(2027, 1, 3)),
            occurrences.map { it.date }
        )
    }

    @Test
    fun dashboardRangeIncludesDecember18WithinTheUpcomingWeek() {
        val today = LocalDate.of(2026, 12, 11)
        val reminder = ReminderItem(
            id = "december-18-task",
            userId = "user-1",
            category = CategoryType.TASK,
            name = "December 18 reminder",
            createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            updatedAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            taskDetails = TaskDetails(dueAt = "2026-12-18T09:00:00Z")
        )

        val occurrences = OccurrenceCalculator.generateOccurrences(
            items = listOf(reminder),
            startDate = LocalDate.of(2026, 12, 1),
            endDate = DashboardOccurrenceRange.endDate(LocalDate.of(2026, 12, 1), today),
            today = today
        )

        assertTrue(occurrences.any { it.item.id == "december-18-task" && it.date == LocalDate.of(2026, 12, 18) })
    }

    @Test
    fun dashboardWeekRangeIncludesEventsBeforeTheNavigatedDay() {
        val today = LocalDate.of(2026, 12, 17)
        // The week headed by Tuesday, Dec 22 displays Sunday, Dec 20 first.
        // Starting occurrence generation on currentMonth itself used to omit
        // events on Dec 20 and 21 even though those cells were visible.
        val currentMonth = LocalDate.of(2026, 12, 22)
        val mondayReminder = ReminderItem(
            id = "visible-monday-task",
            userId = "user-1",
            category = CategoryType.TASK,
            name = "Visible Monday reminder",
            createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            updatedAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            taskDetails = TaskDetails(dueAt = "2026-12-21T09:00:00Z")
        )

        val startDate = DashboardOccurrenceRange.startDate(currentMonth, today)
        val endDate = DashboardOccurrenceRange.endDate(currentMonth, today)
        val occurrences = OccurrenceCalculator.generateOccurrences(
            items = listOf(mondayReminder),
            startDate = startDate,
            endDate = endDate,
            today = today
        )

        assertEquals(LocalDate.of(2026, 11, 29), startDate)
        assertTrue(occurrences.any { it.item.id == "visible-monday-task" && it.date == LocalDate.of(2026, 12, 21) })
    }

    @Test
    fun leapDayBirthdaysStayValidAndReturnOnLeapYears() {
        val birthday = ReminderItem(
            id = "leap-birthday",
            userId = "user-1",
            category = CategoryType.PERSON,
            name = "Leap birthday",
            createdAt = LocalDateTime.of(2020, 1, 1, 9, 0),
            updatedAt = LocalDateTime.of(2020, 1, 1, 9, 0),
            personDetails = PersonDetails(birthdate = "2000-02-29")
        )

        val occurrences = OccurrenceCalculator.generateOccurrences(
            items = listOf(birthday),
            startDate = LocalDate.of(2025, 2, 1),
            endDate = LocalDate.of(2028, 3, 1),
            today = LocalDate.of(2025, 1, 1)
        )

        assertEquals(
            listOf(
                LocalDate.of(2025, 2, 28),
                LocalDate.of(2026, 2, 28),
                LocalDate.of(2027, 2, 28),
                LocalDate.of(2028, 2, 29)
            ),
            occurrences.map { it.date }
        )
    }
}
