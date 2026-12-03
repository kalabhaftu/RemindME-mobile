package com.remindme.app.ui.screens.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.graphics.toColorInt
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedCategoryLabel
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeEmptyStateCompact
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeSegmentedButtonGroup
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class CalendarViewMode { MONTH, WEEK, AGENDA }

@Composable
fun CalendarSection(
    currentMonth: LocalDate,
    occurrences: List<ReminderOccurrence>,
    selectedDate: LocalDate?,
    onSelectDate: (LocalDate) -> Unit,
    onMonthChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by rememberSaveable { mutableStateOf(CalendarViewMode.MONTH) }
    val motion = RemindMeThemeTokens.motion
    val spacing = RemindMeThemeTokens.spacing

    val occurrencesByDate = remember(occurrences) {
        occurrences.groupBy { it.date }
    }

    val weekFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }
    val weekYearFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }

    val headerLabel = remember(viewMode, currentMonth) {
        if (viewMode == CalendarViewMode.WEEK) {
            val ws = currentMonth.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
            val we = ws.plusDays(6)
            "${ws.format(weekFormatter)} – ${we.format(weekYearFormatter)}"
        } else {
            currentMonth.format(monthFormatter)
        }
    }

    val monthLabel = stringResource(R.string.calendar_view_month)
    val weekLabel = stringResource(R.string.calendar_view_week)
    val agendaLabel = stringResource(R.string.calendar_view_agenda)

    RemindMeCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = headerLabel,
                    style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                RemindMeIconButton(
                    onClick = {
                        val next = if (viewMode == CalendarViewMode.WEEK) {
                            currentMonth.minusWeeks(1)
                        } else {
                            currentMonth.minusMonths(1)
                        }
                        onMonthChange(next)
                    },
                    iconRes = AppIcons.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.calendar_prev)
                )
                RemindMeIconButton(
                    onClick = {
                        val next = if (viewMode == CalendarViewMode.WEEK) {
                            currentMonth.plusWeeks(1)
                        } else {
                            currentMonth.plusMonths(1)
                        }
                        onMonthChange(next)
                    },
                    iconRes = AppIcons.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.calendar_next)
                )
            }

            Spacer(modifier = Modifier.height(SpacingTokens.sm))

            RemindMeSegmentedButtonGroup(
                options = CalendarViewMode.entries,
                selectedOption = viewMode,
                labelProvider = { mode ->
                    when (mode) {
                        CalendarViewMode.MONTH -> monthLabel
                        CalendarViewMode.WEEK -> weekLabel
                        CalendarViewMode.AGENDA -> agendaLabel
                    }
                },
                onSelect = { viewMode = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(SpacingTokens.lg))

            AnimatedContent(
                targetState = viewMode,
                transitionSpec = { motion.tabEnter() togetherWith motion.tabExit() },
                label = "calendar_view_mode"
            ) { mode ->
                when (mode) {
                    CalendarViewMode.MONTH -> MonthCalendarGrid(
                        currentMonth = currentMonth,
                        occurrencesByDate = occurrencesByDate,
                        selectedDate = selectedDate,
                        onSelectDate = onSelectDate
                    )
                    CalendarViewMode.WEEK -> WeekCalendarStrip(
                        currentMonth = currentMonth,
                        occurrencesByDate = occurrencesByDate,
                        selectedDate = selectedDate,
                        onSelectDate = onSelectDate
                    )
                    CalendarViewMode.AGENDA -> AgendaListView(
                        occurrencesByDate = occurrencesByDate,
                        onSelectDate = onSelectDate
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthCalendarGrid(
    currentMonth: LocalDate,
    occurrencesByDate: Map<LocalDate, List<ReminderOccurrence>>,
    selectedDate: LocalDate?,
    onSelectDate: (LocalDate) -> Unit
) {
    val yearMonth = YearMonth.from(currentMonth)
    val startOfMonth = currentMonth.withDayOfMonth(1)
    val startDayOfWeek = startOfMonth.dayOfWeek.value % 7 // Sunday = 0
    val daysInMonth = yearMonth.lengthOfMonth()
    val rowsCount = ((daysInMonth + startDayOfWeek + 6) / 7).coerceAtLeast(4)
    val totalCells = rowsCount * 7
    val days = remember(currentMonth, totalCells) {
        (0 until totalCells).map { offset ->
            startOfMonth.minusDays(startDayOfWeek.toLong()).plusDays(offset.toLong())
        }
    }
    val weekDays = remember {
        val locale = Locale.getDefault()
        listOf(
            DayOfWeek.SUNDAY,
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY
        ).map { it.getDisplayName(TextStyle.SHORT, locale) }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekDays.forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(SpacingTokens.xs))

        days.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
            ) {
                week.forEach { day ->
                    DayCell(
                        day = day,
                        isCurrentMonth = day.month == currentMonth.month,
                        occurrences = occurrencesByDate[day].orEmpty(),
                        isSelected = day == selectedDate,
                        showWeekday = false,
                        onClick = { onSelectDate(day) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeekCalendarStrip(
    currentMonth: LocalDate,
    occurrencesByDate: Map<LocalDate, List<ReminderOccurrence>>,
    selectedDate: LocalDate?,
    onSelectDate: (LocalDate) -> Unit
) {
    val weekStart = currentMonth.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    val days = remember(weekStart) {
        (0..6).map { weekStart.plusDays(it.toLong()) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
    ) {
        days.forEach { day ->
            DayCell(
                day = day,
                isCurrentMonth = true,
                occurrences = occurrencesByDate[day].orEmpty(),
                isSelected = day == selectedDate,
                showWeekday = true,
                onClick = { onSelectDate(day) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AgendaListView(
    occurrencesByDate: Map<LocalDate, List<ReminderOccurrence>>,
    onSelectDate: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }
    val dayFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }
    val daysWithOccurrences = remember(today, occurrencesByDate) {
        (0..13)
            .map { today.plusDays(it.toLong()) }
            .associateWith { day -> occurrencesByDate[day].orEmpty() }
            .filterValues { it.isNotEmpty() }
    }

    if (daysWithOccurrences.isEmpty()) {
        RemindMeEmptyStateCompact(
            iconRes = AppIcons.CalendarToday,
            message = stringResource(R.string.calendar_no_events_agenda)
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
    ) {
        daysWithOccurrences.forEach { (day, occs) ->
            val dateLabel = if (day == today) {
                stringResource(R.string.agenda_today)
            } else {
                day.format(dayFormatter)
            }

            Surface(
                onClick = { onSelectDate(day) },
                shape = ShapeTokens.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
                ) {
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    occs.forEach { occ ->
                        val statusText = when (occ.status) {
                            OccurrenceStatus.MISSED_PAST -> stringResource(R.string.calendar_missed_label)
                            OccurrenceStatus.COMPLETED_PAST -> stringResource(R.string.calendar_completed_label)
                            else -> localizedCategoryLabel(occ.item.category)
                        }
                        val agendaCd = stringResource(R.string.calendar_agenda_item_cd, occ.item.name, statusText)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics(mergeDescendants = true) {
                                    contentDescription = agendaCd
                                }
                        ) {
                            when (occ.status) {
                                OccurrenceStatus.COMPLETED_PAST -> RemindMeIcon(
                                    iconRes = AppIcons.CheckCircle,
                                    contentDescription = null,
                                    tint = RemindMeThemeTokens.extendedColors.success,
                                    size = SizeTokens.iconXs
                                )
                                OccurrenceStatus.MISSED_PAST -> RemindMeIcon(
                                    iconRes = AppIcons.Warning,
                                    contentDescription = null,
                                    tint = RemindMeThemeTokens.extendedColors.warning,
                                    size = SizeTokens.iconXs
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(SizeTokens.statusDotSize)
                                        .clip(CircleShape)
                                        .background(indicatorColorFor(occ))
                                )
                            }
                            Text(
                                text = occ.item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            RemindMeBadgePill(
                                text = statusText,
                                containerColor = when (occ.status) {
                                    OccurrenceStatus.MISSED_PAST -> RemindMeThemeTokens.extendedColors.warningContainer
                                    OccurrenceStatus.COMPLETED_PAST -> RemindMeThemeTokens.extendedColors.successContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                contentColor = when (occ.status) {
                                    OccurrenceStatus.MISSED_PAST -> RemindMeThemeTokens.extendedColors.onWarningContainer
                                    OccurrenceStatus.COMPLETED_PAST -> RemindMeThemeTokens.extendedColors.onSuccessContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    isCurrentMonth: Boolean,
    occurrences: List<ReminderOccurrence>,
    isSelected: Boolean,
    showWeekday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = day == LocalDate.now()
    val weekdayFormatter = remember { DateTimeFormatter.ofPattern("EEE") }
    val fullDateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d") }
    val missedCount = remember(occurrences) {
        occurrences.count { it.status == OccurrenceStatus.MISSED_PAST }
    }
    val cdText = when {
        missedCount > 0 -> stringResource(
            R.string.calendar_day_cd_overdue,
            day.format(fullDateFormatter),
            occurrences.size,
            missedCount
        )
        occurrences.isNotEmpty() -> stringResource(
            R.string.calendar_day_cd,
            day.format(fullDateFormatter),
            occurrences.size
        )
        else -> stringResource(R.string.calendar_day_cd_none, day.format(fullDateFormatter))
    }

    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        isToday -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        else -> Color.Transparent
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        isToday -> MaterialTheme.colorScheme.onSecondaryContainer
        isCurrentMonth -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }
    val border = if (isToday && !isSelected) {
        BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f))
    } else null

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = SizeTokens.minTouchTarget, minHeight = SizeTokens.minTouchTarget)
            .clip(ShapeTokens.small)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                selected = isSelected
                contentDescription = cdText
            },
        shape = ShapeTokens.small,
        color = containerColor,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(vertical = SpacingTokens.xs, horizontal = SpacingTokens.xxs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (showWeekday) {
                Text(
                    text = day.format(weekdayFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xxs),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = SpacingTokens.xxs)
            ) {
                occurrences.take(3).forEach { occ ->
                    when (occ.status) {
                        OccurrenceStatus.COMPLETED_PAST -> RemindMeIcon(
                            iconRes = AppIcons.Check,
                            contentDescription = null,
                            tint = RemindMeThemeTokens.extendedColors.success,
                            size = SpacingTokens.sm
                        )
                        OccurrenceStatus.MISSED_PAST -> Box(
                            modifier = Modifier
                                .size(SizeTokens.badgeDotSize)
                                .clip(CircleShape)
                                .border(
                                    SizeTokens.borderHairline,
                                    RemindMeThemeTokens.extendedColors.warning,
                                    CircleShape
                                )
                        )
                        else -> Box(
                            modifier = Modifier
                                .size(SizeTokens.badgeDotSize)
                                .clip(CircleShape)
                                .background(indicatorColorFor(occ))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun indicatorColorFor(occ: ReminderOccurrence): Color {
    val extended = RemindMeThemeTokens.extendedColors
    if (occ.status == OccurrenceStatus.MISSED_PAST) return extended.warning
    val customHex = occ.item.colorAccent?.takeIf { it.isNotBlank() }
    val parsed = customHex?.let { hex ->
        runCatching {
            val normalized = if (hex.startsWith("#")) hex else "#$hex"
            Color(normalized.toColorInt())
        }.getOrNull()
    }
    if (parsed != null) return parsed
    return when (occ.item.category) {
        CategoryType.PERSON -> MaterialTheme.colorScheme.primary
        CategoryType.SUBSCRIPTION -> MaterialTheme.colorScheme.tertiary
        CategoryType.TASK -> MaterialTheme.colorScheme.secondary
        CategoryType.CUSTOM_HOLIDAY -> MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    }
}
