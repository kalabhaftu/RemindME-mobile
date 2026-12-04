package com.remindme.app.ui.screens.add

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.services.LogoResolver
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.components.BrandLogoImage
import com.remindme.app.ui.designsystem.components.NotificationPrefsEditor
import com.remindme.app.ui.designsystem.components.PickerBottomSheet
import com.remindme.app.ui.designsystem.components.RemindMeDateTile
import com.remindme.app.ui.designsystem.components.RemindMeDateTimePickerDialog
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSubscriptionScreen(
    subscriptionId: String? = null,
    initialName: String? = null,
    initialNotes: String? = null,
    viewModel: AddSubscriptionViewModel = viewModel(
        key = subscriptionId?.let { "edit-subscription-$it" }
            ?: "add-subscription-${initialName.orEmpty()}-${initialNotes.orEmpty()}"
    ),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showCyclePicker by remember { mutableStateOf(false) }

    LaunchedEffect(subscriptionId, initialName, initialNotes) {
        if (subscriptionId == null) {
            viewModel.resetForNewSubscription(initialName = initialName, initialNotes = initialNotes)
        } else {
            viewModel.loadSubscription(subscriptionId)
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
            onBack()
        }
    }

    val isEditing = !subscriptionId.isNullOrBlank() || !uiState.existingSubscriptionId.isNullOrBlank()
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val currencies = listOf("USD", "EUR", "GBP")
    val cycles = listOf("weekly", "monthly", "yearly")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(
                    if (isEditing) R.string.edit_subscription_title else R.string.add_subscription_title
                ),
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
                        label = stringResource(R.string.field_service_name)
                    )

                    AnimatedVisibility(
                        visible = uiState.isResolvingLogo || uiState.logoSearchResults.isNotEmpty() ||
                            uiState.logoSearchCompleted || uiState.logoUrl != null || uiState.logoDomain != null,
                        enter = motion.expandContent(),
                        exit = motion.collapseContent()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
                            if (uiState.isResolvingLogo) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RemindMeLoadingIndicator(size = SizeTokens.iconSm)
                                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                                    Text(
                                        text = stringResource(R.string.logo_fetching),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (uiState.logoSearchResults.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.logo_choose_match),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            uiState.logoSearchResults.forEach { result ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(ShapeTokens.medium)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .clickable { viewModel.selectLogo(result) }
                                        .padding(SpacingTokens.sm),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    BrandLogoImage(
                                        name = result.name,
                                        imageUrl = result.iconUrl,
                                        size = SizeTokens.avatarSm
                                    )
                                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                                    Column {
                                        Text(result.name, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            result.domain,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (uiState.logoSearchCompleted && uiState.logoSearchResults.isEmpty()) {
                                Text(
                                    text = stringResource(
                                        if (LogoResolver.isConfigured) R.string.logo_search_no_results
                                        else R.string.logo_search_not_configured
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (!uiState.isResolvingLogo && uiState.logoSearchResults.isEmpty() &&
                                (uiState.logoUrl != null || uiState.logoDomain != null)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = SpacingTokens.xxs)
                                ) {
                                    BrandLogoImage(
                                        name = uiState.name,
                                        imageUrl = uiState.logoUrl,
                                        size = SizeTokens.avatarSm,
                                        fallbackImageUrls = uiState.logoCandidates.drop(1),
                                        onLogoLoaded = viewModel::markLogoLoaded,
                                        onAllLogosFailed = viewModel::markLogoFailed
                                    )
                                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                                Text(
                                    text = stringResource(
                                        if (uiState.logoUrl != null) R.string.logo_preview
                                        else R.string.logo_unavailable
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                }
                            }
                        }
                    }

                    RemindMeDateTile(
                        label = stringResource(R.string.field_renewal_date),
                        value = uiState.renewalDate,
                        placeholder = stringResource(R.string.field_renewal_date_placeholder),
                        formatter = { it.format(dateFormatter) },
                        onClick = { showDatePicker = true }
                    )

                    val stackAmountCurrency = LocalDensity.current.fontScale >= 1.4f
                    if (stackAmountCurrency) {
                        RemindMeTextField(
                            value = uiState.amount,
                            onValueChange = viewModel::updateAmount,
                            label = stringResource(R.string.field_amount),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        RemindMePickerTile(
                            label = stringResource(R.string.field_currency),
                            value = uiState.currency,
                            onClick = { showCurrencyPicker = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(SizeTokens.pickerTileHeight),
                            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RemindMeTextField(
                                value = uiState.amount,
                                onValueChange = viewModel::updateAmount,
                                label = stringResource(R.string.field_amount),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1.6f)
                                    .height(SizeTokens.pickerTileHeight)
                            )
                            RemindMePickerTile(
                                label = stringResource(R.string.field_currency),
                                value = uiState.currency,
                                onClick = { showCurrencyPicker = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(SizeTokens.pickerTileHeight)
                            )
                        }
                    }

                    RemindMePickerTile(
                        label = stringResource(R.string.field_billing_cycle),
                        value = localizedCycleLabel(uiState.cycle),
                        onClick = { showCyclePicker = true }
                    )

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
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    NotificationPrefsEditor(
                        matrix = uiState.notificationPrefs,
                        onChanged = viewModel::updateNotificationPrefs,
                        targetDate = uiState.renewalDate
                    )

                    Spacer(modifier = Modifier.height(SpacingTokens.sm))

                    RemindMePrimaryButton(
                        onClick = {
                            motion.performActionHaptic(haptic)
                            viewModel.saveSubscription()
                        },
                        enabled = !uiState.isLoading,
                        loading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                if (isEditing) R.string.action_save_changes else R.string.add_subscription_title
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
            initialDate = uiState.renewalDate,
            onDismissRequest = { showDatePicker = false },
            onDateTimeSelected = {
                viewModel.updateRenewalDate(it)
                showDatePicker = false
            },
            dateOnly = true
        )
    }

    if (showCurrencyPicker) {
        PickerBottomSheet(
            title = stringResource(R.string.dialog_select_currency),
            items = currencies,
            selectedItem = uiState.currency,
            itemLabel = { it },
            itemKey = { it },
            onSelect = viewModel::updateCurrency,
            onDismiss = { showCurrencyPicker = false }
        )
    }

    if (showCyclePicker) {
        val labels = cycles.associateWith { localizedCycleLabel(it) }
        PickerBottomSheet(
            title = stringResource(R.string.dialog_select_cycle),
            items = cycles,
            selectedItem = uiState.cycle,
            itemLabel = { labels[it] ?: it },
            itemKey = { it },
            onSelect = viewModel::updateCycle,
            onDismiss = { showCyclePicker = false }
        )
    }
}

@Composable
private fun localizedCycleLabel(cycle: String): String = when (cycle) {
    "weekly" -> stringResource(R.string.field_cycle_weekly)
    "monthly" -> stringResource(R.string.field_cycle_monthly)
    "yearly" -> stringResource(R.string.field_cycle_yearly)
    else -> cycle.replaceFirstChar { it.uppercaseChar() }
}
