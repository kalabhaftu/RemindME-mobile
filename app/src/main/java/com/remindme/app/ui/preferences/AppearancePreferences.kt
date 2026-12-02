package com.remindme.app.ui.preferences

import androidx.compose.runtime.Immutable

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

enum class ColorPalettePreset(
    val displayName: String,
    val previewArgb: Long
) {
    COBALT("RemindME Cobalt", 0xFF2563EB),
    SAGE("Sage Meadow", 0xFF2E6B4F),
    TERRACOTTA("Sunset Terracotta", 0xFFC2593F),
    VIOLET("Violet Dusk", 0xFF6B4EFF),
    OCEAN("Oceanic Teal", 0xFF0E7490),
    CUSTOM("Custom Accent", 0xFF2563EB)
}

enum class ContentDensity {
    STANDARD,
    COMPACT
}

enum class MotionPreference {
    FOLLOW_SYSTEM,
    EXPRESSIVE,
    REDUCED,
    OFF
}

@Immutable
data class AccentSeedOption(
    val name: String,
    val argb: Long
)

val CuratedAccentSeeds: List<AccentSeedOption> = listOf(
    AccentSeedOption("Cobalt", 0xFF2563EB),
    AccentSeedOption("Indigo", 0xFF4F46E5),
    AccentSeedOption("Iris", 0xFF7C3AED),
    AccentSeedOption("Plum", 0xFFC026D3),
    AccentSeedOption("Rose", 0xFFE11D48),
    AccentSeedOption("Terracotta", 0xFFDC5733),
    AccentSeedOption("Amber", 0xFFD97706),
    AccentSeedOption("Emerald", 0xFF059669),
    AccentSeedOption("Teal", 0xFF0D9488),
    AccentSeedOption("Cyan", 0xFF0284C7)
)

@Immutable
data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val colorPalette: ColorPalettePreset = ColorPalettePreset.COBALT,
    val customAccentArgb: Long = 0xFF2563EB,
    val contentDensity: ContentDensity = ContentDensity.STANDARD,
    val motionPreference: MotionPreference = MotionPreference.FOLLOW_SYSTEM,
    val disableNonEssentialAnimations: Boolean = false
)
