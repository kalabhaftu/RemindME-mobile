package com.remindme.app.utils

import java.time.LocalDate

/**
 * Covers the visible month and the date range used by the dashboard's upcoming
 * filters. The upcoming list can cross into the next month near month-end.
 */
object DashboardOccurrenceRange {
    fun endDate(currentMonth: LocalDate, today: LocalDate): LocalDate {
        val monthEnd = currentMonth.withDayOfMonth(1).plusMonths(1).minusDays(1)
        val upcomingEnd = today.plusDays(30)
        return maxOf(monthEnd, upcomingEnd)
    }
}
