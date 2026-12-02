package com.yl.focus.ui.theme

/**
 * The visual language used by [YlTheme] and the shared appearance components.
 *
 * [LIQUID_GLASS] is rendered as [GLASS] automatically on Android versions below 33.
 */
enum class AppStyle {
    /** The original deep-blue, flat Material-inspired appearance. */
    CLASSIC,
    /** Translucent fills, a soft vertical sheen and a fine highlight border. */
    GLASS,
    /** Soft, rounded surfaces with directional light and shadow. */
    SOFT,
    /** Stable seeded hand-drawn outlines with optional paper texture. */
    SKETCH,
    /** A more pronounced liquid-glass treatment; falls back to glass below API 33. */
    LIQUID_GLASS,
    /** Material 3 surfaces with wallpaper-derived colors where available. */
    MATERIAL_YOU,
}

/** Controls whether the app follows the system or forces a light/dark color scheme. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * Immutable, persistence-friendly appearance preferences.
 *
 * @param style visual language to render.
 * @param mode system, light or dark color mode.
 * @param accentHex optional `RRGGBB` or `AARRGGBB` accent override; invalid values are ignored.
 * @param cornerScale multiplies all corner radii, coerced to `0.5..1.5`.
 * @param fontScale multiplies Material text styles, coerced to `0.85..1.3`.
 * @param reduceMotion disables animated appearance changes and indeterminate motion.
 * @param reduceTransparency removes translucent fills and decorative highlights.
 * @param dynamicColor uses Android 12+ wallpaper colors for the accent when available.
 */
data class AppearanceSettings(
    val style: AppStyle = AppStyle.CLASSIC,
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val accentHex: String? = null,
    val cornerScale: Float = 1f,
    val fontScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val dynamicColor: Boolean = false,
)
