package com.remindme.app.utils

import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.PersonDetails
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.domain.models.TaskDetails
import org.junit.Assert.assertEquals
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
}
