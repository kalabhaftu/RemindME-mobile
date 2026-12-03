package com.remindme.app.ui.screens.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedCycleLabel
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeEmptyStateCompact
import com.remindme.app.ui.designsystem.components.RemindMeFilterChipRow
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

enum class UpcomingFilter { THREE_DAYS, SEVEN_DAYS, MONTH, ALL }

@Composable
fun UpcomingSection(
    occurrences: List<ReminderOccurrence>,
    onMarkDone: (String, LocalDate) -> Unit,
    onSnooze: (String, LocalDate) -> Unit,
    onPreview: (ReminderItem) -> Unit,
    onEdit: (ReminderItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by rememberSaveable { mutableStateOf(UpcomingFilter.SEVEN_DAYS) }
    val spacing = RemindMeThemeTokens.spacing

    val filtered = remember(occurrences, filter) {
        val today = LocalDate.now()
        val days = when (filter) {
            UpcomingFilter.THREE_DAYS -> 3L
            UpcomingFilter.SEVEN_DAYS -> 7L
            UpcomingFilter.MONTH -> 30L
            UpcomingFilter.ALL -> 365L
        }
        val end = today.plusDays(days)
        occurrences
            .filter { it.status != OccurrenceStatus.COMPLETED_PAST && !it.date.isAfter(end) }
            .sortedBy { it.date }
    }

    val threeDaysLabel = stringResource(R.string.upcoming_filter_3d)
    val sevenDaysLabel = stringResource(R.string.upcoming_filter_7d)
    val monthLabel = stringResource(R.string.upcoming_filter_month)
    val allLabel = stringResource(R.string.upcoming_filter_all)

    RemindMeCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding)
        ) {
            Text(
                text = stringResource(R.string.upcoming_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(SpacingTokens.md))

            RemindMeFilterChipRow(
                options = UpcomingFilter.entries,
                selectedOption = filter,
                labelProvider = { f ->
                    when (f) {
                        UpcomingFilter.THREE_DAYS -> threeDaysLabel
                        UpcomingFilter.SEVEN_DAYS -> sevenDaysLabel
                        UpcomingFilter.MONTH -> monthLabel
                        UpcomingFilter.ALL -> allLabel
                    }
                },
                onSelect = { filter = it }
            )

            Spacer(modifier = Modifier.height(SpacingTokens.lg))

            if (filtered.isEmpty()) {
                RemindMeEmptyStateCompact(
                    iconRes = AppIcons.Notifications,
                    message = stringResource(R.string.upcoming_empty)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)) {
                    filtered.forEach { occ ->
                        UpcomingOccurrenceCard(
                            occurrence = occ,
                            onMarkDone = { onMarkDone(occ.item.id, occ.date) },
                            onSnooze = { onSnooze(occ.item.id, occ.date) },
                            onPreview = { onPreview(occ.item) },
                            onEdit = { onEdit(occ.item) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpcomingOccurrenceCard(
    occurrence: ReminderOccurrence,
    onMarkDone: () -> Unit,
    onSnooze: () -> Unit,
    onPreview: () -> Unit,
    onEdit: () -> Unit
) {
    val item = occurrence.item
    val isDone = occurrence.status == OccurrenceStatus.COMPLETED_PAST
    val extended = RemindMeThemeTokens.extendedColors
    val spacing = RemindMeThemeTokens.spacing
    val isLargeFont = LocalDensity.current.fontScale >= 1.4f

    val iconRes = categoryIconRes(item.category)
    val (badgeContainer, badgeContent) = when (item.category) {
        CategoryType.PERSON -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        CategoryType.SUBSCRIPTION -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        CategoryType.TASK -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CategoryType.CUSTOM_HOLIDAY -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
    }

    RemindMeInteractiveCard(
        onClick = onPreview,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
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
                Box(
                    modifier = Modifier
                        .size(SizeTokens.avatarSm)
                        .clip(CircleShape)
                        .background(badgeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    RemindMeIcon(
                        iconRes = iconRes,
                        contentDescription = null,
                        tint = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else badgeContent,
                        size = SizeTokens.iconSm
                    )
                }

                Spacer(modifier = Modifier.width(SpacingTokens.md))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isDone) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (isDone) TextDecoration.LineThrough else null,
                        maxLines = if (isLargeFont) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.xs))

                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        val relativeLabel = localizedRelativeDate(occurrence.date)
                        val isMissed = occurrence.status == OccurrenceStatus.MISSED_PAST
                        val isToday = occurrence.date == LocalDate.now()
                        RemindMeBadgePill(
                            text = relativeLabel,
                            containerColor = when {
                                isMissed -> extended.warningContainer
                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                            },
                            contentColor = when {
                                isMissed -> extended.onWarningContainer
                                isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Text(
                            text = localizedOccurrenceSubtitle(occurrence),
                            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (isLargeFont) 2 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isLargeFont) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.category == CategoryType.TASK && !isDone) {
                            RemindMeIconButton(
                                onClick = onSnooze,
                                iconRes = AppIcons.Snooze,
                                contentDescription = stringResource(R.string.action_snooze),
                                tint = extended.warning
                            )
                            RemindMeIconButton(
                                onClick = onMarkDone,
                                iconRes = AppIcons.CheckCircle,
                                contentDescription = stringResource(R.string.action_mark_done),
                                tint = extended.success
                            )
                        }
                        if (item.category != CategoryType.CUSTOM_HOLIDAY) {
                            RemindMeIconButton(
                                onClick = onEdit,
                                iconRes = AppIcons.Edit,
                                contentDescription = stringResource(R.string.action_edit)
                            )
                        }
                    }
                }
            }
            if (isLargeFont && ((item.category == CategoryType.TASK && !isDone) || item.category != CategoryType.CUSTOM_HOLIDAY)) {
                Spacer(modifier = Modifier.height(SpacingTokens.xs))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.category == CategoryType.TASK && !isDone) {
                        RemindMeIconButton(
                            onClick = onSnooze,
                            iconRes = AppIcons.Snooze,
                            contentDescription = stringResource(R.string.action_snooze),
                            tint = extended.warning
                        )
                        RemindMeIconButton(
                            onClick = onMarkDone,
                            iconRes = AppIcons.CheckCircle,
                            contentDescription = stringResource(R.string.action_mark_done),
                            tint = extended.success
                        )
                    }
                    if (item.category != CategoryType.CUSTOM_HOLIDAY) {
                        RemindMeIconButton(
                            onClick = onEdit,
                            iconRes = AppIcons.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                    }
                }
            }
        }
    }
}

@DrawableRes
private fun categoryIconRes(category: CategoryType): Int = when (category) {
    CategoryType.TASK -> AppIcons.Checklist
    CategoryType.PERSON -> AppIcons.Person
    CategoryType.SUBSCRIPTION -> AppIcons.CreditCard
    CategoryType.CUSTOM_HOLIDAY -> AppIcons.Cake
}

@Composable
internal fun localizedRelativeDate(date: LocalDate): String {
    val today = LocalDate.now()
    val diff = ChronoUnit.DAYS.between(today, date)
    return when {
        diff == 0L -> stringResource(R.string.relative_today)
        diff == 1L -> stringResource(R.string.relative_tomorrow)
        diff > 1L -> stringResource(R.string.relative_in_days, diff)
        else -> stringResource(R.string.relative_days_ago, abs(diff))
    }
}

@Composable
internal fun localizedOccurrenceSubtitle(occurrence: ReminderOccurrence): String {
    val item = occurrence.item
    return when (item.category) {
        CategoryType.PERSON -> {
            val bdStr = item.person?.birthdate
            if (!bdStr.isNullOrBlank()) {
                val age = runCatching {
                    occurrence.date.year - LocalDate.parse(bdStr.substringBefore("T")).year
                }.getOrNull()
                if (age != null && age >= 0) {
                    stringResource(R.string.people_turns_age, age)
                } else {
                    stringResource(R.string.category_birthday)
                }
            } else {
                stringResource(R.string.category_birthday)
            }
        }
        CategoryType.SUBSCRIPTION -> {
            val amount = item.subscription?.billingAmount
            val curr = item.subscription?.billingCurrency ?: stringResource(R.string.sub_default_currency)
            val cycle = localizedCycleLabel(item.subscription?.cycle)
            if (amount != null) {
                stringResource(R.string.sub_renewal_with_amount, curr, amount.toString(), cycle)
            } else {
                stringResource(R.string.sub_renewal_fallback)
            }
        }
        CategoryType.CUSTOM_HOLIDAY -> stringResource(R.string.category_holiday)
        CategoryType.TASK -> stringResource(R.string.category_task)
    }
}
