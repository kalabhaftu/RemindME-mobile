package com.remindme.app.ui.preferences

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.remindme.app.R

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

enum class ThemeVariant(val displayName: String) {
    BASELINE("Baseline"),
    NEUTRAL("Neutral"),
    VIBRANT("Vibrant"),
    EXPRESSIVE("Expressive"),
    FIDELITY("Fidelity"),
    CONTENT("Content"),
    MONOCHROME("Monochrome"),
    RAINBOW("Rainbow"),
    FRUIT_SALAD("Fruit salad")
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
    val argb: Long,
    @param:StringRes val labelRes: Int
)

val CuratedAccentSeeds: List<AccentSeedOption> = listOf(
    AccentSeedOption("Cobalt", 0xFF2563EB, R.string.appearance_seed_cobalt),
    AccentSeedOption("Indigo", 0xFF4F46E5, R.string.appearance_seed_indigo),
    AccentSeedOption("Iris", 0xFF7C3AED, R.string.appearance_seed_iris),
    AccentSeedOption("Plum", 0xFFC026D3, R.string.appearance_seed_plum),
    AccentSeedOption("Rose", 0xFFE11D48, R.string.appearance_seed_rose),
    AccentSeedOption("Terracotta", 0xFFDC5733, R.string.appearance_seed_terracotta),
    AccentSeedOption("Amber", 0xFFD97706, R.string.appearance_seed_amber),
    AccentSeedOption("Emerald", 0xFF059669, R.string.appearance_seed_emerald),
    AccentSeedOption("Teal", 0xFF0D9488, R.string.appearance_seed_teal),
    AccentSeedOption("Cyan", 0xFF0284C7, R.string.appearance_seed_cyan)
)

@Immutable
data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val colorPalette: ColorPalettePreset = ColorPalettePreset.COBALT,
    val themeVariant: ThemeVariant? = ThemeVariant.BASELINE,
    val customAccentArgb: Long = 0xFF2563EB,
    val contentDensity: ContentDensity = ContentDensity.STANDARD,
    val motionPreference: MotionPreference = MotionPreference.FOLLOW_SYSTEM,
    val disableNonEssentialAnimations: Boolean = false
)
