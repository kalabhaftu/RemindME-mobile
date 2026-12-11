package com.remindme.app.ui.screens.holidays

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.PickerBottomSheet
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeEmptyStateCompact
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSkeletonList
import com.remindme.app.ui.designsystem.components.RemindMeSwipeToDeleteItem
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HolidaysScreen(
    viewModel: HolidaysViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    var showCountryPicker by remember { mutableStateOf(false) }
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
        viewModel.clearError()
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.refresh()
        }
    }

    val selectedCountry = remember(uiState.countries, uiState.selectedCountry) {
        uiState.countries.find { it.countryCode == uiState.selectedCountry }
    }
    val selectedCountryName = selectedCountry?.name ?: uiState.selectedCountry
    val holidayFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy") }

    Box(modifier = Modifier.fillMaxSize()) {
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoadingCountries || uiState.isLoadingHolidays,
            onRefresh = { viewModel.refresh() }
        ) {
            AdaptiveCenteredContainer(
                maxWidth = SizeTokens.maxListWidth,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = spacing.screenHorizontal,
                        end = spacing.screenHorizontal,
                        top = SpacingTokens.lg,
                        bottom = spacing.listBottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                ) {
                    if (uiState.subscribedKeys.isNotEmpty()) {
                        item(key = "active_holidays_header") {
                            Text(
                                text = stringResource(R.string.holidays_active_section),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = SpacingTokens.xs)
                            )
                        }
                        items(uiState.subscribedKeys.toList(), key = { "subscribed-$it" }) { key ->
                            val parts = key.split("-")
                            val name = if (parts.size > 2) {
                                parts.subList(2, parts.size).joinToString("-")
                            } else {
                                key
                            }
                            RemindMeSwipeToDeleteItem(
                                onDelete = { viewModel.removeSubscribed(key) }
                            ) {
                                RemindMeCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(spacing.cardPadding),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RemindMeIcon(
                                            iconRes = AppIcons.CardGiftcard,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            size = SizeTokens.iconSm
                                        )
                                        Spacer(modifier = Modifier.width(SpacingTokens.md))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        RemindMeIconButton(
                                            onClick = { viewModel.removeSubscribed(key) },
                                            iconRes = AppIcons.Close,
                                            contentDescription = stringResource(R.string.action_remove),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "country_picker") {
                        RemindMePickerTile(
                            label = stringResource(R.string.holidays_country_label),
                            value = selectedCountryName,
                            onClick = { showCountryPicker = true },
                            leadingIcon = AppIcons.Public
                        )
                    }

                    item(key = "public_holidays_header") {
                        Spacer(modifier = Modifier.height(SpacingTokens.xs))
                        Text(
                            text = stringResource(R.string.holidays_public_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (uiState.isLoadingHolidays) {
                        item(key = "holidays_loading") {
                            RemindMeSkeletonList(count = 5)
                        }
                    } else if (uiState.holidays.isEmpty()) {
                        item(key = "holidays_empty") {
                            RemindMeEmptyStateCompact(
                                iconRes = AppIcons.CalendarToday,
                                message = stringResource(R.string.holidays_empty)
                            )
                        }
                    } else {
                        items(uiState.holidays, key = { "holiday-${it.holidayKey}" }) { holiday ->
                            val active = uiState.subscribedKeys.contains(holiday.holidayKey)
                            val toggling = uiState.togglingKey == holiday.holidayKey
                            val stateText = if (active) {
                                stringResource(R.string.holidays_subscribed)
                            } else {
                                stringResource(R.string.holidays_subscribe)
                            }
                            val formattedDate = remember(holiday.date) {
                                runCatching {
                                    LocalDate.parse(holiday.date).format(holidayFormatter)
                                }.getOrElse { holiday.date }
                            }

                            RemindMeInteractiveCard(
                                onClick = { if (!toggling) viewModel.toggleHoliday(holiday) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (active) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics(mergeDescendants = true) {
                                        role = Role.Switch
                                        selected = active
                                        stateDescription = stateText
                                    }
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
                                                if (active) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceContainerHigh
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        RemindMeIcon(
                                            iconRes = AppIcons.CardGiftcard,
                                            contentDescription = null,
                                            tint = if (active) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            size = SizeTokens.iconSm
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(SpacingTokens.md))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = holiday.localName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                                        Text(
                                            text = formattedDate,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                                    if (toggling) {
                                        RemindMeLoadingIndicator(size = SizeTokens.iconLg)
                                    } else {
                                        RemindMeIcon(
                                            iconRes = if (active) AppIcons.CheckCircle else AppIcons.AddCircle,
                                            contentDescription = if (active) {
                                                stringResource(R.string.holidays_subscribed)
                                            } else {
                                                stringResource(R.string.holidays_subscribe)
                                            },
                                            tint = if (active) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            size = SizeTokens.iconLg
                                        )
                                    }
                                }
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

    if (showCountryPicker) {
        PickerBottomSheet(
            title = stringResource(R.string.holidays_select_country),
            items = uiState.countries,
            selectedItem = selectedCountry,
            itemLabel = { it.name },
            itemKey = { it.countryCode },
            searchable = true,
            searchPlaceholder = stringResource(R.string.holidays_search_country),
            onSelect = { viewModel.selectCountry(it.countryCode) },
            onDismiss = { showCountryPicker = false }
        )
    }
}
