package com.remindme.app.utils

import java.time.LocalDate

/**
 * Covers the visible month and the date range used by the dashboard's upcoming
 * filters. The upcoming list can cross into the next month near month-end.
 */
object DashboardOccurrenceRange {
    /**
     * Calendar navigation can leave [currentMonth] on any day while showing a
     * week. Start at the first visible cell of the month grid so earlier days
     * in that displayed week still have their occurrences available.
     * Keep today's upcoming range available even when the user browses another
     * month, since the dashboard's Upcoming section uses the same occurrence
     * list as the calendar.
     */
    fun startDate(currentMonth: LocalDate, today: LocalDate): LocalDate {
        val firstOfMonth = currentMonth.withDayOfMonth(1)
        val sundayOffset = firstOfMonth.dayOfWeek.value % 7
        val firstVisibleDay = firstOfMonth.minusDays(sundayOffset.toLong())
        return minOf(firstVisibleDay, today)
    }

    fun endDate(currentMonth: LocalDate, today: LocalDate): LocalDate {
        val firstOfMonth = currentMonth.withDayOfMonth(1)
        val sundayOffset = firstOfMonth.dayOfWeek.value % 7
        val daysInMonth = currentMonth.lengthOfMonth()
        val rowsCount = ((daysInMonth + sundayOffset + 6) / 7).coerceAtLeast(4)
        val firstVisibleDay = firstOfMonth.minusDays(sundayOffset.toLong())
        val lastVisibleDay = firstVisibleDay.plusDays((rowsCount * 7 - 1).toLong())
        val upcomingEnd = today.plusDays(30)
        return maxOf(lastVisibleDay, upcomingEnd)
    }
}
