package com.remindme.app.ui.screens.preview

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeConfirmDialog
import com.remindme.app.ui.designsystem.components.RemindMeDestructiveButton
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMeSectionCard
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.screens.edit.EditReminderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderPreviewScreen(
    reminderId: String,
    onBack: () -> Unit,
    onEdit: (ReminderItem) -> Unit = {}
) {
    val context = LocalContext.current
    val spacing = RemindMeThemeTokens.spacing
    val vm: EditReminderViewModel = viewModel(
        key = "preview-reminder-$reminderId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                EditReminderViewModel(context.applicationContext as Application) as T
        }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(reminderId) { vm.loadReminder(reminderId) }
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RemindMeTopAppBar(
                title = state.reminder?.name ?: stringResource(R.string.preview_default_title),
                onBack = onBack,
                actions = {
                    state.reminder?.let { reminder ->
                        RemindMeIconButton(
                            onClick = { onEdit(reminder) },
                            iconRes = AppIcons.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (state.isLoading && state.reminder == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                RemindMeLoadingIndicator(contained = true, size = SizeTokens.iconHero)
            }
        } else {
            val reminder = state.reminder
            if (reminder == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    RemindMeEmptyState(
                        iconRes = AppIcons.Notifications,
                        message = stringResource(R.string.preview_unavailable)
                    )
                }
            } else {
                AdaptiveCenteredContainer(
                    maxWidth = SizeTokens.maxListWidth,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.sectionSpacing)
                    ) {
                        RemindMeCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.cardPadding),
                                verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                            ) {
                                Text(
                                    text = reminder.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                RemindMeBadgePill(
                                    text = reminder.category.name
                                        .replace('_', ' ')
                                        .lowercase()
                                        .replaceFirstChar { it.uppercase() }
                                )
                            }
                        }

                        RemindMeSectionCard(
                            title = stringResource(R.string.preview_details_section),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                                reminder.notes?.takeIf { it.isNotBlank() }?.let {
                                    PreviewKeyValueRow(
                                        label = stringResource(R.string.person_detail_notes),
                                        value = it
                                    )
                                }
                                reminder.person?.birthdate?.let {
                                    PreviewKeyValueRow(
                                        label = stringResource(R.string.people_birthday_label),
                                        value = it
                                    )
                                }
                                reminder.subscription?.let { sub ->
                                    sub.renewalDate?.let {
                                        PreviewKeyValueRow(
                                            label = stringResource(R.string.preview_next_renewal),
                                            value = it
                                        )
                                    }
                                    if (sub.billingAmount != null) {
                                        PreviewKeyValueRow(
                                            label = stringResource(R.string.preview_billing_amount),
                                            value = "${sub.billingCurrency ?: "USD"} ${sub.billingAmount}"
                                        )
                                    }
                                    sub.cycle?.let {
                                        PreviewKeyValueRow(
                                            label = stringResource(R.string.preview_billing_cycle),
                                            value = it.replaceFirstChar { c -> c.uppercase() }
                                        )
                                    }
                                }
                                reminder.task?.let { task ->
                                    task.dueAt?.let {
                                        PreviewKeyValueRow(
                                            label = stringResource(R.string.preview_due_date),
                                            value = it
                                        )
                                    }
                                    reminder.recurrence?.let { rec ->
                                        if (rec.frequency != "none") {
                                            PreviewKeyValueRow(
                                                label = stringResource(R.string.preview_repeating),
                                                value = rec.frequency.replaceFirstChar { c -> c.uppercase() }
                                            )
                                        }
                                    }
                                }
                                reminder.holiday?.holidayDate?.let {
                                    PreviewKeyValueRow(
                                        label = stringResource(R.string.preview_date),
                                        value = it
                                    )
                                }
                            }
                        }

                        RemindMeSectionCard(
                            title = stringResource(R.string.preview_notifications_section),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val enabledPrefs = reminder.notificationPreferences.orEmpty().filter { it.enabled }
                            if (enabledPrefs.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.preview_no_notifications),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                                    enabledPrefs.forEachIndexed { idx, pref ->
                                        if (idx > 0) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        }
                                        val offsetStr = when (pref.offsetDays) {
                                            0 -> stringResource(R.string.preview_offset_same_day)
                                            1 -> stringResource(R.string.notif_offset_1_day)
                                            7 -> stringResource(R.string.notif_offset_7_days)
                                            14 -> stringResource(R.string.notif_offset_14_days)
                                            else -> stringResource(R.string.notif_offset_fallback_days, pref.offsetDays)
                                        }
                                        val leadStr = pref.leadTime.replace('_', ' ')
                                        val timeStr = if (pref.leadTime == "custom" && pref.customTime.isNotBlank()) {
                                            " (${pref.customTime})"
                                        } else ""
                                        PreviewKeyValueRow(
                                            label = pref.channel.replace('_', ' ').replaceFirstChar { c -> c.uppercase() },
                                            value = stringResource(
                                                R.string.preview_notification_item,
                                                offsetStr,
                                                leadStr,
                                                timeStr
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        RemindMeDestructiveButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RemindMeIcon(
                                iconRes = AppIcons.Delete,
                                contentDescription = null,
                                size = SizeTokens.iconSm
                            )
                            Spacer(modifier = Modifier.width(SpacingTokens.sm))
                            Text(text = stringResource(R.string.delete_reminder_cta))
                        }

                        Spacer(modifier = Modifier.height(SpacingTokens.xl))
                    }
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        RemindMeConfirmDialog(
            title = stringResource(R.string.delete_reminder_title),
            message = stringResource(R.string.delete_reminder_body),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            iconRes = AppIcons.Delete,
            onConfirm = {
                showDeleteConfirmation = false
                vm.deleteReminder(reminderId)
            },
            onDismiss = { showDeleteConfirmation = false }
        )
    }
}

@Composable
private fun PreviewKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = SpacingTokens.md)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
