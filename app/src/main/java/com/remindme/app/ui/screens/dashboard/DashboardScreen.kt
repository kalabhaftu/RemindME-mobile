package com.remindme.app.ui.screens.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = viewModel(),
    onNavigateToAddPerson: () -> Unit,
    onNavigateToAddSubscription: () -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToHolidays: () -> Unit,
    onNavigateToPreview: (String) -> Unit = {},
    onNavigateToEdit: (ReminderItem) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val adaptive = rememberRemindMeAdaptiveLayout()
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect { viewModel.fetchReminders(showLoading = false) }

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        viewModel.clearError()
        if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
            viewModel.fetchReminders()
        }
    }

    val peopleCount = remember(uiState.reminders) {
        uiState.reminders.count { it.category == CategoryType.PERSON }
    }
    val subsCount = remember(uiState.reminders) {
        uiState.reminders.count { it.category == CategoryType.SUBSCRIPTION }
    }
    val tasksCount = remember(uiState.reminders) {
        uiState.reminders.count { it.category == CategoryType.TASK }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.fetchReminders() }
        ) {
            AdaptiveCenteredContainer(
                maxWidth = if (adaptive.showTwoPaneDashboard) {
                    SizeTokens.maxDashboardWidth
                } else {
                    SizeTokens.maxListWidth
                },
                modifier = Modifier.fillMaxSize()
            ) {
                if (adaptive.showTwoPaneDashboard) {
                    val paneGap = maxOf(spacing.sectionSpacing, adaptive.hingeGapDp)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = spacing.screenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(paneGap)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1.08f),
                            contentPadding = PaddingValues(
                                top = SpacingTokens.lg,
                                bottom = spacing.listBottomPadding
                            ),
                            verticalArrangement = Arrangement.spacedBy(spacing.sectionSpacing)
                        ) {
                            item(key = "stats") {
                                DashboardStatsRow(
                                    peopleCount = peopleCount,
                                    subsCount = subsCount,
                                    tasksCount = tasksCount
                                )
                            }
                            item(key = "quick_actions") {
                                DashboardQuickActionsRow(
                                    onNavigateToAddPerson = onNavigateToAddPerson,
                                    onNavigateToAddSubscription = onNavigateToAddSubscription,
                                    onNavigateToAddTask = onNavigateToAddTask,
                                    onNavigateToHolidays = onNavigateToHolidays
                                )
                            }
                            item(key = "calendar") {
                                CalendarSection(
                                    currentMonth = uiState.currentMonth,
                                    occurrences = uiState.occurrences,
                                    selectedDate = uiState.selectedDate,
                                    onSelectDate = viewModel::onDateSelected,
                                    onMonthChange = viewModel::onMonthChange
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(0.92f),
                            contentPadding = PaddingValues(
                                top = SpacingTokens.lg,
                                bottom = spacing.listBottomPadding
                            )
                        ) {
                            item(key = "upcoming") {
                                UpcomingSection(
                                    occurrences = uiState.occurrences,
                                    onMarkDone = { id, date ->
                                        motion.performActionHaptic(haptic)
                                        viewModel.markDone(id, date)
                                    },
                                    onSnooze = { id, date -> viewModel.snooze(id, date) },
                                    onPreview = { item -> onNavigateToPreview(item.id) },
                                    onEdit = { item -> onNavigateToEdit(item) }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = spacing.screenHorizontal,
                            end = spacing.screenHorizontal,
                            top = SpacingTokens.lg,
                            bottom = spacing.listBottomPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                    ) {
                        item(key = "stats") {
                            DashboardStatsRow(
                                peopleCount = peopleCount,
                                subsCount = subsCount,
                                tasksCount = tasksCount
                            )
                        }
                        item(key = "quick_actions") {
                            DashboardQuickActionsRow(
                                onNavigateToAddPerson = onNavigateToAddPerson,
                                onNavigateToAddSubscription = onNavigateToAddSubscription,
                                onNavigateToAddTask = onNavigateToAddTask,
                                onNavigateToHolidays = onNavigateToHolidays
                            )
                        }
                        item(key = "calendar") {
                            CalendarSection(
                                currentMonth = uiState.currentMonth,
                                occurrences = uiState.occurrences,
                                selectedDate = uiState.selectedDate,
                                onSelectDate = viewModel::onDateSelected,
                                onMonthChange = viewModel::onMonthChange
                            )
                        }
                        item(key = "upcoming") {
                            UpcomingSection(
                                occurrences = uiState.occurrences,
                                onMarkDone = { id, date ->
                                    motion.performActionHaptic(haptic)
                                    viewModel.markDone(id, date)
                                },
                                onSnooze = { id, date -> viewModel.snooze(id, date) },
                                onPreview = { item -> onNavigateToPreview(item.id) },
                                onEdit = { item -> onNavigateToEdit(item) }
                            )
                        }
                    }
                }
            }
        }

        RemindMeErrorSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomCenter)
                .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.lg)
        )

        uiState.selectedDate?.let { date ->
            val dayOccurrences = remember(uiState.occurrences, date) {
                uiState.occurrences.filter { it.date == date }
            }
            SelectedDaySheet(
                date = date,
                occurrences = dayOccurrences,
                onMarkDone = { id, occDate ->
                    motion.performActionHaptic(haptic)
                    viewModel.markDone(id, occDate)
                },
                onPreview = onNavigateToPreview,
                onDismiss = viewModel::clearSelectedDate
            )
        }
    }
}

@Composable
private fun DashboardStatsRow(
    peopleCount: Int,
    subsCount: Int,
    tasksCount: Int
) {
    val spacing = RemindMeThemeTokens.spacing
    val isLargeFont = LocalDensity.current.fontScale >= 1.6f
    if (isLargeFont) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
        ) {
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_people),
                count = peopleCount,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth()
            )
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_subscriptions),
                count = subsCount,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            )
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_tasks),
                count = tasksCount,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
        ) {
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_people),
                count = peopleCount,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_subscriptions),
                count = subsCount,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
            DashboardStatCard(
                label = stringResource(R.string.dashboard_stats_tasks),
                count = tasksCount,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DashboardStatCard(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val spacing = RemindMeThemeTokens.spacing
    RemindMeCard(
        modifier = modifier.semantics(mergeDescendants = true) {},
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(SpacingTokens.xxs))
            Text(
                text = label,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelMedium,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DashboardQuickActionsRow(
    onNavigateToAddPerson: () -> Unit,
    onNavigateToAddSubscription: () -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToHolidays: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
    ) {
        DashboardQuickChip(
            label = stringResource(R.string.quick_add_person),
            iconRes = AppIcons.UserRoundPlus,
            onClick = onNavigateToAddPerson
        )
        DashboardQuickChip(
            label = stringResource(R.string.quick_add_subscription),
            iconRes = AppIcons.CreditCard,
            onClick = onNavigateToAddSubscription
        )
        DashboardQuickChip(
            label = stringResource(R.string.quick_add_task),
            iconRes = AppIcons.NoteAdd,
            onClick = onNavigateToAddTask
        )
        DashboardQuickChip(
            label = stringResource(R.string.quick_add_holiday),
            iconRes = AppIcons.CalendarToday,
            onClick = onNavigateToHolidays
        )
    }
}

@Composable
private fun DashboardQuickChip(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = { Text(text = label) },
        leadingIcon = {
            RemindMeIcon(
                iconRes = iconRes,
                contentDescription = null,
                size = SizeTokens.iconXs
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            labelColor = MaterialTheme.colorScheme.onSurface,
            leadingIconContentColor = MaterialTheme.colorScheme.primary
        )
    )
}
