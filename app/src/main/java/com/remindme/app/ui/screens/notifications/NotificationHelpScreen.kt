package com.remindme.app.ui.screens.notifications

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.remindme.app.R
import com.remindme.app.ui.adaptive.AdaptiveCenteredContainer
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeCard
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeTopAppBar
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

private data class HelpGuideEntry(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descRes: Int,
    @param:DrawableRes val iconRes: Int
)

private data class HelpGuideSection(
    @param:StringRes val titleRes: Int,
    val entries: List<HelpGuideEntry>
)

private val helpSections = listOf(
    HelpGuideSection(
        titleRes = R.string.help_section_timing,
        entries = listOf(
            HelpGuideEntry(R.string.help_event_time_title, R.string.help_event_time_desc, AppIcons.CalendarToday),
            HelpGuideEntry(R.string.help_prefs_title, R.string.help_prefs_desc, AppIcons.Notifications)
        )
    ),
    HelpGuideSection(
        titleRes = R.string.help_section_delivery,
        entries = listOf(
            HelpGuideEntry(R.string.help_at_time_title, R.string.help_at_time_desc, AppIcons.Timer),
            HelpGuideEntry(R.string.help_morning_title, R.string.help_morning_desc, AppIcons.WbSunny),
            HelpGuideEntry(R.string.help_noon_title, R.string.help_noon_desc, AppIcons.AccessTime),
            HelpGuideEntry(R.string.help_evening_title, R.string.help_evening_desc, AppIcons.Snooze),
            HelpGuideEntry(R.string.help_custom_title, R.string.help_custom_desc, AppIcons.Settings)
        )
    ),
    HelpGuideSection(
        titleRes = R.string.help_section_offsets,
        entries = listOf(
            HelpGuideEntry(R.string.help_offset_same_title, R.string.help_offset_same_desc, AppIcons.Event),
            HelpGuideEntry(R.string.help_offset_1_title, R.string.help_offset_1_desc, AppIcons.DateRange),
            HelpGuideEntry(R.string.help_offset_3_title, R.string.help_offset_3_desc, AppIcons.DateRange),
            HelpGuideEntry(R.string.help_offset_7_title, R.string.help_offset_7_desc, AppIcons.CalendarViewWeek)
        )
    ),
    HelpGuideSection(
        titleRes = R.string.help_section_channels,
        entries = listOf(
            HelpGuideEntry(R.string.help_channel_push_title, R.string.help_channel_push_desc, AppIcons.Smartphone),
            HelpGuideEntry(R.string.help_channel_telegram_title, R.string.help_channel_telegram_desc, AppIcons.Send),
            HelpGuideEntry(R.string.help_channel_email_title, R.string.help_channel_email_desc, AppIcons.Email)
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationHelpScreen(onBack: () -> Unit) {
    val spacing = RemindMeThemeTokens.spacing

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RemindMeTopAppBar(
                title = stringResource(R.string.nav_notification_guide),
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
                verticalArrangement = Arrangement.spacedBy(spacing.itemSpacing)
            ) {
                helpSections.forEachIndexed { sectionIdx, section ->
                    item(key = "section-${section.titleRes}") {
                        if (sectionIdx > 0) {
                            Spacer(modifier = Modifier.height(SpacingTokens.sm))
                        }
                        Text(
                            text = stringResource(section.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    items(section.entries, key = { "${section.titleRes}-${it.titleRes}" }) { entry ->
                        HelpGuideCard(entry = entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpGuideCard(entry: HelpGuideEntry) {
    val spacing = RemindMeThemeTokens.spacing
    RemindMeCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.cardPadding),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.avatarSm)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = entry.iconRes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = SizeTokens.iconSm
                )
            }
            Spacer(modifier = Modifier.width(SpacingTokens.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(entry.titleRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(SpacingTokens.xs))
                Text(
                    text = stringResource(entry.descRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
