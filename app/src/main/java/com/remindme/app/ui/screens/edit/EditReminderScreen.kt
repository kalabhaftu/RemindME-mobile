package com.remindme.app.ui.screens.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedCategoryLabel
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeConfirmDialog
import com.remindme.app.ui.designsystem.components.RemindMeDestructiveButton
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditReminderScreen(
    reminderId: String,
    viewModel: EditReminderViewModel = viewModel(key = "edit-reminder-$reminderId"),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = RemindMeThemeTokens.spacing
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(reminderId) {
        viewModel.loadReminder(reminderId)
    }
    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        viewModel.clearError()
    }
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onBack()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.edit_reminder_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.reminder == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                RemindMeLoadingIndicator(contained = true, size = SizeTokens.iconHero)
            }
        } else if (uiState.reminder != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.lg)
            ) {
                AdaptiveCenteredContainer(maxWidth = SizeTokens.maxFormWidth) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                    ) {
                        uiState.reminder?.let { reminder ->
                            RemindMeBadgePill(text = localizedCategoryLabel(reminder.category))
                        }

                        RemindMeTextField(
                            value = uiState.draftName,
                            onValueChange = viewModel::updateName,
                            label = stringResource(R.string.field_name)
                        )

                        RemindMeTextField(
                            value = uiState.draftNotes,
                            onValueChange = viewModel::updateNotes,
                            label = stringResource(R.string.field_notes),
                            singleLine = false,
                            maxLines = 5
                        )

                        Spacer(modifier = Modifier.height(SpacingTokens.sm))

                        RemindMePrimaryButton(
                            onClick = viewModel::saveChanges,
                            enabled = !uiState.isSaving,
                            loading = uiState.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = stringResource(R.string.action_save_changes))
                        }

                        RemindMeDestructiveButton(
                            onClick = { showDeleteConfirmation = true },
                            enabled = !uiState.isSaving,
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
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                RemindMeEmptyState(
                    iconRes = AppIcons.Notifications,
                    message = stringResource(R.string.edit_reminder_unavailable)
                )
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
                viewModel.deleteReminder(reminderId)
            },
            onDismiss = { showDeleteConfirmation = false }
        )
    }
}
