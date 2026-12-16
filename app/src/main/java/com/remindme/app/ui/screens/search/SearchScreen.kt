package com.remindme.app.ui.screens.search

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
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import com.remindme.app.R
import com.remindme.app.domain.models.CategoryType
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel(),
    onItemClick: (String, CategoryType) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect(viewModel::refresh)

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.refresh()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.nav_search),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            AdaptiveCenteredContainer(maxWidth = SizeTokens.maxListWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenHorizontal, vertical = SpacingTokens.sm)
                ) {
                    RemindMeTextField(
                        value = uiState.query,
                        onValueChange = viewModel::updateQuery,
                        placeholder = stringResource(R.string.search_placeholder),
                        leadingIcon = {
                            RemindMeIcon(
                                iconRes = AppIcons.Search,
                                contentDescription = null,
                                size = SizeTokens.iconSm
                            )
                        },
                        trailingIcon = if (uiState.query.isNotEmpty()) {
                            {
                                RemindMeIconButton(
                                    onClick = { viewModel.updateQuery("") },
                                    iconRes = AppIcons.Close,
                                    contentDescription = stringResource(R.string.action_close)
                                )
                            }
                        } else null
                    )
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            RemindMePullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.weight(1f)
            ) {
                AdaptiveCenteredContainer(
                    maxWidth = SizeTokens.maxListWidth,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (!uiState.isLoading && uiState.results.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(SpacingTokens.lg),
                            contentAlignment = Alignment.Center
                        ) {
                            RemindMeEmptyState(
                                iconRes = AppIcons.Search,
                                message = if (uiState.query.isBlank()) {
                                    stringResource(R.string.search_prompt)
                                } else {
                                    stringResource(R.string.search_no_results, uiState.query)
                                }
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = spacing.screenHorizontal,
                                end = spacing.screenHorizontal,
                                top = SpacingTokens.sm,
                                bottom = SpacingTokens.xxxl
                            ),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                        ) {
                            items(uiState.results, key = { it.id }) { item ->
                                SearchResultCard(
                                    item = item,
                                    onClick = { onItemClick(item.id, item.category) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: ReminderItem,
    onClick: () -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    val (bg, fg, icon) = when (item.category) {
        CategoryType.PERSON -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            AppIcons.Person
        )
        CategoryType.SUBSCRIPTION -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            AppIcons.CreditCard
        )
        CategoryType.CUSTOM_HOLIDAY -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            AppIcons.CardGiftcard
        )
        CategoryType.TASK -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            AppIcons.Checklist
        )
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
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = com.remindme.app.ui.designsystem.tokens.localizedCategoryLabel(item.category),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!item.notes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                    Text(
                        text = item.notes,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            RemindMeIcon(
                iconRes = AppIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                size = SizeTokens.iconSm
            )
        }
    }
}
