package com.remindme.app.ui.designsystem.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.remindme.app.R
import com.remindme.app.ui.designsystem.tokens.AppIcons
import com.remindme.app.ui.designsystem.tokens.ShapeTokens
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.designsystem.tokens.SpacingTokens

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMePrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = SpacingTokens.xxl, vertical = SpacingTokens.md),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shapes = ButtonDefaults.shapes(
            shape = ShapeTokens.medium,
            pressedShape = ShapeTokens.small
        ),
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.buttonMinHeight)
    ) {
        if (loading) {
            RemindMeLoadingIndicator(
                size = SizeTokens.iconMd,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMeTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = SpacingTokens.lg, vertical = SpacingTokens.md),
    content: @Composable RowScope.() -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled && !loading,
        shapes = ButtonDefaults.shapes(
            shape = ShapeTokens.medium,
            pressedShape = ShapeTokens.small
        ),
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.buttonMinHeight)
    ) {
        if (loading) {
            RemindMeLoadingIndicator(
                size = SizeTokens.iconSm,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMeOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = SpacingTokens.lg, vertical = SpacingTokens.md),
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shapes = ButtonDefaults.shapes(
            shape = ShapeTokens.medium,
            pressedShape = ShapeTokens.small
        ),
        contentPadding = contentPadding,
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.buttonMinHeight),
        content = content
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMeDestructiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled && !loading,
        shapes = ButtonDefaults.shapes(
            shape = ShapeTokens.medium,
            pressedShape = ShapeTokens.small
        ),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        contentPadding = PaddingValues(horizontal = SpacingTokens.lg, vertical = SpacingTokens.md),
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.buttonMinHeight)
    ) {
        if (loading) {
            RemindMeLoadingIndicator(
                size = SizeTokens.iconSm,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(SpacingTokens.sm))
        }
        content()
    }
}

@Composable
fun RemindMeTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        contentPadding = contentPadding,
        modifier = modifier.defaultMinSize(minHeight = SizeTokens.minTouchTarget),
        content = content
    )
}

@Composable
fun RemindMeIconButton(
    onClick: () -> Unit,
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(
            minWidth = SizeTokens.minTouchTarget,
            minHeight = SizeTokens.minTouchTarget
        )
    ) {
        RemindMeIcon(
            iconRes = iconRes,
            contentDescription = contentDescription,
            tint = tint,
            size = SizeTokens.iconMd
        )
    }
}

@Composable
fun RemindMeBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier.size(SizeTokens.minTouchTarget)
    ) {
        RemindMeIcon(
            iconRes = AppIcons.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            size = SizeTokens.iconMd
        )
    }
}
