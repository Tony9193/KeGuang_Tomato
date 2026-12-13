package com.yl.focus.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * Classic 3-preset Material seeds used across all four Material Design generations.
 */
internal data class MaterialSeed(
    val primary500: Color,
    val primary700: Color,
    val primary300: Color,
    val primary800: Color,
    val primary900: Color,
    val accentLight: Color,
    val accentDark: Color,
    val tertiaryLight: Color,
    val tertiaryDark: Color,
    val m3LightContainer: Color,
    val m3LightOnContainer: Color,
    val m3DarkContainer: Color,
    val m3DarkOnContainer: Color,
    val m3LightBg: Color,
    val m3LightSurface: Color,
    val m3LightSurfaceHigh: Color,
    val m3DarkBg: Color,
    val m3DarkSurface: Color,
    val m3DarkSurfaceHigh: Color,
    val expressiveLightContainer: Color,
    val expressiveLightOnContainer: Color,
    val expressiveDarkContainer: Color,
    val expressiveDarkOnContainer: Color,
)

private val IndigoPinkSeed = MaterialSeed(
    primary500 = Color(0xFF3F51B5),
    primary700 = Color(0xFF303F9F),
    primary300 = Color(0xFF7986CB),
    primary800 = Color(0xFF283593),
    primary900 = Color(0xFF1A237E),
    accentLight = Color(0xFFFF4081),
    accentDark = Color(0xFFFF4081),
    tertiaryLight = Color(0xFFE91E63),
    tertiaryDark = Color(0xFFFF80AB),
    m3LightContainer = Color(0xFFDDE1FF),
    m3LightOnContainer = Color(0xFF001453),
    m3DarkContainer = Color(0xFF27368A),
    m3DarkOnContainer = Color(0xFFDDE1FF),
    m3LightBg = Color(0xFFFBF8FF),
    m3LightSurface = Color(0xFFF1EFF9),
    m3LightSurfaceHigh = Color(0xFFE6E3F2),
    m3DarkBg = Color(0xFF12131A),
    m3DarkSurface = Color(0xFF1E1F28),
    m3DarkSurfaceHigh = Color(0xFF292B36),
    expressiveLightContainer = Color(0xFFC5CEFF),
    expressiveLightOnContainer = Color(0xFF081452),
    expressiveDarkContainer = Color(0xFF3142A8),
    expressiveDarkOnContainer = Color(0xFFE8EBFF),
)

private val TealAmberSeed = MaterialSeed(
    primary500 = Color(0xFF009688),
    primary700 = Color(0xFF00796B),
    primary300 = Color(0xFF4DB6AC),
    primary800 = Color(0xFF00695C),
    primary900 = Color(0xFF004D40),
    accentLight = Color(0xFFFF6D00),
    accentDark = Color(0xFFFFAB40),
    tertiaryLight = Color(0xFFE65100),
    tertiaryDark = Color(0xFFFFB74D),
    m3LightContainer = Color(0xFFB2F1E8),
    m3LightOnContainer = Color(0xFF00201C),
    m3DarkContainer = Color(0xFF005048),
    m3DarkOnContainer = Color(0xFFB2F1E8),
    m3LightBg = Color(0xFFF4FBF9),
    m3LightSurface = Color(0xFFE9F4F1),
    m3LightSurfaceHigh = Color(0xFFDCECE7),
    m3DarkBg = Color(0xFF0F1514),
    m3DarkSurface = Color(0xFF192220),
    m3DarkSurfaceHigh = Color(0xFF232E2C),
    expressiveLightContainer = Color(0xFF8BE8DC),
    expressiveLightOnContainer = Color(0xFF00201C),
    expressiveDarkContainer = Color(0xFF00635A),
    expressiveDarkOnContainer = Color(0xFFD4FFF9),
)

private val BlueCoralSeed = MaterialSeed(
    primary500 = Color(0xFF2196F3),
    primary700 = Color(0xFF1976D2),
    primary300 = Color(0xFF64B5F6),
    primary800 = Color(0xFF1565C0),
    primary900 = Color(0xFF0D47A1),
    accentLight = Color(0xFFFF5252),
    accentDark = Color(0xFFFF6E6E),
    tertiaryLight = Color(0xFFD81B60),
    tertiaryDark = Color(0xFFFF8A80),
    m3LightContainer = Color(0xFFD1E4FF),
    m3LightOnContainer = Color(0xFF001D36),
    m3DarkContainer = Color(0xFF00497D),
    m3DarkOnContainer = Color(0xFFD1E4FF),
    m3LightBg = Color(0xFFF7F9FF),
    m3LightSurface = Color(0xFFECF1FA),
    m3LightSurfaceHigh = Color(0xFFE1E8F4),
    m3DarkBg = Color(0xFF10141A),
    m3DarkSurface = Color(0xFF1B2029),
    m3DarkSurfaceHigh = Color(0xFF252B36),
    expressiveLightContainer = Color(0xFFAED0FF),
    expressiveLightOnContainer = Color(0xFF001A33),
    expressiveDarkContainer = Color(0xFF0F5CA0),
    expressiveDarkOnContainer = Color(0xFFDFEEFF),
)

private fun seedFor(preset: ColorPreset): MaterialSeed = when (preset) {
    ColorPreset.INDIGO_PINK -> IndigoPinkSeed
    ColorPreset.TEAL_AMBER -> TealAmberSeed
    ColorPreset.BLUE_CORAL -> BlueCoralSeed
    ColorPreset.SYSTEM_DYNAMIC -> IndigoPinkSeed
}

internal fun contrastOn(color: Color): Color =
    if (color.luminance() > 0.44f) Color(0xFF111111) else Color.White

internal fun darkenColor(color: Color, fraction: Float = 0.24f): Color =
    lerp(color, Color.Black, fraction.coerceIn(0f, 0.8f))

internal fun lightenColor(color: Color, fraction: Float = 0.24f): Color =
    lerp(color, Color.White, fraction.coerceIn(0f, 0.8f))

internal fun buildHeatScale(primary: Color, surface: Color, dark: Boolean): List<Color> = if (dark) {
    listOf(
        lerp(surface, Color.White, 0.06f),
        lerp(surface, primary, 0.32f),
        lerp(surface, primary, 0.56f),
        lerp(surface, primary, 0.78f),
        lightenColor(primary, 0.22f),
    )
} else {
    listOf(
        lerp(surface, primary, 0.08f),
        lerp(surface, primary, 0.28f),
        lerp(surface, primary, 0.52f),
        lerp(surface, primary, 0.78f),
        darkenColor(primary, 0.18f),
    )
}

/**
 * Material Design 1 (2014 Android 5.0 Lollipop - Quantum Paper):
 * Pure white paper cards (#FFFFFF) over tactile #EEEEEE canvas (dark: #424242 cards over #303030),
 * bold 500 colored App Bar + 700 darker status bar, contrasting high-chroma A200/A400 FAB accent.
 */
private fun buildMaterial1Palette(seed: MaterialSeed, dark: Boolean): AppColors = if (!dark) {
    val bg = Color(0xFFEEEEEE)
    val surface = Color(0xFFFFFFFF)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = Color(0xFFFAFAFA),
        surfaceContainerLow = Color(0xFFFAFAFA),
        surfaceContainerHigh = Color(0xFFE8E8E8),
        textPrimary = Color(0xFF212121),
        textSecondary = Color(0xFF757575),
        outline = Color(0xFFDADADA),
        divider = Color(0x1F000000),
        primary = seed.primary500,
        onPrimary = Color.White,
        primaryDark = seed.primary700,
        primaryContainer = lerp(Color.White, seed.primary500, 0.14f),
        onPrimaryContainer = seed.primary700,
        accent = seed.accentLight,
        onAccent = contrastOn(seed.accentLight),
        tertiary = seed.tertiaryLight,
        onTertiary = contrastOn(seed.tertiaryLight),
        success = Color(0xFF4CAF50),
        danger = Color(0xFFF44336),
        heatScale = buildHeatScale(seed.primary500, bg, dark = false),
    )
} else {
    val bg = Color(0xFF303030)
    val surface = Color(0xFF424242)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = Color(0xFF4F4F4F),
        surfaceContainerLow = Color(0xFF383838),
        surfaceContainerHigh = Color(0xFF525252),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFBDBDBD),
        outline = Color(0xFF5C5C5C),
        divider = Color(0x1FFFFFFF),
        primary = seed.primary700,
        onPrimary = Color.White,
        primaryDark = seed.primary900,
        primaryContainer = lerp(surface, seed.primary300, 0.24f),
        onPrimaryContainer = Color.White,
        accent = seed.accentDark,
        onAccent = contrastOn(seed.accentDark),
        tertiary = seed.tertiaryDark,
        onTertiary = contrastOn(seed.tertiaryDark),
        success = Color(0xFF66BB6A),
        danger = Color(0xFFEF5350),
        heatScale = buildHeatScale(seed.primary300, surface, dark = true),
    )
}

/**
 * Material Design 2 (2018 Android 9/10 - Material Theming):
 * Crisp white #FFFFFF cards on #FAFAFA with 1dp #DADCE0 outlines; iconic #121212 dark canvas
 * with white-tint elevation overlays (#1E1E1E / #272727).
 */
private fun buildMaterial2Palette(seed: MaterialSeed, dark: Boolean): AppColors = if (!dark) {
    val primary = if (seed == BlueCoralSeed) Color(0xFF1A73E8) else seed.primary500
    val bg = Color(0xFFFAFAFA)
    val surface = Color(0xFFFFFFFF)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = Color(0xFFF1F3F4),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFF1F3F4),
        textPrimary = Color(0xFF202124),
        textSecondary = Color(0xFF5F6368),
        outline = Color(0xFFDADCE0),
        divider = Color(0xFFE8EAED),
        primary = primary,
        onPrimary = Color.White,
        primaryDark = darkenColor(primary, 0.2f),
        primaryContainer = lerp(Color.White, primary, 0.12f),
        onPrimaryContainer = primary,
        accent = primary,
        onAccent = Color.White,
        tertiary = seed.accentLight,
        onTertiary = contrastOn(seed.accentLight),
        success = Color(0xFF1E8E3E),
        danger = Color(0xFFD93025),
        heatScale = buildHeatScale(primary, bg, dark = false),
    )
} else {
    val primary = seed.primary300
    val bg = Color(0xFF121212)
    val surface = Color(0xFF1E1E1E)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = Color(0xFF282828),
        surfaceContainerLow = Color(0xFF1B1B1B),
        surfaceContainerHigh = Color(0xFF2D2D2D),
        textPrimary = Color(0xFFE8EAED),
        textSecondary = Color(0xFF9AA0A6),
        outline = Color(0xFF3C4043),
        divider = Color(0xFF2F3134),
        primary = primary,
        onPrimary = contrastOn(primary),
        primaryDark = Color(0xFF121212),
        primaryContainer = lerp(surface, primary, 0.22f),
        onPrimaryContainer = lightenColor(primary, 0.35f),
        accent = primary,
        onAccent = contrastOn(primary),
        tertiary = seed.accentDark,
        onTertiary = contrastOn(seed.accentDark),
        success = Color(0xFF81C995),
        danger = Color(0xFFF28B82),
        heatScale = buildHeatScale(primary, surface, dark = true),
    )
}

/**
 * Material Design 3 (2021 Android 12 - Material You):
 * Shadowless tonal surface containers, calm pastel primary containers, large rounded corners.
 */
private fun buildMaterial3Palette(seed: MaterialSeed, dark: Boolean): AppColors = if (!dark) {
    val primary = darkenColor(seed.primary500, 0.08f)
    AppColors(
        background = seed.m3LightBg,
        surface = seed.m3LightSurface,
        surfaceElevated = seed.m3LightSurfaceHigh,
        surfaceContainerLow = seed.m3LightSurface,
        surfaceContainerHigh = seed.m3LightSurfaceHigh,
        textPrimary = Color(0xFF1B1B21),
        textSecondary = Color(0xFF47464F),
        outline = Color(0xFFC7C5D0),
        divider = Color(0xFFE2E0EC),
        primary = primary,
        onPrimary = Color.White,
        primaryDark = seed.primary700,
        primaryContainer = seed.m3LightContainer,
        onPrimaryContainer = seed.m3LightOnContainer,
        accent = primary,
        onAccent = Color.White,
        tertiary = seed.tertiaryLight,
        onTertiary = Color.White,
        success = Color(0xFF146C2E),
        danger = Color(0xFFBA1A1A),
        heatScale = buildHeatScale(primary, seed.m3LightSurface, dark = false),
    )
} else {
    val primary = lightenColor(seed.primary300, 0.22f)
    AppColors(
        background = seed.m3DarkBg,
        surface = seed.m3DarkSurface,
        surfaceElevated = seed.m3DarkSurfaceHigh,
        surfaceContainerLow = seed.m3DarkSurface,
        surfaceContainerHigh = seed.m3DarkSurfaceHigh,
        textPrimary = Color(0xFFE5E1EC),
        textSecondary = Color(0xFFC7C5D0),
        outline = Color(0xFF47464F),
        divider = Color(0xFF2F2E38),
        primary = primary,
        onPrimary = contrastOn(primary),
        primaryDark = seed.m3DarkBg,
        primaryContainer = seed.m3DarkContainer,
        onPrimaryContainer = seed.m3DarkOnContainer,
        accent = primary,
        onAccent = contrastOn(primary),
        tertiary = seed.tertiaryDark,
        onTertiary = contrastOn(seed.tertiaryDark),
        success = Color(0xFF6DD58C),
        danger = Color(0xFFFFB4AB),
        heatScale = buildHeatScale(primary, seed.m3DarkSurface, dark = true),
    )
}

/**
 * Material 3 Expressive (2025 Android 16):
 * High-chroma expressive color blocks, vivid tertiary pop, deep tonal contrast.
 */
private fun buildMaterial3ExpressivePalette(seed: MaterialSeed, dark: Boolean): AppColors = if (!dark) {
    val bg = lerp(seed.m3LightBg, seed.m3LightContainer, 0.24f)
    val surface = Color(0xFFFFFFFF)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = seed.expressiveLightContainer,
        surfaceContainerLow = lerp(Color.White, seed.m3LightContainer, 0.25f),
        surfaceContainerHigh = seed.expressiveLightContainer,
        textPrimary = Color(0xFF12111A),
        textSecondary = Color(0xFF423F52),
        outline = lerp(seed.primary500, Color.White, 0.65f),
        divider = lerp(seed.primary500, Color.White, 0.80f),
        primary = seed.primary500,
        onPrimary = Color.White,
        primaryDark = seed.primary700,
        primaryContainer = seed.expressiveLightContainer,
        onPrimaryContainer = seed.expressiveLightOnContainer,
        accent = seed.accentLight,
        onAccent = contrastOn(seed.accentLight),
        tertiary = seed.accentLight,
        onTertiary = contrastOn(seed.accentLight),
        success = Color(0xFF008955),
        danger = Color(0xFFD50032),
        heatScale = buildHeatScale(seed.primary500, bg, dark = false),
    )
} else {
    val bg = lerp(seed.m3DarkBg, seed.primary900, 0.16f)
    val surface = lerp(seed.m3DarkSurface, seed.primary900, 0.18f)
    val primary = lightenColor(seed.primary300, 0.26f)
    AppColors(
        background = bg,
        surface = surface,
        surfaceElevated = seed.expressiveDarkContainer,
        surfaceContainerLow = surface,
        surfaceContainerHigh = seed.expressiveDarkContainer,
        textPrimary = Color(0xFFF6F4FF),
        textSecondary = Color(0xFFC9C4DC),
        outline = lerp(primary, bg, 0.55f),
        divider = lerp(primary, bg, 0.72f),
        primary = primary,
        onPrimary = contrastOn(primary),
        primaryDark = bg,
        primaryContainer = seed.expressiveDarkContainer,
        onPrimaryContainer = seed.expressiveDarkOnContainer,
        accent = seed.accentDark,
        onAccent = contrastOn(seed.accentDark),
        tertiary = seed.accentDark,
        onTertiary = contrastOn(seed.accentDark),
        success = Color(0xFF5CE0A0),
        danger = Color(0xFFFF6E7F),
        heatScale = buildHeatScale(primary, surface, dark = true),
    )
}

/** Default fallback light palette (Material 1 Indigo + Pink). */
val Material1IndigoLightColors: AppColors = buildMaterial1Palette(IndigoPinkSeed, dark = false)

/** Returns the curated palette for any combination of Material generation, preset, and dark mode. */
internal fun paletteFor(
    style: AppStyle,
    preset: ColorPreset = ColorPreset.INDIGO_PINK,
    dark: Boolean = false,
): AppColors {
    val seed = seedFor(preset)
    return when (style) {
        AppStyle.MATERIAL_1 -> buildMaterial1Palette(seed, dark)
        AppStyle.MATERIAL_2 -> buildMaterial2Palette(seed, dark)
        AppStyle.MATERIAL_3 -> buildMaterial3Palette(seed, dark)
        AppStyle.MATERIAL_3_EXPRESSIVE -> buildMaterial3ExpressivePalette(seed, dark)
    }
}
