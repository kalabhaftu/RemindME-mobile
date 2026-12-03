package com.remindme.app.ui.screens.settings

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.remindme.app.BuildConfig
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.localizedChannelLabel
import com.remindme.app.ui.designsystem.tokens.localizedDeliveryStatusLabel
import com.remindme.app.ui.designsystem.components.PickerBottomSheet
import com.remindme.app.ui.designsystem.components.RemindMeBadgePill
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeConfirmDialog
import com.remindme.app.ui.designsystem.components.RemindMeDestructiveButton
import com.remindme.app.ui.designsystem.components.RemindMeErrorSnackbarHost
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeIconButton
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeLoadingIndicator
import com.remindme.app.ui.designsystem.components.RemindMeOutlinedButton
import com.remindme.app.ui.designsystem.components.RemindMePickerTile
import com.remindme.app.ui.designsystem.components.RemindMePrimaryButton
import com.remindme.app.ui.designsystem.components.RemindMeSectionCard
import com.remindme.app.ui.designsystem.components.RemindMeSwitchRow
import com.remindme.app.ui.designsystem.components.RemindMeTextButton
import com.remindme.app.ui.designsystem.components.RemindMeTextField
import com.remindme.app.ui.designsystem.components.RemindMeTonalButton
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.theme.tabularNumbers
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.AppearancePreferencesRepository
import com.remindme.app.ui.preferences.ColorPalettePreset
import com.remindme.app.ui.preferences.ThemeMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(),
    onNavigateHome: () -> Unit,
    onNavigateToLogin: () -> Unit = onNavigateHome,
    onNavigateToThemeSelector: () -> Unit,
    onNavigateToNotificationHelp: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = RemindMeThemeTokens.spacing
    val snackbarHostState = remember { SnackbarHostState() }
    val hasError = uiState.error != null

    LaunchedEffect(uiState.message, uiState.error) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { RemindMeErrorSnackbarHost(hostState = snackbarHostState, isError = hasError) },
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.nav_settings),
                onBack = onNavigateHome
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
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(
                    horizontal = spacing.screenHorizontal,
                    vertical = SpacingTokens.lg
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.sectionSpacing)
            ) {
                item(key = "appearance") {
                    AppearanceEntrySection(onNavigateToThemeSelector = onNavigateToThemeSelector)
                }
                item(key = "timezone") {
                    TimezoneSection(uiState = uiState, viewModel = viewModel)
                }
                item(key = "notification_defaults") {
                    NotificationDefaultsSection(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigateToNotificationHelp = onNavigateToNotificationHelp
                    )
                }
                item(key = "test_notifications") {
                    TestNotificationsSection(viewModel = viewModel)
                }
                item(key = "delivery_logs") {
                    DeliveryLogSection(uiState = uiState)
                }
                item(key = "telegram") {
                    TelegramSection(uiState = uiState, viewModel = viewModel)
                }
                item(key = "calendar_subscription") {
                    CalendarSubscriptionSection(uiState = uiState, viewModel = viewModel)
                }
                item(key = "account") {
                    AccountSection(
                        uiState = uiState,
                        viewModel = viewModel,
                        onNavigateToLogin = onNavigateToLogin
                    )
                }
                item(key = "about") {
                    AboutSupportSection()
                }
                item(key = "danger_zone") {
                    DangerZoneSection(viewModel = viewModel, onNavigateToLogin = onNavigateToLogin)
                }
            }
        }
    }
}

@Composable
private fun AppearanceEntrySection(onNavigateToThemeSelector: () -> Unit) {
    val prefs = RemindMeThemeTokens.preferences
    val modeLabel = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> stringResource(R.string.appearance_mode_system)
        ThemeMode.LIGHT -> stringResource(R.string.appearance_mode_light)
        ThemeMode.DARK -> stringResource(R.string.appearance_mode_dark)
        ThemeMode.AMOLED -> stringResource(R.string.appearance_mode_amoled)
    }
    val paletteLabel = if (prefs.useDynamicColor && AppearancePreferencesRepository.isDynamicColorSupported()) {
        stringResource(R.string.appearance_palette_dynamic)
    } else {
        when (prefs.colorPalette) {
            ColorPalettePreset.COBALT -> stringResource(R.string.appearance_preset_cobalt)
            ColorPalettePreset.SAGE -> stringResource(R.string.appearance_preset_sage)
            ColorPalettePreset.TERRACOTTA -> stringResource(R.string.appearance_preset_terracotta)
            ColorPalettePreset.VIOLET -> stringResource(R.string.appearance_preset_violet)
            ColorPalettePreset.OCEAN -> stringResource(R.string.appearance_preset_ocean)
            ColorPalettePreset.CUSTOM -> stringResource(R.string.appearance_palette_active_custom)
        }
    }

    RemindMeInteractiveCard(
        onClick = onNavigateToThemeSelector,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RemindMeThemeTokens.spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.avatarSm)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = AppIcons.WbSunny,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    size = SizeTokens.iconSm
                )
            }
            Spacer(modifier = Modifier.width(SpacingTokens.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_appearance_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.settings_appearance_summary_format,
                        modeLabel,
                        paletteLabel
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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

@Composable
private fun TelegramSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    val extended = RemindMeThemeTokens.extendedColors
    RemindMeSectionCard(title = stringResource(R.string.settings_telegram_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
            Text(
                text = stringResource(R.string.settings_telegram_steps),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.isLoadingTelegram) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SpacingTokens.lg),
                    contentAlignment = Alignment.Center
                ) {
                    RemindMeLoadingIndicator(size = SizeTokens.iconXl)
                }
            } else if (uiState.hasTelegramToken) {
                RemindMeCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(SpacingTokens.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_telegram_saved_token),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                            Text(
                                text = uiState.maskedTelegramToken,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!uiState.botUsername.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(SpacingTokens.xxs))
                                Text(
                                    text = "@${uiState.botUsername}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        RemindMeIconButton(
                            onClick = { viewModel.deleteTelegramToken() },
                            iconRes = AppIcons.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.settings_telegram_update_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = stringResource(R.string.settings_telegram_chat_id),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.settings_telegram_chat_id_steps),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (uiState.hasChatId) {
                    RemindMeCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(SpacingTokens.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_telegram_saved_chat_id),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = uiState.maskedChatId,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            RemindMeIcon(
                                iconRes = AppIcons.CheckCircle,
                                contentDescription = stringResource(R.string.settings_telegram_verified_cd),
                                tint = extended.success,
                                size = SizeTokens.iconLg
                            )
                        }
                    }
                } else {
                    var chatId by remember { mutableStateOf("") }
                    RemindMeTextField(
                        value = chatId,
                        onValueChange = { chatId = it },
                        placeholder = stringResource(R.string.settings_telegram_chat_placeholder)
                    )
                    if (LocalDensity.current.fontScale >= 1.5f) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                        ) {
                            RemindMeTonalButton(
                                onClick = { viewModel.detectChatId() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RemindMeIcon(
                                    iconRes = AppIcons.WifiTethering,
                                    contentDescription = null,
                                    size = SizeTokens.iconSm
                                )
                                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                                Text(text = stringResource(R.string.settings_telegram_detect))
                            }
                            RemindMePrimaryButton(
                                onClick = { viewModel.saveChatId(chatId) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RemindMeIcon(
                                    iconRes = AppIcons.Save,
                                    contentDescription = null,
                                    size = SizeTokens.iconSm
                                )
                                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                                Text(text = stringResource(R.string.action_save))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                        ) {
                            RemindMeTonalButton(
                                onClick = { viewModel.detectChatId() },
                                modifier = Modifier.weight(1f)
                            ) {
                                RemindMeIcon(
                                    iconRes = AppIcons.WifiTethering,
                                    contentDescription = null,
                                    size = SizeTokens.iconSm
                                )
                                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                                Text(text = stringResource(R.string.settings_telegram_detect))
                            }
                            RemindMePrimaryButton(
                                onClick = { viewModel.saveChatId(chatId) },
                                modifier = Modifier.weight(1f)
                            ) {
                                RemindMeIcon(
                                    iconRes = AppIcons.Save,
                                    contentDescription = null,
                                    size = SizeTokens.iconSm
                                )
                                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                                Text(text = stringResource(R.string.action_save))
                            }
                        }
                    }
                }
            } else {
                var token by remember { mutableStateOf("") }
                RemindMeTextField(
                    value = token,
                    onValueChange = { token = it },
                    placeholder = stringResource(R.string.settings_telegram_token_placeholder)
                )
                RemindMePrimaryButton(
                    onClick = { viewModel.saveTelegramToken(token) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemindMeIcon(
                        iconRes = AppIcons.Save,
                        contentDescription = null,
                        size = SizeTokens.iconSm
                    )
                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                    Text(text = stringResource(R.string.settings_telegram_save_token))
                }
            }
        }
    }
}

@Composable
private fun TimezoneSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    var showPicker by remember { mutableStateOf(false) }
    val timezones = remember {
        listOf(
            "UTC", "America/New_York", "America/Chicago", "America/Denver",
            "America/Los_Angeles", "Europe/London", "Europe/Paris", "Europe/Berlin",
            "Europe/Moscow", "Asia/Tokyo", "Asia/Shanghai", "Asia/Kolkata",
            "Australia/Sydney", "Pacific/Auckland"
        )
    }

    RemindMeSectionCard(
        title = stringResource(R.string.settings_timezone_title),
        subtitle = stringResource(R.string.settings_timezone_desc)
    ) {
        RemindMePickerTile(
            label = stringResource(R.string.settings_timezone_title),
            value = uiState.timezone,
            onClick = { showPicker = true },
            leadingIcon = AppIcons.Public
        )
    }

    if (showPicker) {
        PickerBottomSheet(
            title = stringResource(R.string.settings_timezone_select),
            items = timezones,
            selectedItem = uiState.timezone,
            itemLabel = { it },
            itemKey = { it },
            searchable = true,
            searchPlaceholder = stringResource(R.string.settings_timezone_search),
            onSelect = { viewModel.updatePreference("timezone", it) },
            onDismiss = { showPicker = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationDefaultsSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigateToNotificationHelp: () -> Unit
) {
    var showTimingPicker by remember { mutableStateOf(false) }
    val leadKeys = remember { listOf("at_time", "morning_of", "noon_of", "evening_of", "custom") }
    val leadDescriptions = mapOf(
        "at_time" to stringResource(R.string.notif_lead_at_time_desc),
        "morning_of" to stringResource(R.string.notif_lead_morning_desc),
        "noon_of" to stringResource(R.string.notif_lead_noon_desc),
        "evening_of" to stringResource(R.string.notif_lead_evening_desc),
        "custom" to stringResource(R.string.notif_lead_custom_desc)
    )
    val shortLabels = mapOf(
        "at_time" to stringResource(R.string.notif_lead_at_time_short),
        "morning_of" to stringResource(R.string.notif_lead_morning_short),
        "noon_of" to stringResource(R.string.notif_lead_noon_short),
        "evening_of" to stringResource(R.string.notif_lead_evening_short),
        "custom" to stringResource(R.string.notif_lead_custom_short)
    )
    val nudgeOptions = remember { listOf(1, 2, 4, 8, 12, 24) }

    RemindMeSectionCard(
        title = stringResource(R.string.settings_defaults_title),
        subtitle = stringResource(R.string.settings_defaults_desc),
        headerAction = {
            RemindMeTextButton(onClick = onNavigateToNotificationHelp) {
                RemindMeIcon(
                    iconRes = AppIcons.HelpOutline,
                    contentDescription = null,
                    size = SizeTokens.iconXs
                )
                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                Text(text = stringResource(R.string.settings_help))
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
            RemindMeCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    RemindMeSwitchRow(
                        title = stringResource(R.string.settings_defaults_email),
                        checked = uiState.emailEnabled,
                        iconRes = AppIcons.Email,
                        onCheckedChange = { viewModel.updatePreference("default_channel_email", it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    RemindMeSwitchRow(
                        title = stringResource(R.string.settings_defaults_push),
                        checked = uiState.pushEnabled,
                        iconRes = AppIcons.Notifications,
                        onCheckedChange = { viewModel.updatePreference("default_channel_push", it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    RemindMeSwitchRow(
                        title = stringResource(R.string.settings_defaults_telegram),
                        checked = uiState.telegramEnabled,
                        iconRes = AppIcons.Send,
                        onCheckedChange = { viewModel.updatePreference("default_channel_telegram", it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    RemindMeSwitchRow(
                        title = stringResource(R.string.settings_defaults_in_app),
                        checked = uiState.inAppEnabled,
                        iconRes = AppIcons.Smartphone,
                        onCheckedChange = { viewModel.updatePreference("default_channel_in_app", it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingTokens.xs))

            RemindMePickerTile(
                label = stringResource(R.string.settings_default_timing),
                value = shortLabels[uiState.defaultLeadTime] ?: uiState.defaultLeadTime,
                onClick = { showTimingPicker = true },
                leadingIcon = AppIcons.AccessTime
            )

            Spacer(modifier = Modifier.height(SpacingTokens.xs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_nudge_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                RemindMeBadgePill(
                    text = stringResource(R.string.settings_nudge_saved, uiState.nudgeDelayHours),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = stringResource(R.string.settings_nudge_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
                verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)
            ) {
                nudgeOptions.forEach { hours ->
                    val isSelected = uiState.nudgeDelayHours == hours
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updatePreference("nudge_delay_hours", hours) },
                        label = {
                            Text(
                                text = stringResource(R.string.settings_hours_short, hours),
                                style = MaterialTheme.typography.labelLarge.tabularNumbers()
                            )
                        }
                    )
                }
            }
        }
    }

    if (showTimingPicker) {
        PickerBottomSheet(
            title = stringResource(R.string.settings_default_timing_select),
            items = leadKeys,
            selectedItem = uiState.defaultLeadTime,
            itemLabel = { leadDescriptions[it] ?: it },
            itemKey = { it },
            onSelect = { viewModel.updatePreference("default_lead_time", it) },
            onDismiss = { showTimingPicker = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestNotificationsSection(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val permissionToast = stringResource(R.string.settings_notifications_permission_toast)
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, permissionToast, Toast.LENGTH_LONG).show()
        }
    }

    fun triggerPushTest() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.testChannel("push")
        }
    }

    RemindMeSectionCard(title = stringResource(R.string.settings_test_title)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
        ) {
            RemindMeTonalButton(onClick = { viewModel.testChannel("email") }) {
                RemindMeIcon(iconRes = AppIcons.Email, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                Text(text = stringResource(R.string.settings_test_email))
            }
            RemindMeTonalButton(onClick = ::triggerPushTest) {
                RemindMeIcon(iconRes = AppIcons.Notifications, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                Text(text = stringResource(R.string.settings_test_push))
            }
            RemindMeTonalButton(onClick = { viewModel.testChannel("telegram") }) {
                RemindMeIcon(iconRes = AppIcons.Send, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.xs))
                Text(text = stringResource(R.string.settings_test_telegram))
            }
        }
    }
}

@Composable
private fun DeliveryLogSection(uiState: SettingsUiState) {
    val extended = RemindMeThemeTokens.extendedColors
    val formatter = remember(uiState.timezone) {
        val zone = runCatching { ZoneId.of(uiState.timezone) }.getOrDefault(ZoneId.systemDefault())
        DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(zone)
    }

    RemindMeSectionCard(title = stringResource(R.string.settings_deliveries_title)) {
        if (uiState.deliveryLogs.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_deliveries_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                uiState.deliveryLogs.forEach { log ->
                    val statusColor = when (log.status) {
                        "sent" -> extended.success
                        "failed" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val rawTime = log.sent_at ?: log.scheduled_for
                    val formattedTime = rawTime?.takeIf { it.isNotBlank() }?.let { raw ->
                        runCatching { formatter.format(Instant.parse(raw)) }
                            .getOrElse { raw.replace("T", " ").take(16) }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.xxs)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(SizeTokens.statusDotSize)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(modifier = Modifier.width(SpacingTokens.sm))
                            Text(
                                text = stringResource(
                                    R.string.settings_delivery_entry,
                                    localizedChannelLabel(log.channel.orEmpty()),
                                    localizedDeliveryStatusLabel(log.status)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (!formattedTime.isNullOrBlank()) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (!log.error_message.isNullOrBlank()) {
                            Text(
                                text = log.error_message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = SpacingTokens.lg)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarSubscriptionSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel
) {
    val context = LocalContext.current
    val webcalUrl = uiState.calendarWebcalUrl
    var showManualGuide by remember { mutableStateOf(false) }
    val copiedMessage = stringResource(R.string.settings_calendar_copied)
    val noAppMessage = stringResource(R.string.settings_calendar_no_app)

    RemindMeSectionCard(
        title = stringResource(R.string.settings_calendar_title),
        subtitle = stringResource(R.string.settings_calendar_desc)
    ) {
        if (webcalUrl == null) {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
                Text(
                    text = if (uiState.isLoadingCalendar) {
                        stringResource(R.string.settings_calendar_loading)
                    } else {
                        stringResource(R.string.settings_calendar_unavailable)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!uiState.isLoadingCalendar) {
                    RemindMeTonalButton(
                        onClick = { viewModel.loadCalendarFeed() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RemindMeIcon(
                            iconRes = AppIcons.Refresh,
                            contentDescription = null,
                            size = SizeTokens.iconSm
                        )
                        Spacer(modifier = Modifier.width(SpacingTokens.sm))
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
                RemindMeCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = webcalUrl,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(SpacingTokens.md)
                    )
                }

                // Uses M3 primary button default onPrimary contentColor (fixes legacy Accent500-on-Accent500 bug).
                RemindMePrimaryButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("RemindME calendar", webcalUrl))
                        viewModel.showMessage(copiedMessage)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemindMeIcon(
                        iconRes = AppIcons.ContentCopy,
                        contentDescription = null,
                        size = SizeTokens.iconSm
                    )
                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                    Text(text = stringResource(R.string.settings_calendar_copy))
                }

                RemindMeTonalButton(
                    onClick = {
                        val webcalIntent = Intent(Intent.ACTION_VIEW, webcalUrl.toUri())
                        val handler = context.packageManager.queryIntentActivities(
                            webcalIntent,
                            PackageManager.MATCH_DEFAULT_ONLY
                        ).firstOrNull { info ->
                            val pkg = info.activityInfo.packageName.lowercase()
                            pkg.contains("calendar") || pkg.contains("outlook")
                        }
                        if (handler == null) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("RemindME calendar", webcalUrl))
                            viewModel.showMessage(noAppMessage)
                            showManualGuide = true
                        } else {
                            webcalIntent.setPackage(handler.activityInfo.packageName)
                            runCatching { context.startActivity(webcalIntent) }
                                .onFailure { showManualGuide = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RemindMeIcon(
                        iconRes = AppIcons.OpenInNew,
                        contentDescription = null,
                        size = SizeTokens.iconSm
                    )
                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                    Text(text = stringResource(R.string.settings_calendar_open))
                }

                RemindMeTextButton(
                    onClick = { viewModel.rotateCalendarFeed() },
                    enabled = !uiState.isLoadingCalendar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.settings_calendar_regenerate),
                        color = MaterialTheme.colorScheme.error
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = stringResource(R.string.settings_calendar_google_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.settings_calendar_google_steps),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = stringResource(R.string.settings_calendar_outlook_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.settings_calendar_outlook_steps),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showManualGuide) {
        AlertDialog(
            onDismissRequest = { showManualGuide = false },
            shape = ShapeTokens.extraLarge,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(text = stringResource(R.string.settings_calendar_manual_title)) },
            text = { Text(text = stringResource(R.string.settings_calendar_manual_body)) },
            confirmButton = {
                RemindMeTextButton(onClick = { showManualGuide = false }) {
                    Text(text = stringResource(R.string.settings_got_it))
                }
            }
        )
    }
}

@Composable
private fun AccountSection(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    var showClearCacheConfirm by remember { mutableStateOf(false) }
    val contactsPermissionToast = stringResource(R.string.settings_contacts_permission_toast)

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportData(context, it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importData(context, it) } }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.importAllContacts(context)
        else Toast.makeText(context, contactsPermissionToast, Toast.LENGTH_LONG).show()
    }

    RemindMeSectionCard(
        title = stringResource(R.string.settings_account_title),
        subtitle = stringResource(R.string.settings_account_desc)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
            RemindMeTonalButton(
                onClick = { viewModel.checkForUpdate(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.Update, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_check_updates))
            }

            RemindMeTonalButton(
                onClick = { exportLauncher.launch("remindme-export-${LocalDate.now()}.json") },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.Download, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_export_json))
            }

            RemindMeTonalButton(
                onClick = { importLauncher.launch(arrayOf("application/json")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.UploadFile, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_import_json))
            }

            RemindMeTonalButton(
                onClick = {
                    if (!uiState.isImportingContacts) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            viewModel.importAllContacts(context)
                        } else {
                            contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                        }
                    }
                },
                enabled = !uiState.isImportingContacts,
                loading = uiState.isImportingContacts,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!uiState.isImportingContacts) {
                    RemindMeIcon(iconRes = AppIcons.People, contentDescription = null, size = SizeTokens.iconSm)
                    Spacer(modifier = Modifier.width(SpacingTokens.sm))
                }
                Text(
                    text = stringResource(
                        if (uiState.isImportingContacts) {
                            R.string.settings_importing_contacts
                        } else {
                            R.string.settings_import_contacts
                        }
                    )
                )
            }
            Text(
                text = stringResource(R.string.settings_import_contacts_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RemindMeOutlinedButton(
                onClick = { showClearCacheConfirm = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.Refresh, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_clear_cache))
            }
            Text(
                text = stringResource(R.string.settings_clear_cache_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RemindMeOutlinedButton(
                onClick = { viewModel.signOut(onNavigateToLogin) },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.Logout, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_sign_out))
            }

            RemindMeOutlinedButton(
                onClick = { viewModel.signOutAllDevices(onNavigateToLogin) },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(iconRes = AppIcons.PhonelinkErase, contentDescription = null, size = SizeTokens.iconSm)
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_sign_out_all))
            }
        }
    }

    if (showClearCacheConfirm) {
        RemindMeConfirmDialog(
            title = stringResource(R.string.settings_clear_cache_title),
            message = stringResource(R.string.settings_clear_cache_body),
            confirmText = stringResource(R.string.settings_clear_cache_confirm),
            isDestructive = true,
            onConfirm = {
                showClearCacheConfirm = false
                viewModel.clearLocalCache { onNavigateToLogin() }
            },
            onDismiss = { showClearCacheConfirm = false }
        )
    }
}

@Composable
private fun AboutSupportSection() {
    val context = LocalContext.current
    val webBase = BuildConfig.WEB_API_URL.trimEnd('/')
    val unableOpenMsg = stringResource(R.string.settings_unable_open_link)
    val shareTitle = stringResource(R.string.settings_share_title)
    val shareBody = stringResource(R.string.settings_share_body, webBase)
    val unableShareMsg = stringResource(R.string.settings_unable_share)
    val noEmailMsg = stringResource(R.string.settings_no_email_app)

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        }.onFailure {
            Toast.makeText(context, unableOpenMsg, Toast.LENGTH_SHORT).show()
        }
    }

    RemindMeSectionCard(title = stringResource(R.string.settings_about_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.settings_version_format, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val stackAboutButtons = LocalDensity.current.fontScale >= 1.5f
            val shareAction: () -> Unit = {
                runCatching {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    context.startActivity(Intent.createChooser(intent, shareTitle))
                }.onFailure {
                    Toast.makeText(context, unableShareMsg, Toast.LENGTH_SHORT).show()
                }
            }
            val feedbackAction: () -> Unit = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_SENDTO).apply {
                        data = "mailto:kalabhaftu1@gmail.com?subject=RemindME%20feedback".toUri()
                    })
                }.onFailure {
                    Toast.makeText(context, noEmailMsg, Toast.LENGTH_SHORT).show()
                }
            }

            if (stackAboutButtons) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                ) {
                    RemindMeTonalButton(
                        onClick = shareAction,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RemindMeIcon(iconRes = AppIcons.Share, contentDescription = null, size = SizeTokens.iconSm)
                        Spacer(modifier = Modifier.width(SpacingTokens.xs))
                        Text(text = stringResource(R.string.settings_share))
                    }
                    RemindMeTonalButton(
                        onClick = feedbackAction,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RemindMeIcon(iconRes = AppIcons.MailOutline, contentDescription = null, size = SizeTokens.iconSm)
                        Spacer(modifier = Modifier.width(SpacingTokens.xs))
                        Text(text = stringResource(R.string.settings_feedback))
                    }
                    RemindMeTextButton(
                        onClick = { openUrl("$webBase/terms") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(R.string.settings_terms))
                    }
                    RemindMeTextButton(
                        onClick = { openUrl("$webBase/privacy") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = stringResource(R.string.settings_privacy))
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                ) {
                    RemindMeTonalButton(
                        onClick = shareAction,
                        modifier = Modifier.weight(1f)
                    ) {
                        RemindMeIcon(iconRes = AppIcons.Share, contentDescription = null, size = SizeTokens.iconSm)
                        Spacer(modifier = Modifier.width(SpacingTokens.xs))
                        Text(text = stringResource(R.string.settings_share))
                    }

                    RemindMeTonalButton(
                        onClick = feedbackAction,
                        modifier = Modifier.weight(1f)
                    ) {
                        RemindMeIcon(iconRes = AppIcons.MailOutline, contentDescription = null, size = SizeTokens.iconSm)
                        Spacer(modifier = Modifier.width(SpacingTokens.xs))
                        Text(text = stringResource(R.string.settings_feedback))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                ) {
                    RemindMeTextButton(
                        onClick = { openUrl("$webBase/terms") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = stringResource(R.string.settings_terms))
                    }
                    RemindMeTextButton(
                        onClick = { openUrl("$webBase/privacy") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = stringResource(R.string.settings_privacy))
                    }
                }
            }
        }
    }
}

@Composable
private fun DangerZoneSection(
    viewModel: SettingsViewModel,
    onNavigateToLogin: () -> Unit
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    RemindMeCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
        border = BorderStroke(SizeTokens.borderHairline, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RemindMeThemeTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RemindMeIcon(
                    iconRes = AppIcons.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    size = SizeTokens.iconMd
                )
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(
                    text = stringResource(R.string.settings_danger_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                text = stringResource(R.string.settings_danger_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            RemindMeDestructiveButton(
                onClick = { showDeleteConfirmation = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                RemindMeIcon(
                    iconRes = AppIcons.Delete,
                    contentDescription = null,
                    size = SizeTokens.iconSm
                )
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(text = stringResource(R.string.settings_delete_account))
            }
        }
    }

    if (showDeleteConfirmation) {
        RemindMeConfirmDialog(
            title = stringResource(R.string.settings_delete_account_title),
            message = stringResource(R.string.settings_delete_account_body),
            confirmText = stringResource(R.string.action_delete),
            isDestructive = true,
            iconRes = AppIcons.Delete,
            onConfirm = {
                showDeleteConfirmation = false
                viewModel.deleteAccount(onNavigateToLogin)
            },
            onDismiss = { showDeleteConfirmation = false }
        )
    }
}
