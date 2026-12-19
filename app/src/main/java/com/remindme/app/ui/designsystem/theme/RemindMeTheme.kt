package com.remindme.app.ui.designsystem.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.remindme.app.ui.adaptive.RemindMeWindowSize
import com.remindme.app.ui.adaptive.rememberRemindMeAdaptiveLayout
import com.remindme.app.ui.designsystem.motion.LocalRemindMeMotion
import com.remindme.app.ui.designsystem.motion.RemindMeMotion
import com.remindme.app.ui.designsystem.motion.rememberRemindMeMotion
import com.remindme.app.ui.designsystem.tokens.LocalRemindMeSpacing
import com.remindme.app.ui.designsystem.tokens.RemindMeShapes
import com.remindme.app.ui.designsystem.tokens.RemindMeSpacing
import com.remindme.app.ui.designsystem.tokens.SpacingTokens
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.ThemeMode

val LocalAppearancePreferences = staticCompositionLocalOf { AppearancePreferences() }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RemindMeTheme(
    preferences: AppearancePreferences = AppearancePreferences(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val isAmoled = preferences.themeMode == ThemeMode.AMOLED

    val motion = rememberRemindMeMotion(
        preference = preferences.motionPreference,
        disableNonEssential = preferences.disableNonEssentialAnimations
    )
    val adaptive = rememberRemindMeAdaptiveLayout()
    val horizontalPadding = when (adaptive.windowSize) {
        RemindMeWindowSize.COMPACT -> SpacingTokens.lg
        RemindMeWindowSize.MEDIUM -> SpacingTokens.xxl
        RemindMeWindowSize.EXPANDED -> SpacingTokens.xxxl
    }
    val spacing = RemindMeSpacing.forDensity(
        density = preferences.contentDensity,
        horizontalPadding = horizontalPadding
    )

    val rawScheme = resolveColorScheme(
        darkTheme = isDark,
        amoled = isAmoled,
        useDynamicColor = preferences.useDynamicColor,
        palette = preferences.colorPalette,
        customAccentArgb = preferences.customAccentArgb,
        themeVariant = preferences.themeVariant
    )
    val colorScheme = animateColorScheme(target = rawScheme, motion = motion)
    val extendedColors = if (isDark) darkExtendedColors() else lightExtendedColors()

    CompositionLocalProvider(
        LocalAppearancePreferences provides preferences,
        LocalIsDarkTheme provides isDark,
        LocalRemindMeExtendedColors provides extendedColors,
        LocalRemindMeSpacing provides spacing,
        LocalRemindMeMotion provides motion
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motion.toMaterialMotionScheme(),
            shapes = RemindMeShapes,
            typography = RemindMeTypography,
            content = content
        )
    }
}

@Composable
private fun animateColorScheme(
    target: ColorScheme,
    motion: RemindMeMotion
): ColorScheme {
    if (motion.isOff) return target
    val spec = motion.effectsSpec<Color>()
    val primary by animateColorAsState(target.primary, spec, label = "primary")
    val onPrimary by animateColorAsState(target.onPrimary, spec, label = "onPrimary")
    val primaryContainer by animateColorAsState(target.primaryContainer, spec, label = "primaryContainer")
    val onPrimaryContainer by animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer")
    val secondary by animateColorAsState(target.secondary, spec, label = "secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, spec, label = "secondaryContainer")
    val tertiary by animateColorAsState(target.tertiary, spec, label = "tertiary")
    val tertiaryContainer by animateColorAsState(target.tertiaryContainer, spec, label = "tertiaryContainer")
    val background by animateColorAsState(target.background, spec, label = "background")
    val surface by animateColorAsState(target.surface, spec, label = "surface")
    val surfaceContainerLowest by animateColorAsState(target.surfaceContainerLowest, spec, label = "scl")
    val surfaceContainerLow by animateColorAsState(target.surfaceContainerLow, spec, label = "scLow")
    val surfaceContainer by animateColorAsState(target.surfaceContainer, spec, label = "sc")
    val surfaceContainerHigh by animateColorAsState(target.surfaceContainerHigh, spec, label = "scHigh")
    val surfaceContainerHighest by animateColorAsState(target.surfaceContainerHighest, spec, label = "scHighest")
    val onSurface by animateColorAsState(target.onSurface, spec, label = "onSurface")
    val onSurfaceVariant by animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant")

    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        tertiary = tertiary,
        tertiaryContainer = tertiaryContainer,
        background = background,
        surface = surface,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurface = onSurface,
        onSurfaceVariant = onSurfaceVariant
    )
}

object RemindMeThemeTokens {
    val extendedColors: RemindMeExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalRemindMeExtendedColors.current

    val spacing: RemindMeSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalRemindMeSpacing.current

    val motion: RemindMeMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalRemindMeMotion.current

    val preferences: AppearancePreferences
        @Composable
        @ReadOnlyComposable
        get() = LocalAppearancePreferences.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsDarkTheme.current

    val colorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme
}
