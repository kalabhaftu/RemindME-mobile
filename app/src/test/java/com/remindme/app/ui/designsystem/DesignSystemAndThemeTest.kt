package com.remindme.app.ui.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.remindme.app.ui.designsystem.motion.EffectiveMotionMode
import com.remindme.app.ui.designsystem.motion.RemindMeMotion
import com.remindme.app.ui.designsystem.theme.curatedColorScheme
import com.remindme.app.ui.designsystem.theme.darkExtendedColors
import com.remindme.app.ui.designsystem.theme.lightExtendedColors
import com.remindme.app.ui.designsystem.tokens.RemindMeSpacing
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.preferences.AppearancePreferences
import com.remindme.app.ui.preferences.ColorPalettePreset
import com.remindme.app.ui.preferences.ContentDensity
import com.remindme.app.ui.preferences.CuratedAccentSeeds
import com.remindme.app.ui.preferences.MotionPreference
import com.remindme.app.ui.preferences.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class DesignSystemAndThemeTest {

    private fun contrastRatio(a: Color, b: Color): Float {
        val lumA = a.luminance()
        val lumB = b.luminance()
        val lighter = max(lumA, lumB)
        val darker = min(lumA, lumB)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    @Test
    fun allCuratedPalettesMaintainWcagAaTextContrast() {
        val presets = listOf(
            ColorPalettePreset.COBALT,
            ColorPalettePreset.SAGE,
            ColorPalettePreset.TERRACOTTA,
            ColorPalettePreset.VIOLET,
            ColorPalettePreset.OCEAN
        )

        presets.forEach { preset ->
            listOf(
                Triple(false, false, "Light"),
                Triple(true, false, "Dark"),
                Triple(true, true, "AMOLED")
            ).forEach { (dark, amoled, modeName) ->
                val scheme = curatedColorScheme(preset, darkTheme = dark, amoled = amoled)
                assertTrue(
                    "$preset $modeName onBackground contrast too low",
                    contrastRatio(scheme.onBackground, scheme.background) >= 4.5f
                )
                assertTrue(
                    "$preset $modeName onSurface contrast too low",
                    contrastRatio(scheme.onSurface, scheme.surface) >= 4.5f
                )
                assertTrue(
                    "$preset $modeName onPrimary contrast too low",
                    contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f
                )
                assertTrue(
                    "$preset $modeName onPrimaryContainer contrast too low",
                    contrastRatio(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5f
                )
                assertTrue(
                    "$preset $modeName onSecondaryContainer contrast too low",
                    contrastRatio(scheme.onSecondaryContainer, scheme.secondaryContainer) >= 4.5f
                )
                assertTrue(
                    "$preset $modeName onError contrast too low",
                    contrastRatio(scheme.onError, scheme.error) >= 4.5f
                )
            }
        }
    }

    @Test
    fun amoledSchemeUsesTrueBlackCanvasAndDistinctElevatedSurfaces() {
        val amoled = curatedColorScheme(ColorPalettePreset.COBALT, darkTheme = true, amoled = true)
        assertEquals(Color(0xFF000000), amoled.background)
        assertEquals(Color(0xFF000000), amoled.surface)
        assertEquals(Color(0xFF000000), amoled.surfaceContainerLowest)
        assertTrue(amoled.surfaceContainerLow != Color.Black)
        assertTrue(amoled.surfaceContainerHigh.luminance() > amoled.surfaceContainerLow.luminance())
    }

    @Test
    fun extendedSemanticColorsMeetContrastThreshold() {
        listOf(lightExtendedColors(), darkExtendedColors()).forEach { ext ->
            assertTrue(contrastRatio(ext.onSuccess, ext.success) >= 3.0f)
            assertTrue(contrastRatio(ext.onSuccessContainer, ext.successContainer) >= 4.5f)
            assertTrue(contrastRatio(ext.onWarningContainer, ext.warningContainer) >= 4.5f)
            assertTrue(contrastRatio(ext.onInfoContainer, ext.infoContainer) >= 4.5f)
        }
    }

    @Test
    fun motionResolutionHonorsUserAndSystemPreferences() {
        val systemZero = RemindMeMotion.resolve(MotionPreference.FOLLOW_SYSTEM, false, systemAnimatorScale = 0f)
        assertEquals(EffectiveMotionMode.OFF, systemZero.mode)
        assertTrue(systemZero.isOff)

        val systemReduced = RemindMeMotion.resolve(MotionPreference.FOLLOW_SYSTEM, false, systemAnimatorScale = 0.5f)
        assertEquals(EffectiveMotionMode.REDUCED, systemReduced.mode)
        assertTrue(systemReduced.isReducedOrOff)
        assertFalse(systemReduced.isExpressive)

        val systemNormal = RemindMeMotion.resolve(MotionPreference.FOLLOW_SYSTEM, false, systemAnimatorScale = 1.0f)
        assertEquals(EffectiveMotionMode.EXPRESSIVE, systemNormal.mode)
        assertTrue(systemNormal.isExpressive)

        val disabledDecorative = RemindMeMotion.resolve(MotionPreference.EXPRESSIVE, disableNonEssential = true, systemAnimatorScale = 1.0f)
        assertEquals(EffectiveMotionMode.EXPRESSIVE, disabledDecorative.mode)
        assertTrue(disabledDecorative.isReducedOrOff)
        assertFalse(disabledDecorative.isExpressive)
    }

    @Test
    fun contentDensityPreservesAccessibleMinTouchTargets() {
        assertEquals(48.dp, SizeTokens.minTouchTarget)
        val standard = RemindMeSpacing.forDensity(ContentDensity.STANDARD)
        val compact = RemindMeSpacing.forDensity(ContentDensity.COMPACT)
        assertTrue(standard.controlMinHeight >= SizeTokens.minTouchTarget)
        assertTrue(compact.controlMinHeight >= SizeTokens.minTouchTarget)
        assertTrue(standard.cardPadding > compact.cardPadding)
    }

    @Test
    fun appearanceDefaultsAndSeedsAreValid() {
        val defaults = AppearancePreferences()
        assertEquals(ThemeMode.SYSTEM, defaults.themeMode)
        assertEquals(ContentDensity.STANDARD, defaults.contentDensity)
        assertEquals(MotionPreference.FOLLOW_SYSTEM, defaults.motionPreference)
        assertEquals(10, CuratedAccentSeeds.size)
        assertEquals(10, CuratedAccentSeeds.map { it.argb }.distinct().size)
    }
}
