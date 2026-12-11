package com.remindme.app.ui.screens.tasks

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSkeletonList
import com.remindme.app.ui.designsystem.components.RemindMeSwipeToDeleteItem
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TasksScreen(
    viewModel: TasksViewModel = viewModel(),
    onNavigateToPreview: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tasks by viewModel.sortedTasks.collectAsStateWithLifecycle()
    val adaptive = rememberRemindMeAdaptiveLayout()
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect { viewModel.fetchTasks(showLoading = false) }

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        viewModel.clearError()
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.fetchTasks()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.fetchTasks() }
        ) {
            AdaptiveCenteredContainer(
                maxWidth = if (adaptive.listGridColumns > 1) {
                    SizeTokens.maxDashboardWidth
                } else {
                    SizeTokens.maxListWidth
                },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(adaptive.listGridColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = spacing.screenHorizontal,
                        end = spacing.screenHorizontal,
                        top = SpacingTokens.lg,
                        bottom = spacing.listBottomPadding
                    ),
                    horizontalArrangement = Arrangement.spacedBy(spacing.itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                ) {
                    if (uiState.isLoading && tasks.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "tasks_loading") {
                            RemindMeSkeletonList()
                        }
                    } else if (tasks.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "tasks_empty") {
                            RemindMeEmptyState(
                                illustrationRes = R.drawable.empty_tasks,
                                message = stringResource(R.string.tasks_empty)
                            )
                        }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            RemindMeSwipeToDeleteItem(
                                onDelete = { viewModel.deleteTask(task.id) }
                            ) {
                                TaskRowCard(
                                    item = task,
                                    onClick = { onNavigateToPreview(task.id) },
                                    onMarkDone = {
                                        motion.performActionHaptic(haptic)
                                        viewModel.markTaskDone(task)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        RemindMeErrorSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.lg)
        )
    }
}

@Composable
private fun TaskRowCard(
    item: ReminderItem,
    onClick: () -> Unit,
    onMarkDone: () -> Unit
) {
    val dueStr = item.task?.dueAt
    val spacing = RemindMeThemeTokens.spacing
    val extended = RemindMeThemeTokens.extendedColors
    val dueFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a") }

    val formattedDate = remember(dueStr) {
        dueStr?.let { raw ->
            runCatching {
                LocalDateTime.parse(raw.replace("Z", "")).format(dueFormatter)
            }.getOrElse { raw }
        }
    }

    RemindMeInteractiveCard(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.avatarMd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = taskIconForKey(item.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    size = SizeTokens.iconMd
                )
            }

            Spacer(modifier = Modifier.width(SpacingTokens.md))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!formattedDate.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RemindMeIcon(
                            iconRes = AppIcons.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            size = SizeTokens.iconXs
                        )
                        Spacer(modifier = Modifier.width(SpacingTokens.xs))
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(SpacingTokens.xs))

            RemindMeIconButton(
                onClick = onMarkDone,
                iconRes = AppIcons.CheckCircle,
                contentDescription = stringResource(R.string.action_mark_done),
                tint = extended.success
            )
        }
    }
}

@DrawableRes
internal fun taskIconForKey(key: String?): Int = when (key) {
    "water", "drop" -> AppIcons.WaterDrop
    "trash" -> AppIcons.Delete
    "fitness", "barbell" -> AppIcons.FitnessCenter
    "study", "book" -> AppIcons.MenuBook
    "rent", "money" -> AppIcons.Home
    "medication", "pill" -> AppIcons.Medication
    else -> AppIcons.List
}
