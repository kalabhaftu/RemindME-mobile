package com.remindme.app.ui.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.remindme.app.ui.preferences.ContentDensity

object SpacingTokens {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

@Immutable
data class RemindMeSpacing(
    val density: ContentDensity = ContentDensity.STANDARD,
    val cardPadding: Dp = 16.dp,
    val itemSpacing: Dp = 12.dp,
    val sectionSpacing: Dp = 24.dp,
    val screenHorizontal: Dp = 16.dp,
    val controlMinHeight: Dp = 56.dp,
    val listBottomPadding: Dp = 96.dp
) {
    companion object {
        fun forDensity(
            density: ContentDensity,
            horizontalPadding: Dp = 16.dp
        ): RemindMeSpacing = when (density) {
            ContentDensity.STANDARD -> RemindMeSpacing(
                density = density,
                cardPadding = SpacingTokens.lg,
                itemSpacing = SpacingTokens.md,
                sectionSpacing = SpacingTokens.xxl,
                screenHorizontal = horizontalPadding,
                controlMinHeight = 56.dp,
                listBottomPadding = 96.dp
            )
            ContentDensity.COMPACT -> RemindMeSpacing(
                density = density,
                cardPadding = SpacingTokens.md,
                itemSpacing = SpacingTokens.sm,
                sectionSpacing = SpacingTokens.lg,
                screenHorizontal = horizontalPadding,
                controlMinHeight = 48.dp,
                listBottomPadding = 88.dp
            )
        }
    }
}

val LocalRemindMeSpacing = staticCompositionLocalOf { RemindMeSpacing() }
