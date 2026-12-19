package com.remindme.app.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.graphics.ColorUtils
import androidx.compose.ui.text.style.TextOverflow
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.theme.accessibleContentColor
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.PersonAvatar
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeSectionCard
import com.remindme.app.ui.designsystem.components.RemindMeSwitchRow
import com.remindme.app.ui.designsystem.components.RemindMeTonalButton
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.AppearancePreferencesRepository
import com.remindme.app.ui.preferences.ColorPalettePreset
import com.remindme.app.ui.preferences.ContentDensity
import com.remindme.app.ui.preferences.CuratedAccentSeeds
import com.remindme.app.ui.preferences.LocalAppearancePreferencesRepository
import com.remindme.app.ui.preferences.MotionPreference
import com.remindme.app.ui.preferences.ThemeMode
import com.remindme.app.ui.preferences.ThemeVariant
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val repo = LocalAppearancePreferencesRepository.current
        ?: remember(context) { AppearancePreferencesRepository(context.applicationContext) }
    val preferences = RemindMeThemeTokens.preferences
    val spacing = RemindMeThemeTokens.spacing
    val motion = RemindMeThemeTokens.motion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val restoredMessage = stringResource(R.string.appearance_restored_message)
    val dynamicSupported = remember { AppearancePreferencesRepository.isDynamicColorSupported() }

    val initialHue = remember(preferences.customAccentArgb) {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(preferences.customAccentArgb.toInt(), hsl)
        hsl[0]
    }
    var sliderHue by remember(initialHue) { mutableFloatStateOf(initialHue) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState, isError = false) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.appearance_title),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        AdaptiveCenteredContainer(
            maxWidth = SizeTokens.maxListWidth,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = spacing.screenHorizontal,
                    vertical = SpacingTokens.lg
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.sectionSpacing)
            ) {
                item(key = "live_preview") {
                    AppearanceLivePreviewCard()
                }

                item(key = "theme_mode") {
                    RemindMeSectionCard(
                        title = stringResource(R.string.appearance_theme_mode_section)
                    ) {
                        val modes = listOf(
                            ThemeMode.SYSTEM to stringResource(R.string.appearance_mode_system),
                            ThemeMode.LIGHT to stringResource(R.string.appearance_mode_light),
                            ThemeMode.DARK to stringResource(R.string.appearance_mode_dark),
                            ThemeMode.AMOLED to stringResource(R.string.appearance_mode_amoled)
                        )
                        val isLargeFont = LocalDensity.current.fontScale >= 1.5f
                        Column(
                            modifier = Modifier.selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                        ) {
                            if (isLargeFont) {
                                modes.forEach { (mode, label) ->
                                    val isSelected = preferences.themeMode == mode
                                    ChoiceChipCard(
                                        label = label,
                                        selected = isSelected,
                                        onClick = {
                                            motion.performSelectionHaptic(haptic)
                                            scope.launch { repo.setThemeMode(mode) }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                modes.chunked(2).forEach { rowModes ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                                    ) {
                                        rowModes.forEach { (mode, label) ->
                                            val isSelected = preferences.themeMode == mode
                                            ChoiceChipCard(
                                                label = label,
                                                selected = isSelected,
                                                onClick = {
                                                    motion.performSelectionHaptic(haptic)
                                                    scope.launch { repo.setThemeMode(mode) }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "color_palette") {
                    RemindMeSectionCard(
                        title = stringResource(R.string.appearance_color_section)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
                            RemindMeSwitchRow(
                                title = stringResource(R.string.appearance_dynamic_title),
                                subtitle = if (dynamicSupported) {
                                    stringResource(R.string.appearance_dynamic_desc)
                                } else {
                                    stringResource(R.string.appearance_dynamic_unavailable)
                                },
                                checked = preferences.useDynamicColor && dynamicSupported,
                                enabled = dynamicSupported,
                                onCheckedChange = { enabled ->
                                    motion.performSelectionHaptic(haptic)
                                    scope.launch { repo.setUseDynamicColor(enabled) }
                                }
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = stringResource(R.string.appearance_curated_themes),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            val curatedPresets = listOf(
                                ColorPalettePreset.COBALT to stringResource(R.string.appearance_preset_cobalt),
                                ColorPalettePreset.SAGE to stringResource(R.string.appearance_preset_sage),
                                ColorPalettePreset.TERRACOTTA to stringResource(R.string.appearance_preset_terracotta),
                                ColorPalettePreset.VIOLET to stringResource(R.string.appearance_preset_violet),
                                ColorPalettePreset.OCEAN to stringResource(R.string.appearance_preset_ocean)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                                curatedPresets.chunked(2).forEach { rowPresets ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                                    ) {
                                        rowPresets.forEach { (preset, label) ->
                                            val isSelected = !preferences.useDynamicColor &&
                                                preferences.themeVariant == null &&
                                                preferences.colorPalette == preset
                                            CuratedThemeSwatchTile(
                                                label = label,
                                                swatchColor = Color(preset.previewArgb.toInt()),
                                                selected = isSelected,
                                                onClick = {
                                                    motion.performSelectionHaptic(haptic)
                                                    scope.launch { repo.setColorPalette(preset) }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowPresets.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = stringResource(R.string.appearance_material_variants),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                                verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
                            ) {
                                ThemeVariant.entries.forEach { variant ->
                                    val selected = !preferences.useDynamicColor &&
                                        preferences.themeVariant == variant
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            motion.performSelectionHaptic(haptic)
                                            scope.launch { repo.setThemeVariant(variant) }
                                        },
                                        label = { Text(variant.displayName) }
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text(
                                text = stringResource(R.string.appearance_custom_accent),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                                verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                            ) {
                                CuratedAccentSeeds.forEach { seed ->
                                    val isSelected = !preferences.useDynamicColor &&
                                        preferences.themeVariant == null &&
                                        preferences.colorPalette == ColorPalettePreset.CUSTOM &&
                                        preferences.customAccentArgb == seed.argb
                                    val seedName = stringResource(seed.labelRes)
                                    val cd = stringResource(R.string.appearance_swatch_cd, seedName)
                                    AccentSeedCircle(
                                        color = Color(seed.argb.toInt()),
                                        selected = isSelected,
                                        contentDescription = cd,
                                        onClick = {
                                            motion.performSelectionHaptic(haptic)
                                            scope.launch { repo.setCustomAccentArgb(seed.argb) }
                                        }
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.appearance_custom_hue),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(SizeTokens.iconLg)
                                            .clip(CircleShape)
                                            .background(Color.hsl(sliderHue, 0.72f, 0.46f))
                                            .border(
                                                SizeTokens.borderHairline,
                                                MaterialTheme.colorScheme.outlineVariant,
                                                CircleShape
                                            )
                                    )
                                }
                                val hueSliderCd = stringResource(
                                    R.string.appearance_custom_hue_cd,
                                    sliderHue.toInt()
                                )
                                Slider(
                                    value = sliderHue,
                                    onValueChange = { hue -> sliderHue = hue },
                                    valueRange = 0f..360f,
                                    modifier = Modifier.semantics { contentDescription = hueSliderCd },
                                    onValueChangeFinished = {
                                        val selectedColor = Color.hsl(sliderHue, 0.72f, 0.46f)
                                        val argb = 0xFF000000L or (selectedColor.toArgb().toLong() and 0x00FFFFFFL)
                                        scope.launch { repo.setCustomAccentArgb(argb) }
                                    }
                                )
                            }
                        }
                    }
                }

                item(key = "layout_density") {
                    RemindMeSectionCard(
                        title = stringResource(R.string.appearance_density_section)
                    ) {
                        Column(
                            modifier = Modifier.selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                        ) {
                            DensityOptionRow(
                                title = stringResource(R.string.appearance_density_standard),
                                description = stringResource(R.string.appearance_density_standard_desc),
                                selected = preferences.contentDensity == ContentDensity.STANDARD,
                                onClick = {
                                    motion.performSelectionHaptic(haptic)
                                    scope.launch { repo.setContentDensity(ContentDensity.STANDARD) }
                                }
                            )
                            DensityOptionRow(
                                title = stringResource(R.string.appearance_density_compact),
                                description = stringResource(R.string.appearance_density_compact_desc),
                                selected = preferences.contentDensity == ContentDensity.COMPACT,
                                onClick = {
                                    motion.performSelectionHaptic(haptic)
                                    scope.launch { repo.setContentDensity(ContentDensity.COMPACT) }
                                }
                            )
                        }
                    }
                }

                item(key = "motion_preferences") {
                    RemindMeSectionCard(
                        title = stringResource(R.string.appearance_motion_section)
                    ) {
                        Column(
                            modifier = Modifier.selectableGroup(),
                            verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
                        ) {
                            val motionOptions = listOf(
                                MotionPreference.FOLLOW_SYSTEM to stringResource(R.string.appearance_motion_follow_system),
                                MotionPreference.EXPRESSIVE to stringResource(R.string.appearance_motion_expressive),
                                MotionPreference.REDUCED to stringResource(R.string.appearance_motion_reduced),
                                MotionPreference.OFF to stringResource(R.string.appearance_motion_off)
                            )
                            motionOptions.forEach { (pref, label) ->
                                val isSelected = preferences.motionPreference == pref
                                Surface(
                                    onClick = {
                                        motion.performSelectionHaptic(haptic)
                                        scope.launch { repo.setMotionPreference(pref) }
                                    },
                                    shape = ShapeTokens.medium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
                                        .semantics(mergeDescendants = true) {
                                            role = Role.RadioButton
                                            selected = isSelected
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = null
                                        )
                                        Spacer(modifier = Modifier.width(SpacingTokens.sm))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = SpacingTokens.xs),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            RemindMeSwitchRow(
                                title = stringResource(R.string.appearance_disable_nonessential),
                                subtitle = stringResource(R.string.appearance_disable_nonessential_desc),
                                checked = preferences.disableNonEssentialAnimations,
                                onCheckedChange = { disabled ->
                                    motion.performSelectionHaptic(haptic)
                                    scope.launch { repo.setDisableNonEssentialAnimations(disabled) }
                                }
                            )
                        }
                    }
                }

                item(key = "restore_defaults") {
                    RemindMeTonalButton(
                        onClick = {
                            motion.performActionHaptic(haptic)
                            scope.launch {
                                repo.resetToDefaults()
                                snackbarHostState.showSnackbar(restoredMessage)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RemindMeIcon(
                            iconRes = AppIcons.Refresh,
                            contentDescription = null,
                            size = SizeTokens.iconSm
                        )
                        Spacer(modifier = Modifier.width(SpacingTokens.sm))
                        Text(text = stringResource(R.string.appearance_restore_defaults))
                    }
                    Spacer(modifier = Modifier.height(SpacingTokens.xxl))
                }
            }
        }
    }
}

@Composable
fun ThemeSelectorScreen(onBack: () -> Unit) {
    AppearanceSettingsScreen(onBack = onBack)
}

@Composable
private fun AppearanceLivePreviewCard() {
    val spacing = RemindMeThemeTokens.spacing
    RemindMeSectionCard(
        title = stringResource(R.string.appearance_preview_title)
    ) {
        RemindMeCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.cardPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PersonAvatar(
                    name = stringResource(R.string.appearance_preview_sample_name),
                    avatarUrl = null,
                    size = SizeTokens.avatarSm
                )
                Spacer(modifier = Modifier.width(SpacingTokens.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.appearance_preview_sample_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.appearance_preview_sample_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(SpacingTokens.xs))
                    RemindMeBadgePill(
                        text = stringResource(R.string.appearance_preview_sample_chip),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun ChoiceChipCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemindMeInteractiveCard(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        ),
        border = if (selected) {
            BorderStroke(SizeTokens.borderSelected, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = modifier
            .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                this.selected = selected
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
                .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.md),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                RemindMeIcon(
                    iconRes = AppIcons.Check,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = SpacingTokens.xs),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = SizeTokens.iconXs
                )
            }
            Text(
                text = label,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CuratedThemeSwatchTile(
    label: String,
    swatchColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = ShapeTokens.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = if (selected) {
            BorderStroke(SizeTokens.borderSelected, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                this.selected = selected
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
                .padding(horizontal = SpacingTokens.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.iconMd)
                    .clip(CircleShape)
                    .background(swatchColor),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    RemindMeIcon(
                        iconRes = AppIcons.Check,
                        contentDescription = null,
                        tint = accessibleContentColor(swatchColor),
                        size = SpacingTokens.md
                    )
                }
            }
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun AccentSeedCircle(
    color: Color,
    selected: Boolean,
    contentDescription: String,
    onClick: () -> Unit
) {
    val checkTint = remember(color) { accessibleContentColor(color) }
    Box(
        modifier = Modifier
            .size(SizeTokens.minTouchTarget)
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                this.selected = selected
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) SizeTokens.swatchSelected else SizeTokens.swatchDefault)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (selected) {
                        Modifier.border(SizeTokens.borderFocus, MaterialTheme.colorScheme.onSurface, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                RemindMeIcon(
                    iconRes = AppIcons.Check,
                    contentDescription = null,
                    tint = checkTint,
                    size = SizeTokens.iconXs
                )
            }
        }
    }
}

@Composable
private fun DensityOptionRow(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = ShapeTokens.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = SizeTokens.minTouchTarget)
            .semantics(mergeDescendants = true) {
                role = Role.RadioButton
                this.selected = selected
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = null)
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
