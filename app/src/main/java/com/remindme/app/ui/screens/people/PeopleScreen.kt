package com.remindme.app.ui.screens.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedZodiacLabel
import com.remindme.app.ui.designsystem.components.PersonAvatar
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeFilterChipRow
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSkeletonList
import com.remindme.app.ui.designsystem.components.RemindMeSwipeToDeleteItem
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.lifecycle.RefreshOnReturnEffect
import com.remindme.app.utils.ComputedFields
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PeopleScreen(
    viewModel: PeopleViewModel = viewModel(),
    onNavigateToDetail: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val people by viewModel.filteredPeople.collectAsStateWithLifecycle()
    val adaptive = rememberRemindMeAdaptiveLayout()
    val spacing = RemindMeThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val retryLabel = stringResource(R.string.action_retry)

    RefreshOnReturnEffect { viewModel.fetchPeople(showLoading = false) }

    LaunchedEffect(uiState.error) {
        val err = uiState.error ?: return@LaunchedEffect
        val res = snackbarHostState.showSnackbar(
            message = err,
            actionLabel = retryLabel,
            withDismissAction = true
        )
        viewModel.clearError()
        if (res == SnackbarResult.ActionPerformed) {
            viewModel.fetchPeople()
        }
    }

    val closestLabel = stringResource(R.string.people_sort_closest)
    val azLabel = stringResource(R.string.people_sort_az)
    val ageLabel = stringResource(R.string.people_sort_age)
    val recentLabel = stringResource(R.string.people_sort_recent)

    Box(modifier = Modifier.fillMaxSize()) {
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.fetchPeople() }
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
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(),
                    contentPadding = PaddingValues(
                        start = spacing.screenHorizontal,
                        end = spacing.screenHorizontal,
                        top = SpacingTokens.lg,
                        bottom = spacing.listBottomPadding
                    ),
                    horizontalArrangement = Arrangement.spacedBy(spacing.itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "people_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
                            RemindMeTextField(
                                value = uiState.searchQuery,
                                onValueChange = viewModel::updateSearchQuery,
                                placeholder = stringResource(R.string.people_search_placeholder),
                                leadingIcon = {
                                    RemindMeIcon(
                                        iconRes = AppIcons.Search,
                                        contentDescription = null,
                                        size = SizeTokens.iconSm
                                    )
                                },
                                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                                    {
                                        RemindMeIconButton(
                                            onClick = { viewModel.updateSearchQuery("") },
                                            iconRes = AppIcons.Close,
                                            contentDescription = stringResource(R.string.action_close)
                                        )
                                    }
                                } else null
                            )

                            RemindMeFilterChipRow(
                                options = PeopleSort.entries,
                                selectedOption = uiState.sort,
                                labelProvider = { sort ->
                                    when (sort) {
                                        PeopleSort.DAYS_ASC -> closestLabel
                                        PeopleSort.NAME_ASC -> azLabel
                                        PeopleSort.AGE_DESC -> ageLabel
                                        PeopleSort.RECENT -> recentLabel
                                    }
                                },
                                onSelect = viewModel::updateSort
                            )
                        }
                    }

                    if (uiState.isLoading && people.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "people_loading") {
                            RemindMeSkeletonList()
                        }
                    } else if (people.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "people_empty") {
                            RemindMeEmptyState(
                                illustrationRes = R.drawable.empty_people,
                                message = stringResource(R.string.people_empty)
                            )
                        }
                    } else {
                        items(items = people, key = { it.id }) { person ->
                            RemindMeSwipeToDeleteItem(
                                onDelete = { viewModel.deletePerson(person.id) }
                            ) {
                                PersonCard(
                                    person = person,
                                    onClick = { onNavigateToDetail(person.id) }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonCard(
    person: ReminderItem,
    onClick: () -> Unit
) {
    val spacing = RemindMeThemeTokens.spacing
    val birthdate = remember(person.person?.birthdate) {
        person.person?.birthdate?.takeIf { it.isNotBlank() }?.let { raw ->
            runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
        }
    }
    val age = remember(birthdate) { birthdate?.let { ComputedFields.calculateAge(it) } }
    val days = remember(birthdate) { birthdate?.let { ComputedFields.calculateDaysToBirthday(it) } }
    val zodiac = remember(birthdate) { birthdate?.let { ComputedFields.getZodiacSign(it) } }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    val customRel = person.person?.customRelationship
    val relationshipLabel = if (!customRel.isNullOrBlank()) {
        customRel
    } else {
        localizedRelationshipLabel(person.person?.relationship ?: "other")
    }

    RemindMeInteractiveCard(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PersonAvatar(
                    name = person.name,
                    avatarUrl = person.person?.avatarUrl,
                    size = SizeTokens.avatarSm
                )
                Spacer(modifier = Modifier.width(SpacingTokens.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = relationshipLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                val countdownText = if (days != null) {
                    stringResource(R.string.people_days_count, days)
                } else {
                    stringResource(R.string.people_no_date)
                }
                RemindMeBadgePill(
                    text = countdownText,
                    containerColor = if (days != null && days <= 7) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (days != null && days <= 7) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
            }

            Spacer(modifier = Modifier.height(SpacingTokens.md))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
            ) {
                if (birthdate != null) {
                    PersonInfoChip(text = birthdate.format(dateFormatter))
                    if (age != null) {
                        PersonInfoChip(text = stringResource(R.string.people_age_format, age))
                    }
                    if (!zodiac.isNullOrBlank()) {
                        PersonInfoChip(text = localizedZodiacLabel(zodiac))
                    }
                } else {
                    PersonInfoChip(text = stringResource(R.string.people_no_birthdate))
                }
            }
        }
    }
}

@Composable
private fun PersonInfoChip(text: String) {
    RemindMeBadgePill(
        text = text,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
internal fun localizedRelationshipLabel(key: String): String = when (key) {
    "family" -> stringResource(R.string.rel_family)
    "partner" -> stringResource(R.string.rel_partner)
    "friend" -> stringResource(R.string.rel_friend)
    "colleague" -> stringResource(R.string.rel_colleague)
    else -> stringResource(R.string.rel_other)
}
