package com.remindme.app.ui.screens.templates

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.PickerBottomSheet
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeModalSheet
import com.remindme.app.ui.designsystem.components.RemindMeOutlinedButton
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    viewModel: TemplatesViewModel = viewModel(),
    onApplyTemplate: (ReminderTemplate) -> Unit,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    var showCreate by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    RefreshOnReturnEffect { viewModel.loadTemplates() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.nav_templates),
                onBack = onBack,
                actions = {
                    RemindMeIconButton(
                        onClick = { showCreate = true },
                        iconRes = AppIcons.Add,
                        contentDescription = stringResource(R.string.templates_add_cd)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            RemindMePullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { viewModel.loadTemplates() },
                modifier = Modifier.weight(1f)
            ) {
                AdaptiveCenteredContainer(
                    maxWidth = SizeTokens.maxListWidth,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!uiState.isLoading && uiState.templates.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            RemindMeEmptyState(
                                iconRes = AppIcons.Book,
                                message = stringResource(R.string.templates_empty),
                                actionLabel = stringResource(R.string.templates_add_cd),
                                onAction = { showCreate = true }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = spacing.screenHorizontal,
                                end = spacing.screenHorizontal,
                                top = SpacingTokens.lg,
                                bottom = SpacingTokens.xxxl
                            ),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                        ) {
                            items(uiState.templates, key = { it.id }) { template ->
                                TemplateRowCard(
                                    template = template,
                                    onApply = { onApplyTemplate(template) },
                                    onDelete = { viewModel.deleteTemplate(template.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateTemplateSheet(
            onClose = { showCreate = false },
            onCreate = { name, category, notes ->
                viewModel.createTemplate(name, category, notes)
                showCreate = false
            }
        )
    }
}

@Composable
private fun TemplateRowCard(
    template: ReminderTemplate,
    onApply: () -> Unit,
    onDelete: () -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    val (bg, fg, icon) = when (template.category) {
        "person" -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            AppIcons.Person
        )
        "subscription" -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            AppIcons.CreditCard
        )
        "custom_holiday" -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            AppIcons.CardGiftcard
        )
        else -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            AppIcons.Checklist
        )
    }

    RemindMeInteractiveCard(
        onClick = onApply,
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
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = icon,
                    contentDescription = null,
                    tint = fg,
                    size = SizeTokens.iconSm
                )
            }
            Spacer(modifier = Modifier.width(SpacingTokens.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                val freq = template.recurrence_frequency?.let {
                    com.remindme.app.ui.designsystem.tokens.localizedRecurrenceLabel(it)
                } ?: stringResource(R.string.template_recurrence_none)
                val catLabel = localizedTemplateCategory(template.category)
                Text(
                    text = stringResource(R.string.template_subtitle_format, catLabel, freq),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            RemindMeIconButton(
                onClick = onDelete,
                iconRes = AppIcons.Delete,
                contentDescription = stringResource(R.string.action_delete),
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun CreateTemplateSheet(
    onClose: () -> Unit,
    onCreate: (String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("task") }
    var showCategoryPicker by remember { mutableStateOf(false) }
    val categories = listOf("task", "person", "subscription", "custom_holiday")

    RemindMeModalSheet(
        title = stringResource(R.string.templates_create_title),
        onDismiss = onClose
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)
        ) {
            RemindMeTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.field_name),
                placeholder = stringResource(R.string.templates_name_placeholder)
            )

            RemindMePickerTile(
                label = stringResource(R.string.templates_category_label),
                value = localizedTemplateCategory(category),
                onClick = { showCategoryPicker = true }
            )

            RemindMeTextField(
                value = notes,
                onValueChange = { notes = it },
                label = stringResource(R.string.field_notes),
                placeholder = stringResource(R.string.templates_notes_placeholder),
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(SpacingTokens.xs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md)
            ) {
                RemindMeOutlinedButton(
                    onClick = onClose,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
                RemindMePrimaryButton(
                    onClick = { onCreate(name, category, notes.takeIf { it.isNotBlank() }) },
                    enabled = name.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.action_create))
                }
            }
        }
    }

    if (showCategoryPicker) {
        val labels = categories.associateWith { localizedTemplateCategory(it) }
        PickerBottomSheet(
            title = stringResource(R.string.templates_category_label),
            items = categories,
            selectedItem = category,
            itemLabel = { labels[it] ?: it },
            itemKey = { it },
            onSelect = { category = it },
            onDismiss = { showCategoryPicker = false }
        )
    }
}

@Composable
private fun localizedTemplateCategory(category: String): String = when (category.lowercase()) {
    "person" -> stringResource(R.string.template_cat_person)
    "subscription" -> stringResource(R.string.template_cat_subscription)
    "custom_holiday" -> stringResource(R.string.template_cat_holiday)
    else -> stringResource(R.string.template_cat_task)
}
