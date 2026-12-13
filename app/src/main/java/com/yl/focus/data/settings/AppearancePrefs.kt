package com.yl.focus.data.settings

import java.util.Locale

/**
 * Persistence-friendly appearance settings.
 *
 * The settings layer intentionally has no dependency on Compose or the UI theme types. The UI
 * should map [style] and [mode] to its own enums by name and treat a blank [accentHex] as
 * "use the theme default".
 */
data class AppearancePrefs(
    val style: String = DEFAULT_STYLE,
    val palettePreset: String = DEFAULT_PALETTE_PRESET,
    val mode: String = DEFAULT_MODE,
    val layoutMode: String = DEFAULT_LAYOUT_MODE,
    val accentHex: String = DEFAULT_ACCENT_HEX,
    val cornerScale: Float = 1f,
    val fontScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val reduceTransparency: Boolean = false,
    val dynamicColor: Boolean = false,
) {
    internal fun normalized(): AppearancePrefs = copy(
        style = style.trim().uppercase(Locale.ROOT),
        palettePreset = palettePreset.trim().ifBlank { DEFAULT_PALETTE_PRESET }.uppercase(Locale.ROOT),
        mode = mode.trim().uppercase(Locale.ROOT),
        layoutMode = layoutMode.trim().ifBlank { DEFAULT_LAYOUT_MODE }.uppercase(Locale.ROOT),
        accentHex = normalizeHexColor(accentHex, allowBlank = true),
        cornerScale = finiteFloat(cornerScale, "cornerScale").coerceIn(MIN_CORNER_SCALE, MAX_CORNER_SCALE),
        fontScale = finiteFloat(fontScale, "fontScale").coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE),
    ).also { prefs ->
        require(prefs.style.isNotBlank()) { "style must not be blank" }
        require(prefs.palettePreset.isNotBlank()) { "palettePreset must not be blank" }
        require(prefs.mode.isNotBlank()) { "mode must not be blank" }
        require(prefs.layoutMode.isNotBlank()) { "layoutMode must not be blank" }
    }

    companion object {
        const val DEFAULT_STYLE = "MATERIAL_1"
        const val DEFAULT_PALETTE_PRESET = "INDIGO_PINK"
        const val DEFAULT_MODE = "SYSTEM"
        const val DEFAULT_LAYOUT_MODE = "AUTO"
        const val DEFAULT_ACCENT_HEX = ""

        const val MIN_CORNER_SCALE = 0.5f
        const val MAX_CORNER_SCALE = 1.5f
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.3f
    }
}

internal fun finiteFloat(value: Float, field: String): Float {
    require(value.isFinite()) { "$field must be finite" }
    return value
}

internal fun finiteDouble(value: Double, field: String): Double {
    require(value.isFinite()) { "$field must be finite" }
    return value
}

/** Normalizes #RGB, #RRGGBB and #AARRGGBB values to uppercase #RRGGBB/#AARRGGBB. */
internal fun normalizeHexColor(value: String, allowBlank: Boolean = false): String {
    val color = value.trim()
    if (color.isEmpty() && allowBlank) return ""
    require(color.startsWith("#")) { "color must start with #" }
    val hex = color.substring(1)
    require(hex.length == 3 || hex.length == 6 || hex.length == 8) {
        "color must be #RGB, #RRGGBB or #AARRGGBB"
    }
    require(hex.all { it.digitToIntOrNull(16) != null }) { "color contains invalid hex digits" }
    val expanded = if (hex.length == 3) {
        buildString(6) {
            hex.forEach { append(it); append(it) }
        }
    } else {
        hex
    }
    return "#${expanded.uppercase(Locale.ROOT)}"
}
