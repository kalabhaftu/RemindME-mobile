package com.remindme.app.ui.screens.add

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.content.edit
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.NotificationPrefsEditor
import com.remindme.app.ui.designsystem.components.RemindMeDateTile
import com.remindme.app.ui.designsystem.components.RemindMeDateTimePickerDialog
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

private data class TaskIconOption(
    val key: String,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int
)

private val taskIconOptions = listOf(
    TaskIconOption("trash", AppIcons.Delete, R.string.task_icon_trash),
    TaskIconOption("drop", AppIcons.WaterDrop, R.string.task_icon_water),
    TaskIconOption("barbell", AppIcons.FitnessCenter, R.string.task_icon_exercise),
    TaskIconOption("book", AppIcons.MenuBook, R.string.task_icon_study),
    TaskIconOption("money", AppIcons.Home, R.string.task_icon_rent),
    TaskIconOption("pill", AppIcons.Medication, R.string.task_icon_medication)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    taskId: String? = null,
    initialName: String? = null,
    initialNotes: String? = null,
    viewModel: AddTaskViewModel = viewModel(
        key = taskId?.let { "edit-task-$it" }
            ?: "add-task-${initialName.orEmpty()}-${initialNotes.orEmpty()}"
    ),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val notificationsOffToast = stringResource(R.string.tasks_notifications_off_toast)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, notificationsOffToast, Toast.LENGTH_LONG).show()
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(taskId, initialName, initialNotes) {
        if (taskId == null) {
            viewModel.resetForNewTask(initialName = initialName, initialNotes = initialNotes)
        } else {
            viewModel.loadTask(taskId)
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.clearSuccess()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                val prefs = context.getSharedPreferences("remindme_prefs", 0)
                if (!prefs.getBoolean("notification_prompted_after_add", false)) {
                    prefs.edit { putBoolean("notification_prompted_after_add", true) }
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            onBack()
        }
    }

    val isEditing = !taskId.isNullOrBlank() || !uiState.existingTaskId.isNullOrBlank()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(if (isEditing) R.string.edit_task_title else R.string.add_task_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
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
                    RemindMeTextField(
                        value = uiState.name,
                        onValueChange = viewModel::updateName,
                        label = stringResource(R.string.field_task_name)
                    )

                    Text(
                        text = stringResource(R.string.field_task_icon),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                    ) {
                        taskIconOptions.forEach { option ->
                            val isSelected = uiState.iconKey == option.key
                            val labelText = stringResource(option.labelRes)
                            Surface(
                                onClick = {
                                    motion.performSelectionHaptic(haptic)
                                    viewModel.updateIconKey(option.key)
                                },
                                shape = ShapeTokens.medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.outlineVariant)
                                },
                                modifier = Modifier
                                    .defaultMinSize(
                                        minWidth = SizeTokens.minTouchTarget,
                                        minHeight = SizeTokens.minTouchTarget
                                    )
                                    .semantics(mergeDescendants = true) {
                                        selected = isSelected
                                        contentDescription = labelText
                                    }
                            ) {
                                Box(
                                    modifier = Modifier.padding(SpacingTokens.md),
                                    contentAlignment = Alignment.Center
                                ) {
                                    RemindMeIcon(
                                        iconRes = option.iconRes,
                                        contentDescription = null,
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        size = SizeTokens.iconLg
                                    )
                                }
                            }
                        }
                    }

                    RemindMeDateTile(
                        label = stringResource(R.string.field_due_datetime),
                        value = uiState.dueAt,
                        placeholder = stringResource(R.string.field_due_datetime_placeholder),
                        onClick = { showDatePicker = true }
                    )

                    RemindMeTextField(
                        value = uiState.notes,
                        onValueChange = viewModel::updateNotes,
                        label = stringResource(R.string.field_notes),
                        singleLine = false,
                        maxLines = 4
                    )

                    if (uiState.notificationPrefs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(SpacingTokens.sm))
                        Text(
                            text = stringResource(R.string.notif_prefs_section_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        NotificationPrefsEditor(
                            matrix = uiState.notificationPrefs,
                            onChanged = viewModel::updateNotificationPrefs,
                            targetDate = uiState.dueAt
                        )
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.sm))

                    RemindMePrimaryButton(
                        onClick = {
                            motion.performActionHaptic(haptic)
                            viewModel.saveTask()
                        },
                        enabled = !uiState.isLoading,
                        loading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditing) R.string.action_save_changes else R.string.add_task_title
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.xxl))
                }
            }
        }
    }

    if (showDatePicker) {
        RemindMeDateTimePickerDialog(
            initialDate = uiState.dueAt,
            onDismissRequest = { showDatePicker = false },
            onDateTimeSelected = {
                viewModel.updateDueAt(it)
                showDatePicker = false
            }
        )
    }
}
