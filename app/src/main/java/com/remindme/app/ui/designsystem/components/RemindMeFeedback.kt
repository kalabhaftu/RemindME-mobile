package com.remindme.app.ui.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.remindme.app.R
import com.remindme.app.ui.designsystem.motion.RemindMeMotion
import com.remindme.app.ui.designsystem.theme.RemindMeThemeTokens
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMeLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = SizeTokens.iconXl,
    contained: Boolean = false,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val motion = RemindMeThemeTokens.motion
    if (motion.isExpressive) {
        if (contained) {
            ContainedLoadingIndicator(
                modifier = modifier.size(size),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                indicatorColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            LoadingIndicator(
                modifier = modifier.size(size),
                color = color
            )
        }
    } else {
        CircularProgressIndicator(
            modifier = modifier.size(size),
            color = color,
            strokeWidth = 2.5.dp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindMePullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize(),
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                color = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        },
        content = content
    )
}

@Composable
fun RemindMeEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    @DrawableRes illustrationRes: Int? = null,
    @DrawableRes iconRes: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(SpacingTokens.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (illustrationRes != null) {
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = null,
                modifier = Modifier.size(SizeTokens.emptyIllustrationSize)
            )
            Spacer(modifier = Modifier.height(SpacingTokens.lg))
        } else if (iconRes != null) {
            Box(
                modifier = Modifier
                    .size(SizeTokens.avatarLg)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                RemindMeIcon(
                    iconRes = iconRes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    size = SizeTokens.iconXl
                )
            }
            Spacer(modifier = Modifier.height(SpacingTokens.lg))
        }
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(SpacingTokens.xs))
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(SpacingTokens.lg))
            RemindMeTonalButton(onClick = onAction) {
                Text(text = actionLabel)
            }
        }
    }
}

@Composable
fun RemindMeEmptyStateCompact(
    @DrawableRes iconRes: Int,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = SpacingTokens.xxl, horizontal = SpacingTokens.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RemindMeIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            size = SizeTokens.iconXl
        )
        Spacer(modifier = Modifier.height(SpacingTokens.sm))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RemindMeErrorSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    isError: Boolean = true
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data ->
        Snackbar(
            snackbarData = data,
            shape = ShapeTokens.medium,
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer else SnackbarDefaults.color,
            contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else SnackbarDefaults.contentColor,
            actionColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else SnackbarDefaults.actionColor,
            dismissActionContentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer else SnackbarDefaults.dismissActionContentColor
        )
    }
}

@Composable
fun RemindMeErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    RemindMeCard(
        modifier = modifier.fillMaxWidth(),
        shape = ShapeTokens.large,
        containerColor = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingTokens.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RemindMeIcon(
                iconRes = AppIcons.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                size = SizeTokens.iconLg
            )
            Spacer(modifier = Modifier.width(SpacingTokens.md))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
            RemindMeTextButton(onClick = onRetry) {
                Text(
                    text = stringResource(R.string.action_retry),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun RemindMeOfflineBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
    message: String = stringResource(R.string.status_offline_banner)
) {
    val motion = RemindMeThemeTokens.motion
    AnimatedVisibility(
        visible = visible,
        enter = motion.expandContent(),
        exit = motion.collapseContent(),
        modifier = modifier
    ) {
        val ext = RemindMeThemeTokens.extendedColors
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RemindMeThemeTokens.spacing.screenHorizontal, vertical = SpacingTokens.xs)
                .semantics { liveRegion = LiveRegionMode.Polite },
            shape = ShapeTokens.medium,
            color = ext.warningContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = SpacingTokens.md, vertical = SpacingTokens.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RemindMeIcon(
                    iconRes = AppIcons.Warning,
                    contentDescription = null,
                    tint = ext.onWarningContainer,
                    size = SizeTokens.iconSm
                )
                Spacer(modifier = Modifier.width(SpacingTokens.sm))
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.onWarningContainer
                )
            }
        }
    }
}

@Composable
fun RemindMeSkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 4
) {
    val motion = RemindMeThemeTokens.motion
    val alpha = if (motion.isExpressive) {
        val transition = rememberInfiniteTransition(label = "skeleton_pulse")
        val animated by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.75f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = RemindMeMotion.SKELETON_PULSE_DURATION_MS),
                repeatMode = RepeatMode.Reverse
            ),
            label = "skeleton_alpha"
        )
        animated
    } else {
        0.5f
    }
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = alpha)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RemindMeThemeTokens.spacing.itemSpacing)
    ) {
        repeat(count) {
            RemindMeCard(
                modifier = Modifier.fillMaxWidth(),
                shape = ShapeTokens.medium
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
                            .background(placeholderColor)
                    )
                    Spacer(modifier = Modifier.width(SpacingTokens.md))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.55f)
                                .height(14.dp)
                                .clip(ShapeTokens.extraSmall)
                                .background(placeholderColor)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.35f)
                                .height(10.dp)
                                .clip(ShapeTokens.extraSmall)
                                .background(placeholderColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingTokens.md))
                    Box(
                        modifier = Modifier
                            .size(width = 56.dp, height = 24.dp)
                            .clip(ShapeTokens.pill)
                            .background(placeholderColor)
                    )
                }
            }
        }
    }
}
