package com.yl.focus.ui

import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.ui.theme.AppearanceSettings
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.ColorPreset
import com.yl.focus.ui.theme.LayoutMode
import com.yl.focus.ui.theme.ThemeMode
import java.util.Locale

internal fun migrateLegacyStyle(rawStyle: String): AppStyle = when (rawStyle.trim().uppercase(Locale.ROOT)) {
    "MATERIAL_1" -> AppStyle.MATERIAL_1
    "MATERIAL_2" -> AppStyle.MATERIAL_2
    "MATERIAL_3", "MATERIAL_YOU" -> AppStyle.MATERIAL_3
    "MATERIAL_3_EXPRESSIVE" -> AppStyle.MATERIAL_3_EXPRESSIVE
    // Legacy pre-Material-4-gen styles default to flagship Material 1 (Quantum Paper).
    "CLASSIC", "GLASS", "SOFT", "SKETCH", "LIQUID_GLASS" -> AppStyle.MATERIAL_1
    else -> AppStyle.MATERIAL_1
}

fun AppearancePrefs.toUiSettings(): AppearanceSettings {
    val resolvedStyle = migrateLegacyStyle(style)
    val isLegacyMaterialYou = style.trim().equals("MATERIAL_YOU", ignoreCase = true)
    val explicitPreset = ColorPreset.entries.firstOrNull {
        it.name == palettePreset.trim().uppercase(Locale.ROOT)
    }
    val resolvedPreset = when {
        dynamicColor || isLegacyMaterialYou -> {
            if (explicitPreset != null && explicitPreset != ColorPreset.INDIGO_PINK) {
                explicitPreset
            } else {
                ColorPreset.SYSTEM_DYNAMIC
            }
        }
        explicitPreset != null -> explicitPreset
        else -> ColorPreset.INDIGO_PINK
    }
    return AppearanceSettings(
        style = resolvedStyle,
        palettePreset = resolvedPreset,
        mode = ThemeMode.entries.firstOrNull { it.name == mode.trim().uppercase(Locale.ROOT) } ?: ThemeMode.SYSTEM,
        layoutMode = LayoutMode.entries.firstOrNull { it.name == layoutMode.trim().uppercase(Locale.ROOT) } ?: LayoutMode.AUTO,
        accentHex = accentHex.takeIf { it.isNotBlank() },
        cornerScale = cornerScale,
        fontScale = fontScale,
        reduceMotion = reduceMotion,
        reduceTransparency = reduceTransparency,
        dynamicColor = resolvedPreset == ColorPreset.SYSTEM_DYNAMIC,
    )
}

fun AppearanceSettings.toPrefs(): AppearancePrefs = AppearancePrefs(
    style = style.name,
    palettePreset = palettePreset.name,
    mode = mode.name,
    layoutMode = layoutMode.name,
    accentHex = accentHex.orEmpty(),
    cornerScale = cornerScale,
    fontScale = fontScale,
    reduceMotion = reduceMotion,
    reduceTransparency = reduceTransparency,
    dynamicColor = palettePreset == ColorPreset.SYSTEM_DYNAMIC || dynamicColor,
)
