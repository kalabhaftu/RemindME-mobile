package com.remindme.app.ui.screens.notifications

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.domain.models.OccurrenceStatus
import com.remindme.app.domain.models.ReminderOccurrence
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedCategoryLabel
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSkeletonList
import com.remindme.app.ui.designsystem.components.RemindMeTextButton
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel = viewModel(),
    onOpenReminder: (String) -> Unit,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val spacing = RemindMeThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect(viewModel::loadData)

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        viewModel.clearError()
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.loadData()
        }
    }

    val upcoming = remember(uiState.allOccurrences) { viewModel.getUpcoming() }
    val missed = remember(uiState.allOccurrences) { viewModel.getMissed() }
    val inAppUnreadCount = remember(uiState.inAppNotifications) {
        uiState.inAppNotifications.count { it.read_at == null }
    }

    val tabs = listOf(
        stringResource(R.string.notifications_tab_upcoming, upcoming.size),
        if (inAppUnreadCount > 0) {
            stringResource(R.string.notifications_tab_in_app_unread, inAppUnreadCount)
        } else {
            stringResource(R.string.notifications_tab_in_app)
        },
        stringResource(R.string.notifications_tab_missed, missed.size)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                RemindMeTopAppBar(
                    title = stringResource(R.string.nav_notifications),
                    onBack = onBack,
                    actions = {
                        if (selectedTab == 1 && inAppUnreadCount > 0) {
                            RemindMeTextButton(onClick = { viewModel.markAllRead() }) {
                                Text(text = stringResource(R.string.notifications_mark_all_read))
                            }
                        }
                    }
                )
                val scrollableTabs = LocalDensity.current.fontScale >= 1.3f
                val tabContent: @Composable () -> Unit = {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = title,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
                if (scrollableTabs) {
                    PrimaryScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = spacing.screenHorizontal,
                        tabs = tabContent
                    )
                } else {
                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        tabs = tabContent
                    )
                }
            }
        }
    ) { innerPadding ->
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.loadData() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AdaptiveCenteredContainer(
                maxWidth = SizeTokens.maxListWidth,
                modifier = Modifier.fillMaxSize()
            ) {
                if (uiState.isLoading && uiState.allOccurrences.isEmpty() && uiState.inAppNotifications.isEmpty()) {
                    Box(modifier = Modifier.padding(spacing.screenHorizontal)) {
                        RemindMeSkeletonList()
                    }
                } else {
                    when (selectedTab) {
                        0 -> UpcomingNotificationsTab(upcoming, onOpenReminder)
                        1 -> InAppNotificationsTab(
                            notifications = uiState.inAppNotifications,
                            onMarkRead = viewModel::markRead,
                            onOpenReminder = onOpenReminder
                        )
                        else -> MissedNotificationsTab(missed, onOpenReminder)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingNotificationsTab(
    occurrences: List<ReminderOccurrence>,
    onOpenReminder: (String) -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    if (occurrences.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            RemindMeEmptyState(
                iconRes = AppIcons.Notifications,
                message = stringResource(R.string.notifications_upcoming_empty)
            )
        }
        return
    }

    val todayLabel = stringResource(R.string.notifications_bucket_today)
    val tomorrowLabel = stringResource(R.string.notifications_bucket_tomorrow)
    val threeDaysLabel = stringResource(R.string.notifications_bucket_3_days)
    val sevenDaysLabel = stringResource(R.string.notifications_bucket_7_days)

    val grouped = remember(occurrences, todayLabel, tomorrowLabel, threeDaysLabel, sevenDaysLabel) {
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val day3 = today.plusDays(3)
        val map = linkedMapOf<String, MutableList<ReminderOccurrence>>()
        occurrences.forEach { occ ->
            val bucket = when {
                occ.date == today -> todayLabel
                occ.date == tomorrow -> tomorrowLabel
                !occ.date.isAfter(day3) -> threeDaysLabel
                else -> sevenDaysLabel
            }
            map.getOrPut(bucket) { mutableListOf() }.add(occ)
        }
        map
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = spacing.screenHorizontal,
            vertical = SpacingTokens.lg
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
    ) {
        grouped.forEach { (bucket, list) ->
            item(key = "bucket-$bucket") {
                Text(
                    text = bucket,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = SpacingTokens.xs)
                )
            }
            items(list, key = { "up-${it.item.id}-${it.date}" }) { occ ->
                NotificationOccurrenceCard(
                    occ = occ,
                    isMissed = false,
                    onOpenReminder = onOpenReminder
                )
            }
        }
    }
}

@Composable
private fun InAppNotificationsTab(
    notifications: List<InAppNotification>,
    onMarkRead: (String) -> Unit,
    onOpenReminder: (String) -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    if (notifications.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            RemindMeEmptyState(
                illustrationRes = R.drawable.empty_notifications,
                message = stringResource(R.string.notifications_in_app_empty)
            )
        }
        return
    }

    val timestampFormatter = remember {
        DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = spacing.screenHorizontal,
            vertical = SpacingTokens.lg
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
    ) {
        items(notifications, key = { it.id }) { notification ->
            val isUnread = notification.read_at == null
            val formattedTime = remember(notification.created_at) {
                runCatching { timestampFormatter.format(Instant.parse(notification.created_at)) }
                    .getOrDefault(notification.created_at)
            }

            val unreadLabel = stringResource(R.string.notifications_unread_badge)
            RemindMeInteractiveCard(
                onClick = {
                    if (isUnread) onMarkRead(notification.id)
                    notification.reminder_item_id?.let { onOpenReminder(it) }
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (isUnread) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        if (isUnread) stateDescription = unreadLabel
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.cardPadding),
                    verticalAlignment = Alignment.Top
                ) {
                    if (isUnread) {
                        Box(
                            modifier = Modifier
                                .padding(top = SpacingTokens.xs, end = SpacingTokens.md)
                                .size(SizeTokens.statusDotSize)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notification.title ?: stringResource(R.string.notifications_default_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (isUnread) {
                                RemindMeBadgePill(
                                    text = unreadLabel,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        if (!notification.body.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(SpacingTokens.xs))
                            Text(
                                text = notification.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(SpacingTokens.xs))
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MissedNotificationsTab(
    occurrences: List<ReminderOccurrence>,
    onOpenReminder: (String) -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    if (occurrences.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            RemindMeEmptyState(
                iconRes = AppIcons.History,
                message = stringResource(R.string.notifications_missed_empty)
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = spacing.screenHorizontal,
            vertical = SpacingTokens.lg
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
    ) {
        items(occurrences, key = { "missed-${it.item.id}-${it.date}" }) { occ ->
            NotificationOccurrenceCard(
                occ = occ,
                isMissed = true,
                onOpenReminder = onOpenReminder
            )
        }
    }
}

@Composable
private fun NotificationOccurrenceCard(
    occ: ReminderOccurrence,
    isMissed: Boolean,
    onOpenReminder: (String) -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    val extended = RemindMeThemeTokens.extendedColors
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val weekdayFormatter = remember { DateTimeFormatter.ofPattern("EEE") }

    RemindMeInteractiveCard(
        onClick = { onOpenReminder(occ.item.id) },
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
                    .size(SizeTokens.avatarSm)
                    .clip(CircleShape)
                    .background(
                        if (isMissed) extended.warningContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = if (isMissed) AppIcons.Warning else AppIcons.Notifications,
                    contentDescription = null,
                    tint = if (isMissed) {
                        extended.onWarningContainer
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    size = SizeTokens.iconSm
                )
            }
            Spacer(modifier = Modifier.width(SpacingTokens.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = occ.item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                val cat = localizedCategoryLabel(occ.item.category)
                Text(
                    text = stringResource(
                        R.string.notifications_item_sub,
                        cat,
                        occ.date.format(dateFormatter)
                    ),
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isMissed && occ.status == OccurrenceStatus.TODAY) {
                RemindMeBadgePill(
                    text = stringResource(R.string.notifications_today_badge),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else if (!isMissed) {
                Text(
                    text = occ.date.format(weekdayFormatter),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
