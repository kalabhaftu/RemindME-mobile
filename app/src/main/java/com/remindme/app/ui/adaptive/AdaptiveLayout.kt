package com.remindme.app.ui.adaptive

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import com.remindme.app.ui.designsystem.tokens.SizeTokens

enum class RemindMeWindowSize {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Immutable
data class AdaptiveLayoutInfo(
    val windowSize: RemindMeWindowSize,
    val isTabletopPosture: Boolean,
    val isBookPosture: Boolean,
    val listGridColumns: Int,
    val statGridColumns: Int,
    val showTwoPaneDashboard: Boolean,
    val showSupportingDetailsPane: Boolean,
    val hingeGapDp: Dp = 0.dp
) {
    val isCompact: Boolean get() = windowSize == RemindMeWindowSize.COMPACT
    val isMediumOrExpanded: Boolean get() = windowSize != RemindMeWindowSize.COMPACT
    val isExpanded: Boolean get() = windowSize == RemindMeWindowSize.EXPANDED
}

@Composable
fun rememberRemindMeAdaptiveLayout(): AdaptiveLayoutInfo {
    val adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
    val density = LocalDensity.current
    val sizeClass = adaptiveInfo.windowSizeClass
    val posture = adaptiveInfo.windowPosture

    return remember(sizeClass, posture, density.density) {
        val widthClass = when {
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) ->
                RemindMeWindowSize.EXPANDED
            sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) ->
                RemindMeWindowSize.MEDIUM
            else -> RemindMeWindowSize.COMPACT
        }
        val isTabletop = posture.isTabletop
        val verticalHinge = posture.hingeList.firstOrNull { it.isSeparating && it.isVertical }
        val isBook = verticalHinge != null
        val hingeGapDp = verticalHinge?.let {
            with(density) { it.bounds.width.toDp() }
        } ?: 0.dp

        AdaptiveLayoutInfo(
            windowSize = widthClass,
            isTabletopPosture = isTabletop,
            isBookPosture = isBook,
            listGridColumns = when (widthClass) {
                RemindMeWindowSize.COMPACT -> 1
                RemindMeWindowSize.MEDIUM -> 2
                RemindMeWindowSize.EXPANDED -> 2
            },
            statGridColumns = when (widthClass) {
                RemindMeWindowSize.COMPACT -> 3
                RemindMeWindowSize.MEDIUM -> 3
                RemindMeWindowSize.EXPANDED -> 3
            },
            showTwoPaneDashboard = widthClass == RemindMeWindowSize.EXPANDED || (widthClass == RemindMeWindowSize.MEDIUM && isBook),
            showSupportingDetailsPane = widthClass != RemindMeWindowSize.COMPACT,
            hingeGapDp = hingeGapDp
        )
    }
}

@Composable
fun AdaptiveCenteredContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = SizeTokens.maxFormWidth,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth),
            content = content
        )
    }
}
