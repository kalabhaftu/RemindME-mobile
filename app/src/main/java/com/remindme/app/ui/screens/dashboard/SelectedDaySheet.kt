package com.remindme.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeEmptyStateCompact
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeModalSheet
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SelectedDaySheet(
    date: LocalDate,
    occurrences: List<ReminderOccurrence>,
    onMarkDone: (String, LocalDate) -> Unit,
    onPreview: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy") }
    val extended = RemindMeThemeTokens.extendedColors

    RemindMeModalSheet(
        title = date.format(dateFormatter),
        onDismiss = onDismiss
    ) {
        if (occurrences.isEmpty()) {
            RemindMeEmptyStateCompact(
                iconRes = AppIcons.Event,
                message = stringResource(R.string.selected_day_empty)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = SizeTokens.sheetMaxListHeight),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                contentPadding = PaddingValues(bottom = SpacingTokens.sm)
            ) {
                items(occurrences, key = { "${it.item.id}-${it.date}" }) { occ ->
                    val item = occ.item
                    val isDone = occ.status == OccurrenceStatus.COMPLETED_PAST
                    val (badgeBg, badgeFg) = when (item.category) {
                        CategoryType.PERSON -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        CategoryType.SUBSCRIPTION -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                        CategoryType.TASK -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                        CategoryType.CUSTOM_HOLIDAY -> MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
                    }

                    RemindMeInteractiveCard(
                        onClick = {
                            onDismiss()
                            onPreview(item.id)
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val spacing = RemindMeThemeTokens.spacing
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(spacing.cardPadding),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(SizeTokens.avatarSm)
                                    .clip(CircleShape)
                                    .background(badgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                RemindMeIcon(
                                    iconRes = when (item.category) {
                                        CategoryType.TASK -> AppIcons.FormatListBulleted
                                        CategoryType.PERSON -> AppIcons.Person
                                        CategoryType.SUBSCRIPTION -> AppIcons.CreditCard
                                        CategoryType.CUSTOM_HOLIDAY -> AppIcons.Event
                                    },
                                    contentDescription = null,
                                    tint = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else badgeFg,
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
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when (item.category) {
                                        CategoryType.PERSON -> if (item.person?.birthdate != null) {
                                            stringResource(R.string.category_birthday)
                                        } else {
                                            stringResource(R.string.category_relationship)
                                        }
                                        CategoryType.SUBSCRIPTION -> stringResource(R.string.category_subscription)
                                        CategoryType.CUSTOM_HOLIDAY -> stringResource(R.string.category_holiday)
                                        CategoryType.TASK -> stringResource(R.string.category_task)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (item.category == CategoryType.TASK && !isDone) {
                                RemindMeIconButton(
                                    onClick = { onMarkDone(item.id, occ.date) },
                                    iconRes = AppIcons.CheckCircle,
                                    contentDescription = stringResource(R.string.action_mark_done),
                                    tint = extended.success
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
