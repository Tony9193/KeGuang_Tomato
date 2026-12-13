package com.yl.focus.ui.theme

/**
 * Four generations of Google Material Design visual languages used by [YlTheme] and shared UI components.
 */
enum class AppStyle {
    /** 2014 Material Design 1 (Lollipop / Quantum Paper): physical paper elevation, 2dp corners, bold 500/700 bars, circular FAB. */
    MATERIAL_1,
    /** 2018 Material Design 2 (Material Theming): crisp white/dark surfaces, 1dp outlines, 8dp corners, extended pill FAB. */
    MATERIAL_2,
    /** 2021 Material Design 3 (Material You): shadowless tonal surface containers, 20dp corners, squircle FAB, pill nav indicator. */
    MATERIAL_3,
    /** 2025 Material 3 Expressive: bold high-chroma containers, 28dp super-rounded shapes, spring morphing, floating dock, segmented bars. */
    MATERIAL_3_EXPRESSIVE,
}

/**
 * Curated classic Material color pairs plus Android 12+ wallpaper-derived dynamic color.
 */
enum class ColorPreset {
    /** Classic Android 5.0 default: Indigo 500/700 + Pink A200. */
    INDIGO_PINK,
    /** Classic Lollipop system/clock: Teal 500/700 + Deep Orange / Amber Accent. */
    TEAL_AMBER,
    /** Classic Google Inbox / Calendar: Blue 500/700 + Coral Red Accent. */
    BLUE_CORAL,
    /** Android 12+ wallpaper-derived dynamic color across all 4 Material generations. */
    SYSTEM_DYNAMIC,
}

/** Controls whether the app follows the system or forces a light/dark color scheme. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Controls how the app switches between single-pane phone layout and foldable two-pane + right sidebar layout.
 */
enum class LayoutMode {
    /** Automatically detects unfolded foldable / large screens (>= 580dp) and switches seamlessly. */
    AUTO,
    /** Forces the foldable dual-pane + right-side expandable sidebar style even on cover/candybar displays. */
    FOLDABLE,
    /** Forces the standard single-pane + bottom bar style even when unfolded. */
    STANDARD,
}

/**
 * Immutable, persistence-friendly appearance preferences.
 *
 * @param style Material Design generation to render.
 * @param palettePreset classic Material color pairing or system wallpaper dynamic color.
 * @param mode system, light or dark color mode.
 * @param layoutMode automatic foldable detection vs manual foldable/standard override.
 * @param accentHex optional `RRGGBB` or `AARRGGBB` primary/accent override; invalid values are ignored.
 * @param cornerScale multiplies generation corner radii, coerced to `0.5..1.5`.
 * @param fontScale multiplies Material text styles, coerced to `0.85..1.3`.
 * @param reduceMotion disables animated elevation lifts and expressive spring morphs.
 * @param reduceTransparency enforces solid surfaces and removes decorative translucency.
 * @param dynamicColor legacy/explicit flag synchronized with [ColorPreset.SYSTEM_DYNAMIC].
 */
data class AppearanceSettings(
    val style: AppStyle = AppStyle.MATERIAL_1,
    val palettePreset: ColorPreset = ColorPreset.INDIGO_PINK,
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val layoutMode: LayoutMode = LayoutMode.AUTO,
    val accentHex: String? = null,
    val cornerScale: Float = 1f,
    val fontScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val dynamicColor: Boolean = false,
) {
    val usesDynamicColor: Boolean
        get() = palettePreset == ColorPreset.SYSTEM_DYNAMIC || dynamicColor
}
