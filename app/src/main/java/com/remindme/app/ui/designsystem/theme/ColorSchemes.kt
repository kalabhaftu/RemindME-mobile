package com.remindme.app.ui.designsystem.theme

import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.ColorUtils
import com.remindme.app.ui.preferences.ColorPalettePreset
import com.remindme.app.ui.preferences.ThemeVariant

@Immutable
data class RemindMeExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color
)

val LocalRemindMeExtendedColors = staticCompositionLocalOf {
    lightExtendedColors()
}

fun lightExtendedColors(): RemindMeExtendedColors = RemindMeExtendedColors(
    success = Color(0xFF0E7C47),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFC8F7DC),
    onSuccessContainer = Color(0xFF033B1F),
    warning = Color(0xFFB45309),
    onWarning = Color(0xFFFFFFFF),
    warningContainer = Color(0xFFFEF0C7),
    onWarningContainer = Color(0xFF451A03),
    info = Color(0xFF0369A1),
    onInfo = Color(0xFFFFFFFF),
    infoContainer = Color(0xFFD6EEFF),
    onInfoContainer = Color(0xFF062C46)
)

fun darkExtendedColors(): RemindMeExtendedColors = RemindMeExtendedColors(
    success = Color(0xFF5EE8A0),
    onSuccess = Color(0xFF00391D),
    successContainer = Color(0xFF0A522E),
    onSuccessContainer = Color(0xFFC8F7DC),
    warning = Color(0xFFFBBF24),
    onWarning = Color(0xFF422006),
    warningContainer = Color(0xFF5C3408),
    onWarningContainer = Color(0xFFFEF0C7),
    info = Color(0xFF7DD3FC),
    onInfo = Color(0xFF082F49),
    infoContainer = Color(0xFF0D466D),
    onInfoContainer = Color(0xFFD6EEFF)
)

@Composable
fun resolveColorScheme(
    darkTheme: Boolean,
    amoled: Boolean,
    useDynamicColor: Boolean,
    palette: ColorPalettePreset,
    customAccentArgb: Long,
    themeVariant: ThemeVariant? = null
): ColorScheme {
    val context = LocalContext.current
    val baseScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (themeVariant != null) {
        materialVariantColorScheme(variant = themeVariant, darkTheme = darkTheme)
    } else if (palette == ColorPalettePreset.CUSTOM) {
        buildCustomColorScheme(
            seed = Color(customAccentArgb.toInt()),
            darkTheme = darkTheme
        )
    } else {
        curatedColorScheme(palette = palette, darkTheme = darkTheme, amoled = false)
    }

    return if (darkTheme && amoled) {
        baseScheme.toAmoledScheme()
    } else {
        baseScheme
    }
}

fun curatedColorScheme(
    palette: ColorPalettePreset,
    darkTheme: Boolean,
    amoled: Boolean = false
): ColorScheme {
    val base = when (palette) {
        ColorPalettePreset.COBALT -> if (darkTheme) CobaltDark else CobaltLight
        ColorPalettePreset.SAGE -> if (darkTheme) SageDark else SageLight
        ColorPalettePreset.TERRACOTTA -> if (darkTheme) TerracottaDark else TerracottaLight
        ColorPalettePreset.VIOLET -> if (darkTheme) VioletDark else VioletLight
        ColorPalettePreset.OCEAN -> if (darkTheme) OceanDark else OceanLight
        ColorPalettePreset.CUSTOM -> if (darkTheme) CobaltDark else CobaltLight
    }
    return if (darkTheme && amoled) base.toAmoledScheme() else base
}

fun ColorScheme.toAmoledScheme(): ColorScheme = copy(
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceDim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0B0D12),
    surfaceContainer = Color(0xFF12161E),
    surfaceContainerHigh = Color(0xFF1A1F2B),
    surfaceContainerHighest = Color(0xFF232938),
    surfaceBright = Color(0xFF232938),
    outlineVariant = Color(0xFF2B3242)
)

internal fun accessibleContentColor(background: Color): Color {
    val bgInt = background.toArgb()
    val whiteContrast = ColorUtils.calculateContrast(android.graphics.Color.WHITE, bgInt)
    val darkInt = android.graphics.Color.rgb(16, 19, 26)
    val darkContrast = ColorUtils.calculateContrast(darkInt, bgInt)
    return if (whiteContrast >= darkContrast) Color.White else Color(0xFF10131A)
}

internal fun ensureReadableAccent(accent: Color, onBackground: Color, isDark: Boolean): Color {
    var candidate = accent
    var steps = 0
    while (ColorUtils.calculateContrast(candidate.toArgb(), onBackground.toArgb()) < 4.5 && steps < 10) {
        candidate = if (isDark) lerp(candidate, Color.White, 0.12f) else lerp(candidate, Color(0xFF0A0D14), 0.12f)
        steps++
    }
    return candidate
}

fun buildCustomColorScheme(seed: Color, darkTheme: Boolean): ColorScheme {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val secondaryHsl = floatArrayOf((hsl[0] + 35f) % 360f, (hsl[1] * 0.55f).coerceIn(0.2f, 0.7f), hsl[2])
    val tertiaryHsl = floatArrayOf((hsl[0] + 150f) % 360f, (hsl[1] * 0.65f).coerceIn(0.25f, 0.75f), hsl[2])
    val secondarySeed = Color(ColorUtils.HSLToColor(secondaryHsl))
    val tertiarySeed = Color(ColorUtils.HSLToColor(tertiaryHsl))

    return if (darkTheme) {
        val bg = lerp(Color(0xFF0F1218), seed, 0.04f)
        val primary = ensureReadableAccent(lerp(seed, Color.White, 0.34f), bg, isDark = true)
        val primaryContainer = lerp(seed, Color(0xFF12151C), 0.55f)
        val secondary = ensureReadableAccent(lerp(secondarySeed, Color.White, 0.36f), bg, isDark = true)
        val secondaryContainer = lerp(secondarySeed, Color(0xFF12151C), 0.60f)
        val tertiary = ensureReadableAccent(lerp(tertiarySeed, Color.White, 0.36f), bg, isDark = true)
        val tertiaryContainer = lerp(tertiarySeed, Color(0xFF12151C), 0.58f)

        darkColorScheme(
            primary = primary,
            onPrimary = accessibleContentColor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = accessibleContentColor(primaryContainer),
            secondary = secondary,
            onSecondary = accessibleContentColor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = accessibleContentColor(secondaryContainer),
            tertiary = tertiary,
            onTertiary = accessibleContentColor(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = accessibleContentColor(tertiaryContainer),
            background = bg,
            onBackground = Color(0xFFE6EAF2),
            surface = bg,
            onSurface = Color(0xFFE6EAF2),
            surfaceVariant = lerp(Color(0xFF242A36), seed, 0.07f),
            onSurfaceVariant = Color(0xFFBFC6D4),
            surfaceContainerLowest = Color(0xFF0A0D12),
            surfaceContainerLow = lerp(Color(0xFF141821), seed, 0.04f),
            surfaceContainer = lerp(Color(0xFF191E29), seed, 0.05f),
            surfaceContainerHigh = lerp(Color(0xFF212735), seed, 0.06f),
            surfaceContainerHighest = lerp(Color(0xFF2A3142), seed, 0.07f),
            outline = Color(0xFF8C94A6),
            outlineVariant = Color(0xFF394152),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        val bg = lerp(Color(0xFFFAFBFD), seed, 0.02f)
        val primary = ensureReadableAccent(lerp(seed, Color(0xFF0A0D14), 0.08f), bg, isDark = false)
        val primaryContainer = lerp(seed, Color.White, 0.80f)
        val secondary = ensureReadableAccent(lerp(secondarySeed, Color(0xFF0A0D14), 0.12f), bg, isDark = false)
        val secondaryContainer = lerp(secondarySeed, Color.White, 0.82f)
        val tertiary = ensureReadableAccent(lerp(tertiarySeed, Color(0xFF0A0D14), 0.10f), bg, isDark = false)
        val tertiaryContainer = lerp(tertiarySeed, Color.White, 0.80f)

        lightColorScheme(
            primary = primary,
            onPrimary = accessibleContentColor(primary),
            primaryContainer = primaryContainer,
            onPrimaryContainer = accessibleContentColor(primaryContainer),
            secondary = secondary,
            onSecondary = accessibleContentColor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = accessibleContentColor(secondaryContainer),
            tertiary = tertiary,
            onTertiary = accessibleContentColor(tertiary),
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = accessibleContentColor(tertiaryContainer),
            background = bg,
            onBackground = Color(0xFF161A22),
            surface = bg,
            onSurface = Color(0xFF161A22),
            surfaceVariant = lerp(Color(0xFFE5E9F2), seed, 0.06f),
            onSurfaceVariant = Color(0xFF454C5C),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = lerp(Color(0xFFF4F6FA), seed, 0.03f),
            surfaceContainer = lerp(Color(0xFFEEF1F7), seed, 0.04f),
            surfaceContainerHigh = lerp(Color(0xFFE7EBF3), seed, 0.05f),
            surfaceContainerHighest = lerp(Color(0xFFE0E5EF), seed, 0.06f),
            outline = Color(0xFF747B8C),
            outlineVariant = Color(0xFFC6CCD8),
            error = Color(0xFFBA1A1A),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF410002)
        )
    }
}

private val CobaltLight = lightColorScheme(
    primary = Color(0xFF1E56D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF001849),
    secondary = Color(0xFF515E78),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E2FC),
    onSecondaryContainer = Color(0xFF0E1B32),
    tertiary = Color(0xFF0E7490),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDEFFD),
    onTertiaryContainer = Color(0xFF002530),
    background = Color(0xFFF9FAFE),
    onBackground = Color(0xFF161A24),
    surface = Color(0xFFF9FAFE),
    onSurface = Color(0xFF161A24),
    surfaceVariant = Color(0xFFE2E6F2),
    onSurfaceVariant = Color(0xFF444A59),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F5FB),
    surfaceContainer = Color(0xFFECEFF8),
    surfaceContainerHigh = Color(0xFFE6EAF5),
    surfaceContainerHighest = Color(0xFFDFE4F1),
    outline = Color(0xFF747B8C),
    outlineVariant = Color(0xFFC4C9D6),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val CobaltDark = darkColorScheme(
    primary = Color(0xFFADC6FF),
    onPrimary = Color(0xFF002B75),
    primaryContainer = Color(0xFF0C40AE),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFB9C6E4),
    onSecondary = Color(0xFF233048),
    secondaryContainer = Color(0xFF394760),
    onSecondaryContainer = Color(0xFFD7E2FC),
    tertiary = Color(0xFF7AD7F4),
    onTertiary = Color(0xFF003544),
    tertiaryContainer = Color(0xFF004E63),
    onTertiaryContainer = Color(0xFFCDEFFD),
    background = Color(0xFF0F131C),
    onBackground = Color(0xFFE3E7F0),
    surface = Color(0xFF0F131C),
    onSurface = Color(0xFFE3E7F0),
    surfaceVariant = Color(0xFF282E3B),
    onSurfaceVariant = Color(0xFFC0C6D4),
    surfaceContainerLowest = Color(0xFF0A0D14),
    surfaceContainerLow = Color(0xFF161B26),
    surfaceContainer = Color(0xFF1B212E),
    surfaceContainerHigh = Color(0xFF232938),
    surfaceContainerHighest = Color(0xFF2B3345),
    outline = Color(0xFF8C93A4),
    outlineVariant = Color(0xFF3E4554),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val SageLight = lightColorScheme(
    primary = Color(0xFF246A49),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBCF0D2),
    onPrimaryContainer = Color(0xFF002112),
    secondary = Color(0xFF4D6356),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD0E8D8),
    onSecondaryContainer = Color(0xFF0B1F15),
    tertiary = Color(0xFF9E5A1E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEC2),
    onTertiaryContainer = Color(0xFF331800),
    background = Color(0xFFF8FBF8),
    onBackground = Color(0xFF161D19),
    surface = Color(0xFFF8FBF8),
    onSurface = Color(0xFF161D19),
    surfaceVariant = Color(0xFFDFE7E1),
    onSurfaceVariant = Color(0xFF414A44),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F6F2),
    surfaceContainer = Color(0xFFEBF1EC),
    surfaceContainerHigh = Color(0xFFE4ECE6),
    surfaceContainerHighest = Color(0xFFDDE6DF),
    outline = Color(0xFF717A74),
    outlineVariant = Color(0xFFC1CAC3),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val SageDark = darkColorScheme(
    primary = Color(0xFF8FD6B0),
    onPrimary = Color(0xFF003821),
    primaryContainer = Color(0xFF0C5134),
    onPrimaryContainer = Color(0xFFBCF0D2),
    secondary = Color(0xFFB4CCBC),
    onSecondary = Color(0xFF203529),
    secondaryContainer = Color(0xFF364B3F),
    onSecondaryContainer = Color(0xFFD0E8D8),
    tertiary = Color(0xFFF5BC87),
    onTertiary = Color(0xFF4E2700),
    tertiaryContainer = Color(0xFF703B04),
    onTertiaryContainer = Color(0xFFFFDEC2),
    background = Color(0xFF0E1511),
    onBackground = Color(0xFFE0E8E2),
    surface = Color(0xFF0E1511),
    onSurface = Color(0xFFE0E8E2),
    surfaceVariant = Color(0xFF26302A),
    onSurfaceVariant = Color(0xFFBCC7BF),
    surfaceContainerLowest = Color(0xFF090F0B),
    surfaceContainerLow = Color(0xFF151D18),
    surfaceContainer = Color(0xFF1A231E),
    surfaceContainerHigh = Color(0xFF222C26),
    surfaceContainerHighest = Color(0xFF2B362F),
    outline = Color(0xFF88938B),
    outlineVariant = Color(0xFF3C4740),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val TerracottaLight = lightColorScheme(
    primary = Color(0xFFB5492F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBD2),
    onPrimaryContainer = Color(0xFF3D0700),
    secondary = Color(0xFF745850),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEDBD2),
    onSecondaryContainer = Color(0xFF2B1610),
    tertiary = Color(0xFF1D6A6C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB9F0F1),
    onTertiaryContainer = Color(0xFF002021),
    background = Color(0xFFFFF9F7),
    onBackground = Color(0xFF221917),
    surface = Color(0xFFFFF9F7),
    onSurface = Color(0xFF221917),
    surfaceVariant = Color(0xFFF3DFDA),
    onSurfaceVariant = Color(0xFF52433F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF1EE),
    surfaceContainer = Color(0xFFF8EAE6),
    surfaceContainerHigh = Color(0xFFF2E3DF),
    surfaceContainerHighest = Color(0xFFECDDD8),
    outline = Color(0xFF84736E),
    outlineVariant = Color(0xFFD7C2BC),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val TerracottaDark = darkColorScheme(
    primary = Color(0xFFFFB4A1),
    onPrimary = Color(0xFF651404),
    primaryContainer = Color(0xFF8F2E18),
    onPrimaryContainer = Color(0xFFFFDBD2),
    secondary = Color(0xFFE5BEB4),
    onSecondary = Color(0xFF432A24),
    secondaryContainer = Color(0xFF5B4039),
    onSecondaryContainer = Color(0xFFFEDBD2),
    tertiary = Color(0xFF8BD4D5),
    onTertiary = Color(0xFF003738),
    tertiaryContainer = Color(0xFF024F51),
    onTertiaryContainer = Color(0xFFB9F0F1),
    background = Color(0xFF19110F),
    onBackground = Color(0xFFF0DFDB),
    surface = Color(0xFF19110F),
    onSurface = Color(0xFFF0DFDB),
    surfaceVariant = Color(0xFF362825),
    onSurfaceVariant = Color(0xFFD6C2BC),
    surfaceContainerLowest = Color(0xFF130C0A),
    surfaceContainerLow = Color(0xFF221916),
    surfaceContainer = Color(0xFF281E1B),
    surfaceContainerHigh = Color(0xFF332723),
    surfaceContainerHighest = Color(0xFF3E312C),
    outline = Color(0xFFA08D88),
    outlineVariant = Color(0xFF51413D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val VioletLight = lightColorScheme(
    primary = Color(0xFF5B3EE4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE5DEFF),
    onPrimaryContainer = Color(0xFF180064),
    secondary = Color(0xFF5F5A74),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5DFF9),
    onSecondaryContainer = Color(0xFF1B172E),
    tertiary = Color(0xFF0E7668),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB8F2E7),
    onTertiaryContainer = Color(0xFF00201B),
    background = Color(0xFFFCF9FF),
    onBackground = Color(0xFF1B1923),
    surface = Color(0xFFFCF9FF),
    onSurface = Color(0xFF1B1923),
    surfaceVariant = Color(0xFFE8E2F2),
    onSurfaceVariant = Color(0xFF494555),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F1FC),
    surfaceContainer = Color(0xFFEFEAF7),
    surfaceContainerHigh = Color(0xFFE9E4F2),
    surfaceContainerHighest = Color(0xFFE2DDEC),
    outline = Color(0xFF7A7586),
    outlineVariant = Color(0xFFC9C4D6),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val VioletDark = darkColorScheme(
    primary = Color(0xFFC9BFFF),
    onPrimary = Color(0xFF2C009B),
    primaryContainer = Color(0xFF4320CA),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondary = Color(0xFFC9C3DD),
    onSecondary = Color(0xFF302C44),
    secondaryContainer = Color(0xFF47425B),
    onSecondaryContainer = Color(0xFFE5DFF9),
    tertiary = Color(0xFF8CD5CA),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF005046),
    onTertiaryContainer = Color(0xFFB8F2E7),
    background = Color(0xFF12101A),
    onBackground = Color(0xFFE6E1EE),
    surface = Color(0xFF12101A),
    onSurface = Color(0xFFE6E1EE),
    surfaceVariant = Color(0xFF2B2738),
    onSurfaceVariant = Color(0xFFC8C2D4),
    surfaceContainerLowest = Color(0xFF0C0A12),
    surfaceContainerLow = Color(0xFF1A1724),
    surfaceContainer = Color(0xFF201D2B),
    surfaceContainerHigh = Color(0xFF292536),
    surfaceContainerHighest = Color(0xFF332E42),
    outline = Color(0xFF938D9F),
    outlineVariant = Color(0xFF454052),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val OceanLight = lightColorScheme(
    primary = Color(0xFF00687B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB7ECFF),
    onPrimaryContainer = Color(0xFF001F27),
    secondary = Color(0xFF4B626B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCEE7F0),
    onSecondaryContainer = Color(0xFF061E26),
    tertiary = Color(0xFFB24C59),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9DC),
    onTertiaryContainer = Color(0xFF3F0010),
    background = Color(0xFFF6FBFD),
    onBackground = Color(0xFF151D20),
    surface = Color(0xFFF6FBFD),
    onSurface = Color(0xFF151D20),
    surfaceVariant = Color(0xFFDCE6EA),
    onSurfaceVariant = Color(0xFF3E494E),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF6F9),
    surfaceContainer = Color(0xFFE8F0F4),
    surfaceContainerHigh = Color(0xFFE1EAEF),
    surfaceContainerHighest = Color(0xFFDAE4EA),
    outline = Color(0xFF6F7A7F),
    outlineVariant = Color(0xFFBFC9CE),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF7FD5EB),
    onPrimary = Color(0xFF003641),
    primaryContainer = Color(0xFF004E5E),
    onPrimaryContainer = Color(0xFFB7ECFF),
    secondary = Color(0xFFB2CAD4),
    onSecondary = Color(0xFF1D333B),
    secondaryContainer = Color(0xFF344A52),
    onSecondaryContainer = Color(0xFFCEE7F0),
    tertiary = Color(0xFFFFB2BB),
    onTertiary = Color(0xFF660F20),
    tertiaryContainer = Color(0xFF8C2837),
    onTertiaryContainer = Color(0xFFFFD9DC),
    background = Color(0xFF0B1417),
    onBackground = Color(0xFFDEE6EA),
    surface = Color(0xFF0B1417),
    onSurface = Color(0xFFDEE6EA),
    surfaceVariant = Color(0xFF232F34),
    onSurfaceVariant = Color(0xFFB9C6CC),
    surfaceContainerLowest = Color(0xFF070E10),
    surfaceContainerLow = Color(0xFF121C20),
    surfaceContainer = Color(0xFF172227),
    surfaceContainerHigh = Color(0xFF1E2B31),
    surfaceContainerHighest = Color(0xFF26353C),
    outline = Color(0xFF869297),
    outlineVariant = Color(0xFF3B474C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)
