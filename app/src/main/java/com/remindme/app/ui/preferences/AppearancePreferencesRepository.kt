package com.remindme.app.ui.preferences

import android.content.Context
import android.os.Build
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "appearance_preferences"
)

val LocalAppearancePreferencesRepository = staticCompositionLocalOf<AppearancePreferencesRepository?> { null }

class AppearancePreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val THEME_VARIANT = stringPreferencesKey("theme_variant")
        val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
        val CONTENT_DENSITY = stringPreferencesKey("content_density")
        val MOTION_PREFERENCE = stringPreferencesKey("motion_preference")
        val DISABLE_NONESSENTIAL_ANIMATIONS = booleanPreferencesKey("disable_nonessential_animations")
    }

    val preferences: Flow<AppearancePreferences> = context.appearanceDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw exception
        }
        .map { prefs ->
            val defaultDynamic = isDynamicColorSupported()
            AppearancePreferences(
                themeMode = prefs[Keys.THEME_MODE]
                    ?.let { raw -> ThemeMode.entries.find { it.name == raw } }
                    ?: ThemeMode.SYSTEM,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: defaultDynamic,
                colorPalette = prefs[Keys.COLOR_PALETTE]
                    ?.let { raw -> ColorPalettePreset.entries.find { it.name == raw } }
                    ?: ColorPalettePreset.COBALT,
                themeVariant = prefs[Keys.THEME_VARIANT]
                    ?.let { raw -> ThemeVariant.entries.find { it.name == raw } }
                    ?: if (prefs.contains(Keys.COLOR_PALETTE)) null else ThemeVariant.BASELINE,
                customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFF2563EB,
                contentDensity = prefs[Keys.CONTENT_DENSITY]
                    ?.let { raw -> ContentDensity.entries.find { it.name == raw } }
                    ?: ContentDensity.STANDARD,
                motionPreference = prefs[Keys.MOTION_PREFERENCE]
                    ?.let { raw -> MotionPreference.entries.find { it.name == raw } }
                    ?: MotionPreference.FOLLOW_SYSTEM,
                disableNonEssentialAnimations = prefs[Keys.DISABLE_NONESSENTIAL_ANIMATIONS] ?: false
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.appearanceDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.appearanceDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setColorPalette(preset: ColorPalettePreset) {
        context.appearanceDataStore.edit {
            it[Keys.COLOR_PALETTE] = preset.name
            it.remove(Keys.THEME_VARIANT)
            it[Keys.USE_DYNAMIC_COLOR] = false
        }
    }

    suspend fun setThemeVariant(variant: ThemeVariant) {
        context.appearanceDataStore.edit {
            it[Keys.THEME_VARIANT] = variant.name
            it[Keys.USE_DYNAMIC_COLOR] = false
        }
    }

    suspend fun setCustomAccentArgb(argb: Long) {
        context.appearanceDataStore.edit {
            it[Keys.CUSTOM_ACCENT_ARGB] = argb
            it[Keys.COLOR_PALETTE] = ColorPalettePreset.CUSTOM.name
            it.remove(Keys.THEME_VARIANT)
            it[Keys.USE_DYNAMIC_COLOR] = false
        }
    }

    suspend fun setContentDensity(density: ContentDensity) {
        context.appearanceDataStore.edit { it[Keys.CONTENT_DENSITY] = density.name }
    }

    suspend fun setMotionPreference(motion: MotionPreference) {
        context.appearanceDataStore.edit { it[Keys.MOTION_PREFERENCE] = motion.name }
    }

    suspend fun setDisableNonEssentialAnimations(disable: Boolean) {
        context.appearanceDataStore.edit { it[Keys.DISABLE_NONESSENTIAL_ANIMATIONS] = disable }
    }

    suspend fun resetToDefaults() {
        context.appearanceDataStore.edit { it.clear() }
    }

    companion object {
        fun isDynamicColorSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
}
