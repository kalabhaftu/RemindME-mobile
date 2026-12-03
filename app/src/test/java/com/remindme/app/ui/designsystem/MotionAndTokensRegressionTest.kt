package com.remindme.app.ui.designsystem

import androidx.compose.animation.core.SnapSpec
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.remindme.app.ui.designsystem.motion.EffectiveMotionMode
import com.remindme.app.ui.designsystem.motion.RemindMeMotion
import com.remindme.app.ui.designsystem.tokens.SizeTokens
import com.remindme.app.ui.preferences.CuratedAccentSeeds
import com.remindme.app.ui.preferences.MotionPreference
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests guarding motion scheme specs, size token ordering, and localized seed metadata. */
class MotionAndTokensRegressionTest {

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Test
    fun motionOff_usesInstantSnapSpecsAcrossMaterialMotionScheme() {
        val motion = RemindMeMotion.resolve(
            preference = MotionPreference.OFF,
            disableNonEssential = false,
            systemAnimatorScale = 1f
        )

        assertTrue(motion.isOff)
        assertTrue(motion.mode == EffectiveMotionMode.OFF)

        val scheme = motion.toMaterialMotionScheme()
        assertTrue(scheme.defaultSpatialSpec<Float>() is SnapSpec<*>)
        assertTrue(scheme.fastSpatialSpec<Float>() is SnapSpec<*>)
        assertTrue(scheme.slowSpatialSpec<Float>() is SnapSpec<*>)
        assertTrue(scheme.defaultEffectsSpec<Float>() is SnapSpec<*>)
        assertTrue(scheme.fastEffectsSpec<Float>() is SnapSpec<*>)
        assertTrue(scheme.slowEffectsSpec<Float>() is SnapSpec<*>)
    }

    @Test
    fun followSystem_withZeroSystemAnimatorScale_forcesMotionOff() {
        val motion = RemindMeMotion.resolve(
            preference = MotionPreference.FOLLOW_SYSTEM,
            disableNonEssential = false,
            systemAnimatorScale = 0f
        )
        assertTrue(motion.isOff)
        assertTrue(motion.isReducedOrOff)
    }

    @Test
    fun sizeTokens_andCuratedAccentSeedsMaintainInvariants() {
        assertTrue(SizeTokens.borderHairline < SizeTokens.borderSelected)
        assertTrue(SizeTokens.borderSelected < SizeTokens.borderFocus)
        assertTrue(SizeTokens.swatchDefault < SizeTokens.swatchSelected)
        assertTrue(SizeTokens.maxCrashDialogHeight >= SizeTokens.avatarLg)

        assertTrue(CuratedAccentSeeds.isNotEmpty())
        CuratedAccentSeeds.forEach { seed ->
            assertTrue("Missing labelRes for ${seed.name}", seed.labelRes != 0)
        }
    }
}
