package com.remindme.app.ui.screens.peopledetail

import android.app.Application
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedZodiacLabel
import com.remindme.app.ui.designsystem.components.PersonAvatar
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeConfirmDialog
import com.remindme.app.ui.designsystem.components.RemindMeEmptyState
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMePullToRefreshBox
import com.remindme.app.ui.designsystem.components.RemindMeSectionCard
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.screens.people.localizedRelationshipLabel
import com.remindme.app.utils.ComputedFields
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    personId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit
) {
    val context = LocalContext.current
    val viewModel: PersonDetailViewModel = viewModel(
        key = "person-detail-$personId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PersonDetailViewModel(personId, context.applicationContext as Application) as T
            }
        }
    )

    LaunchedEffect(personId) {
        viewModel.loadPerson()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, personId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPerson()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RemindMeTopAppBar(
                title = uiState.person?.name ?: stringResource(R.string.person_detail_title),
                onBack = onBack,
                actions = {
                    if (uiState.person != null) {
                        RemindMeIconButton(
                            onClick = { onEdit(personId) },
                            iconRes = AppIcons.Edit,
                            contentDescription = stringResource(R.string.action_edit)
                        )
                        RemindMeIconButton(
                            onClick = { showDeleteConfirm = true },
                            iconRes = AppIcons.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        RemindMePullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { viewModel.loadPerson() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val person = uiState.person
            if (uiState.isLoading && person == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    RemindMeLoadingIndicator(contained = true, size = SizeTokens.iconHero)
                }
            } else if (person == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    RemindMeEmptyState(
                        iconRes = AppIcons.Person,
                        message = stringResource(R.string.person_unavailable)
                    )
                }
            } else {
                val birthdate = remember(person.person?.birthdate) {
                    person.person?.birthdate?.takeIf { it.isNotBlank() }?.let { raw ->
                        runCatching { LocalDate.parse(raw.take(10)) }.getOrNull()
                    }
                }
                val age = remember(birthdate) { birthdate?.let { ComputedFields.calculateAge(it) } }
                val days = remember(birthdate) { birthdate?.let { ComputedFields.calculateDaysToBirthday(it) } }
                val zodiac = remember(birthdate) { birthdate?.let { ComputedFields.getZodiacSign(it) } }
                val dateFormatter = remember { DateTimeFormatter.ofPattern("MMMM d, yyyy") }

                val genderKey = person.person?.gender ?: "unspecified"
                val relKey = person.person?.relationship ?: "other"
                val customRel = person.person?.customRelationship
                val displayRel = if (!customRel.isNullOrBlank()) customRel else localizedRelationshipLabel(relKey)

                AdaptiveCenteredContainer(
                    maxWidth = SizeTokens.maxListWidth,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(
                                horizontal = spacing.screenHorizontal,
                                vertical = SpacingTokens.lg
                            ),
                        verticalArrangement = Arrangement.spacedBy(spacing.sectionSpacing)
                    ) {
                        RemindMeCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(spacing.cardPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PersonAvatar(
                                    name = person.name,
                                    avatarUrl = person.person?.avatarUrl,
                                    size = SizeTokens.avatarLg
                                )
                                Spacer(modifier = Modifier.width(SpacingTokens.lg))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = person.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (birthdate != null) {
                                        Spacer(modifier = Modifier.height(SpacingTokens.xs))
                                        Text(
                                            text = birthdate.format(dateFormatter),
                                            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(SpacingTokens.sm))
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
                                        verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
                                    ) {
                                        RemindMeBadgePill(text = displayRel)
                                        if (genderKey == "male" || genderKey == "female") {
                                            RemindMeBadgePill(
                                                text = if (genderKey == "male") {
                                                    stringResource(R.string.gender_male)
                                                } else {
                                                    stringResource(R.string.gender_female)
                                                },
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val isLargeFont = LocalDensity.current.fontScale >= 1.6f
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)) {
                            if (days != null || age != null) {
                                if (isLargeFont) {
                                    if (days != null) {
                                        PersonMetricTile(
                                            label = stringResource(R.string.person_detail_days_to_birthday),
                                            value = days.toString(),
                                            iconRes = AppIcons.Cake,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (age != null) {
                                        PersonMetricTile(
                                            label = stringResource(R.string.person_detail_age),
                                            value = age.toString(),
                                            iconRes = AppIcons.CalendarToday,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                                    ) {
                                        if (days != null) {
                                            PersonMetricTile(
                                                label = stringResource(R.string.person_detail_days_to_birthday),
                                                value = days.toString(),
                                                iconRes = AppIcons.Cake,
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (age != null) {
                                            PersonMetricTile(
                                                label = stringResource(R.string.person_detail_age),
                                                value = age.toString(),
                                                iconRes = AppIcons.CalendarToday,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }

                            if (isLargeFont) {
                                if (!zodiac.isNullOrBlank()) {
                                    PersonMetricTile(
                                        label = stringResource(R.string.person_detail_zodiac),
                                        value = localizedZodiacLabel(zodiac),
                                        iconRes = AppIcons.Activity,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                PersonMetricTile(
                                    label = stringResource(R.string.person_detail_relationship),
                                    value = displayRel,
                                    iconRes = AppIcons.People,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                                ) {
                                    if (!zodiac.isNullOrBlank()) {
                                        PersonMetricTile(
                                            label = stringResource(R.string.person_detail_zodiac),
                                            value = localizedZodiacLabel(zodiac),
                                            iconRes = AppIcons.Activity,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    PersonMetricTile(
                                        label = stringResource(R.string.person_detail_relationship),
                                        value = displayRel,
                                        iconRes = AppIcons.People,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (!person.notes.isNullOrBlank()) {
                            RemindMeSectionCard(
                                title = stringResource(R.string.person_detail_notes),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = person.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && uiState.person != null) {
        RemindMeConfirmDialog(
            title = stringResource(R.string.person_delete_title, uiState.person!!.name),
            message = stringResource(R.string.person_delete_body),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            iconRes = AppIcons.Delete,
            onConfirm = {
                showDeleteConfirm = false
                viewModel.deletePerson()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun PersonMetricTile(
    label: String,
    value: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val spacing = RemindMeThemeTokens.spacing
    RemindMeCard(
        modifier = modifier
            .defaultMinSize(minHeight = SizeTokens.controlMinHeight())
            .semantics(mergeDescendants = true) {},
        containerColor = containerColor,
        contentColor = contentColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RemindMeIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.78f),
                    size = SizeTokens.iconXs
                )
                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SizeTokens.controlMinHeight() = RemindMeThemeTokens.spacing.controlMinHeight
