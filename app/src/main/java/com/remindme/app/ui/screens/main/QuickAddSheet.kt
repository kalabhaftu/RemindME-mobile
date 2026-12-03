package com.remindme.app.ui.screens.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.remindme.app.R
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.components.RemindMeIcon
import com.remindme.app.ui.designsystem.components.RemindMeInteractiveCard
import com.remindme.app.ui.designsystem.components.RemindMeModalSheet
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

@Composable
fun QuickAddSheet(
    onDismiss: () -> Unit,
    onNavigateToAddPerson: () -> Unit,
    onNavigateToAddSubscription: () -> Unit,
    onNavigateToAddTask: () -> Unit,
    onNavigateToAddHoliday: () -> Unit
) {
    RemindMeModalSheet(
        title = stringResource(R.string.quick_add_title),
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md)
            ) {
                QuickAddOptionCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.quick_add_person),
                    iconRes = AppIcons.UserRoundPlus,
                    containerTint = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = {
                        onDismiss()
                        onNavigateToAddPerson()
                    }
                )
                QuickAddOptionCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.quick_add_subscription),
                    iconRes = AppIcons.CreditCard,
                    containerTint = MaterialTheme.colorScheme.tertiaryContainer,
                    iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        onDismiss()
                        onNavigateToAddSubscription()
                    }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md)
            ) {
                QuickAddOptionCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.quick_add_task),
                    iconRes = AppIcons.NoteAdd,
                    containerTint = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        onDismiss()
                        onNavigateToAddTask()
                    }
                )
                QuickAddOptionCard(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.quick_add_holiday),
                    iconRes = AppIcons.CalendarToday,
                    containerTint = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = {
                        onDismiss()
                        onNavigateToAddHoliday()
                    }
                )
            }
        }
    }
}

@Composable
private fun QuickAddOptionCard(
    label: String,
    @DrawableRes iconRes: Int,
    containerTint: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemindMeInteractiveCard(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.minTouchTarget)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.avatarMd)
                    .clip(CircleShape)
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = iconTint,
                    size = SizeTokens.iconLg
                )
            }
            Spacer(modifier = Modifier.height(SpacingTokens.md))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
