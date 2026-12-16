package com.remindme.app.ui.screens.add

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.NotificationPrefsEditor
import com.remindme.app.ui.designsystem.components.PickerBottomSheet
import com.remindme.app.ui.designsystem.components.RemindMeDateTile
import com.remindme.app.ui.designsystem.components.RemindMeDateTimePickerDialog
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.screens.people.localizedRelationshipLabel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonScreen(
    personId: String? = null,
    initialName: String? = null,
    initialNotes: String? = null,
    viewModel: AddPersonFormModel = viewModel<AddPersonViewModel>(
        key = personId?.let { "edit-person-$it" }
            ?: "add-person-${initialName.orEmpty()}-${initialNotes.orEmpty()}"
    ),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showGenderPicker by remember { mutableStateOf(false) }
    var showRelationshipPicker by remember { mutableStateOf(false) }

    LaunchedEffect(personId, initialName, initialNotes) {
        if (personId != null) {
            viewModel.loadPerson(personId)
        } else {
            viewModel.resetForNewPerson(initialName = initialName, initialNotes = initialNotes)
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.readBytes()
            if (bytes != null) {
                val type = context.contentResolver.getType(it) ?: "image/jpeg"
                val extension = type.substringAfterLast("/")
                viewModel.uploadAvatar(bytes, extension)
            }
        }
    }

    LaunchedEffect(uiState.error) {
        val err = uiState.error?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        viewModel.clearError()
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.clearSuccess()
            onBack()
        }
    }

    val isEditing = !personId.isNullOrBlank() || !uiState.existingPersonId.isNullOrBlank()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val genderOptions = listOf("male", "female")
    val relationshipOptions = listOf("family", "partner", "friend", "colleague", "other")
    val avatarCd = stringResource(R.string.field_avatar_cd)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(if (isEditing) R.string.edit_person_title else R.string.add_person_title),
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
                    verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .size(SizeTokens.avatarLg)
                            .clip(CircleShape)
                            .clickable(
                                enabled = !uiState.isUploadingAvatar,
                                role = Role.Button
                            ) {
                                imagePickerLauncher.launch("image/*")
                            }
                            .semantics { contentDescription = avatarCd }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                uiState.isUploadingAvatar -> {
                                    RemindMeLoadingIndicator(size = SizeTokens.iconXl)
                                }
                                !uiState.avatarUrl.isNullOrBlank() -> {
                                    AsyncImage(
                                        model = uiState.avatarUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                else -> {
                                    RemindMeIcon(
                                        iconRes = AppIcons.CameraAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        size = SizeTokens.iconXl
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(SpacingTokens.xs))

                    RemindMeTextField(
                        value = uiState.name,
                        onValueChange = viewModel::updateName,
                        label = stringResource(R.string.field_full_name)
                    )

                    RemindMeDateTile(
                        label = stringResource(R.string.field_birthdate),
                        value = uiState.birthdate,
                        placeholder = stringResource(R.string.field_birthdate_placeholder),
                        formatter = { it.format(dateFormatter) },
                        onClick = { showDatePicker = true }
                    )

                    RemindMePickerTile(
                        label = stringResource(R.string.field_gender),
                        value = localizedGenderLabel(uiState.gender),
                        onClick = { showGenderPicker = true }
                    )

                    RemindMePickerTile(
                        label = stringResource(R.string.field_relationship),
                        value = localizedRelationshipLabel(uiState.relationship),
                        onClick = { showRelationshipPicker = true }
                    )

                    AnimatedVisibility(
                        visible = uiState.relationship == "other",
                        enter = motion.expandContent(),
                        exit = motion.collapseContent()
                    ) {
                        RemindMeTextField(
                            value = uiState.customRelationship,
                            onValueChange = viewModel::updateCustomRelationship,
                            label = stringResource(R.string.field_custom_relationship)
                        )
                    }

                    RemindMeTextField(
                        value = uiState.notes,
                        onValueChange = viewModel::updateNotes,
                        label = stringResource(R.string.field_notes),
                        singleLine = false,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.sm))

                    Text(
                        text = stringResource(R.string.notif_prefs_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    NotificationPrefsEditor(
                        matrix = uiState.notificationPrefs,
                        onChanged = viewModel::updateNotificationPrefs,
                        targetDate = uiState.birthdate
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.sm))

                    RemindMePrimaryButton(
                        onClick = {
                            motion.performActionHaptic(haptic)
                            viewModel.savePerson()
                        },
                        enabled = !uiState.isLoading,
                        loading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditing) R.string.action_save_changes else R.string.add_person_title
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
            initialDate = uiState.birthdate,
            onDismissRequest = { showDatePicker = false },
            onDateTimeSelected = {
                viewModel.updateBirthdate(it)
                showDatePicker = false
            },
            dateOnly = true
        )
    }

    // Keep the edit form from accepting input before its saved values arrive.
    // Otherwise the asynchronous loadPerson response can overwrite a date (or
    // another field) the user just changed in the still-visible form.
    if (uiState.isLoading) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text(text = stringResource(R.string.status_please_wait)) },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    RemindMeLoadingIndicator(size = SizeTokens.iconLg)
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }

    if (showGenderPicker) {
        val labels = genderOptions.associateWith { localizedGenderLabel(it) }
        PickerBottomSheet(
            title = stringResource(R.string.dialog_select_gender),
            items = genderOptions,
            selectedItem = uiState.gender,
            itemLabel = { labels[it] ?: it },
            itemKey = { it },
            onSelect = viewModel::updateGender,
            onDismiss = { showGenderPicker = false }
        )
    }

    if (showRelationshipPicker) {
        val labels = relationshipOptions.associateWith { localizedRelationshipLabel(it) }
        PickerBottomSheet(
            title = stringResource(R.string.dialog_select_relationship),
            items = relationshipOptions,
            selectedItem = uiState.relationship,
            itemLabel = { labels[it] ?: it },
            itemKey = { it },
            onSelect = viewModel::updateRelationship,
            onDismiss = { showRelationshipPicker = false }
        )
    }
}

@Composable
private fun localizedGenderLabel(key: String): String = when (key) {
    "male" -> stringResource(R.string.gender_male)
    "female" -> stringResource(R.string.gender_female)
    else -> stringResource(R.string.gender_unspecified)
}
