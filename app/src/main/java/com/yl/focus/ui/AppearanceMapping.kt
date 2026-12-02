package com.yl.focus.ui

import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.ui.theme.AppearanceSettings
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.ThemeMode

fun AppearancePrefs.toUiSettings(): AppearanceSettings = AppearanceSettings(
    style = AppStyle.entries.firstOrNull { it.name == style } ?: AppStyle.CLASSIC,
    mode = ThemeMode.entries.firstOrNull { it.name == mode } ?: ThemeMode.SYSTEM,
    accentHex = accentHex.takeIf { it.isNotBlank() },
    cornerScale = cornerScale,
    fontScale = fontScale,
    reduceMotion = reduceMotion,
    reduceTransparency = reduceTransparency,
    dynamicColor = dynamicColor,
)

fun AppearanceSettings.toPrefs(): AppearancePrefs = AppearancePrefs(
    style = style.name,
    mode = mode.name,
    accentHex = accentHex.orEmpty(),
    cornerScale = cornerScale,
    fontScale = fontScale,
    reduceMotion = reduceMotion,
    reduceTransparency = reduceTransparency,
    dynamicColor = dynamicColor,
)
