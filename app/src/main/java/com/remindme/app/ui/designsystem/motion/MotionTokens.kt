package com.remindme.app.ui.designsystem.motion

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import com.remindme.app.ui.preferences.MotionPreference

enum class EffectiveMotionMode {
    EXPRESSIVE,
    REDUCED,
    OFF
}

@Immutable
data class RemindMeMotion(
    val mode: EffectiveMotionMode = EffectiveMotionMode.EXPRESSIVE,
    val nonEssentialDisabled: Boolean = false
) {
    val isExpressive: Boolean
        get() = mode == EffectiveMotionMode.EXPRESSIVE && !nonEssentialDisabled

    val isReducedOrOff: Boolean
        get() = mode != EffectiveMotionMode.EXPRESSIVE || nonEssentialDisabled

    val isOff: Boolean
        get() = mode == EffectiveMotionMode.OFF

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    fun toMaterialMotionScheme(): MotionScheme = when {
        isOff -> InstantMotionScheme
        isExpressive -> MotionScheme.expressive()
        else -> MotionScheme.standard()
    }

    fun <T> spatialSpec(): FiniteAnimationSpec<T> = when {
        isOff -> snap()
        isReducedOrOff -> tween(durationMillis = REDUCED_DURATION_MS)
        else -> spring(dampingRatio = 0.78f, stiffness = 420f)
    }

    fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = when {
        isOff -> snap()
        isReducedOrOff -> tween(durationMillis = FAST_REDUCED_DURATION_MS)
        else -> spring(dampingRatio = 0.85f, stiffness = 700f)
    }

    fun <T> effectsSpec(): FiniteAnimationSpec<T> = when {
        isOff -> snap()
        isReducedOrOff -> tween(durationMillis = REDUCED_DURATION_MS)
        else -> tween(durationMillis = EFFECTS_DURATION_MS)
    }

    fun screenEnter(forward: Boolean = true): EnterTransition = when {
        isOff -> EnterTransition.None
        isReducedOrOff -> fadeIn(animationSpec = tween(REDUCED_DURATION_MS))
        else -> fadeIn(animationSpec = tween(EFFECTS_DURATION_MS)) +
            slideInHorizontally(animationSpec = spatialSpec()) { width ->
                if (forward) width / 8 else -width / 8
            }
    }

    fun screenExit(forward: Boolean = true): ExitTransition = when {
        isOff -> ExitTransition.None
        isReducedOrOff -> fadeOut(animationSpec = tween(FAST_REDUCED_DURATION_MS))
        else -> fadeOut(animationSpec = tween(FAST_EFFECTS_DURATION_MS)) +
            slideOutHorizontally(animationSpec = spatialSpec()) { width ->
                if (forward) -width / 10 else width / 10
            }
    }

    fun tabEnter(): EnterTransition = when {
        isOff -> EnterTransition.None
        isReducedOrOff -> fadeIn(animationSpec = tween(FAST_REDUCED_DURATION_MS))
        else -> fadeIn(animationSpec = tween(EFFECTS_DURATION_MS)) +
            scaleIn(initialScale = 0.98f, animationSpec = fastSpatialSpec())
    }

    fun tabExit(): ExitTransition = when {
        isOff -> ExitTransition.None
        isReducedOrOff -> fadeOut(animationSpec = tween(FAST_REDUCED_DURATION_MS))
        else -> fadeOut(animationSpec = tween(FAST_EFFECTS_DURATION_MS)) +
            scaleOut(targetScale = 0.98f, animationSpec = fastSpatialSpec())
    }

    fun expandContent(): EnterTransition = when {
        isOff -> EnterTransition.None
        isReducedOrOff -> fadeIn(animationSpec = tween(FAST_REDUCED_DURATION_MS))
        else -> fadeIn(animationSpec = tween(EFFECTS_DURATION_MS)) +
            expandVertically(animationSpec = spatialSpec())
    }

    fun collapseContent(): ExitTransition = when {
        isOff -> ExitTransition.None
        isReducedOrOff -> fadeOut(animationSpec = tween(FAST_REDUCED_DURATION_MS))
        else -> fadeOut(animationSpec = tween(FAST_EFFECTS_DURATION_MS)) +
            shrinkVertically(animationSpec = spatialSpec())
    }

    fun performActionHaptic(haptic: HapticFeedback) {
        if (!isOff) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun performSelectionHaptic(haptic: HapticFeedback) {
        if (isExpressive) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    companion object {
        const val SKELETON_PULSE_DURATION_MS = 850
        private const val EFFECTS_DURATION_MS = 220
        private const val FAST_EFFECTS_DURATION_MS = 140
        private const val REDUCED_DURATION_MS = 150
        private const val FAST_REDUCED_DURATION_MS = 90

        @OptIn(ExperimentalMaterial3ExpressiveApi::class)
        private object InstantMotionScheme : MotionScheme {
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()
            override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()
            override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()
            override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = snap()
            override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = snap()
            override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = snap()
        }

        fun resolve(
            preference: MotionPreference,
            disableNonEssential: Boolean,
            systemAnimatorScale: Float
        ): RemindMeMotion {
            val resolvedMode = when (preference) {
                MotionPreference.EXPRESSIVE -> EffectiveMotionMode.EXPRESSIVE
                MotionPreference.REDUCED -> EffectiveMotionMode.REDUCED
                MotionPreference.OFF -> EffectiveMotionMode.OFF
                MotionPreference.FOLLOW_SYSTEM -> when {
                    systemAnimatorScale <= 0f -> EffectiveMotionMode.OFF
                    systemAnimatorScale < 0.75f -> EffectiveMotionMode.REDUCED
                    else -> EffectiveMotionMode.EXPRESSIVE
                }
            }
            return RemindMeMotion(
                mode = resolvedMode,
                nonEssentialDisabled = disableNonEssential
            )
        }
    }
}

fun readSystemAnimatorDurationScale(context: Context): Float = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1.0f
    )
}.getOrDefault(1.0f)

@Composable
fun rememberRemindMeMotion(
    preference: MotionPreference,
    disableNonEssential: Boolean
): RemindMeMotion {
    val context = LocalContext.current
    var systemScale by remember(context) {
        mutableFloatStateOf(readSystemAnimatorDurationScale(context))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                systemScale = readSystemAnimatorDurationScale(context)
            }
        }
        runCatching {
            resolver.registerContentObserver(uri, false, observer)
        }
        systemScale = readSystemAnimatorDurationScale(context)
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
        }
    }

    return remember(preference, disableNonEssential, systemScale) {
        RemindMeMotion.resolve(
            preference = preference,
            disableNonEssential = disableNonEssential,
            systemAnimatorScale = systemScale
        )
    }
}

val LocalRemindMeMotion = staticCompositionLocalOf { RemindMeMotion() }
