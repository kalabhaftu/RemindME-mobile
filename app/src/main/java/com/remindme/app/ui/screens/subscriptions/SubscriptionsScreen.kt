package com.remindme.app.ui.screens.subscriptions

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.domain.models.ReminderItem
import com.remindme.app.services.LogoResolver
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout
import com.remindme.app.ui.designsystem.components.BrandLogoImage
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSkeletonList
import com.remindme.app.ui.designsystem.components.RemindMeSwipeToDeleteItem
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import com.remindme.app.ui.designsystem.tokens.localizedCycleLabel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun SubscriptionsScreen(
    viewModel: SubscriptionsViewModel = viewModel(),
    onNavigateToPreview: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val subscriptions by viewModel.sortedSubscriptions.collectAsStateWithLifecycle()
    val adaptive = rememberRemindMeAdaptiveLayout()
    val spacing = RemindMeThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect { viewModel.fetchSubscriptions(showLoading = false) }

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        viewModel.clearError()
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.fetchSubscriptions()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.fetchSubscriptions() }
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
                    if (uiState.isLoading && subscriptions.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "subs_loading") {
                            RemindMeSkeletonList()
                        }
                    } else if (subscriptions.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "subs_empty") {
                            RemindMeEmptyState(
                                illustrationRes = R.drawable.empty_subscriptions,
                                message = stringResource(R.string.subscriptions_empty)
                            )
                        }
                    } else {
                        items(subscriptions, key = { it.id }) { sub ->
                            RemindMeSwipeToDeleteItem(
                                onDelete = { viewModel.deleteSubscription(sub.id) }
                            ) {
                                SubscriptionRowCard(
                                    item = sub,
                                    onClick = { onNavigateToPreview(sub.id) }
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
private fun SubscriptionRowCard(
    item: ReminderItem,
    onClick: () -> Unit
) {
    val sub = item.subscription
    val renewalStr = sub?.renewalDate
    val logo = sub?.logoUrl
    val amount = sub?.billingAmount?.toString()
    val currency = sub?.billingCurrency ?: stringResource(R.string.sub_default_currency)
    val cycleLabel = localizedCycleLabel(sub?.cycle)
    val spacing = RemindMeThemeTokens.spacing
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d") }

    val days = remember(renewalStr) {
        if (renewalStr.isNullOrBlank()) 0
        else runCatching {
            val rd = LocalDate.parse(renewalStr.take(10))
            val today = LocalDate.now()
            var next = LocalDate.of(today.year, rd.monthValue, rd.dayOfMonth)
            if (next.isBefore(today)) {
                next = LocalDate.of(today.year + 1, rd.monthValue, rd.dayOfMonth)
            }
            ChronoUnit.DAYS.between(today, next).toInt()
        }.getOrDefault(0)
    }

    val renewalDateLabel = remember(renewalStr) {
        renewalStr?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { LocalDate.parse(raw.take(10)).format(dateFormatter) }.getOrNull()
        }
    }
    val renewsText = renewalDateLabel?.let { stringResource(R.string.subscriptions_renews_prefix, it) }
    val baseCycleAmount = if (amount != null) {
        stringResource(R.string.sub_amount_cycle_format, currency, amount, cycleLabel)
    } else {
        cycleLabel
    }
    val subtitle = if (renewsText != null) {
        stringResource(R.string.settings_appearance_summary_format, renewsText, baseCycleAmount)
    } else {
        baseCycleAmount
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
            BrandLogoImage(
                name = item.name,
                imageUrl = logo,
                size = SizeTokens.brandImageSize,
                fallbackImageUrls = LogoResolver.fallbackUrls(sub?.logoDomain)
            )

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
                Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(SpacingTokens.sm))

            RemindMeBadgePill(
                text = stringResource(R.string.subscriptions_days_short, days),
                containerColor = if (days <= 7) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (days <= 7) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
