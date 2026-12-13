package com.yl.focus.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Semantic colors shared by all four Material Design generations. Components consume these
 * tokens instead of hard-coded colors. [heatScale] is ordered from coolest to hottest.
 */
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceContainerLow: Color = surface,
    val surfaceContainerHigh: Color = surfaceElevated,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val divider: Color = outline,
    val primary: Color,
    val onPrimary: Color,
    val primaryDark: Color = primary,
    val primaryContainer: Color = surfaceElevated,
    val onPrimaryContainer: Color = textPrimary,
    val accent: Color,
    val onAccent: Color,
    val tertiary: Color = accent,
    val onTertiary: Color = onAccent,
    val success: Color,
    val danger: Color,
    val heatScale: List<Color>,
)

/** Corner-radius tokens; generation-calibrated in [YlTheme] and overridable via [forStyle]. */
data class AppShapes(
    val extraSmall: CornerBasedShape,
    val small: CornerBasedShape,
    val medium: CornerBasedShape,
    val large: CornerBasedShape,
    val extraLarge: CornerBasedShape,
) {
    /** Returns the shape appropriate for a component, respecting the active Material generation. */
    fun forStyle(style: AppStyle, default: CornerBasedShape = medium): CornerBasedShape = when (style) {
        AppStyle.MATERIAL_1 -> default
        AppStyle.MATERIAL_2 -> default
        AppStyle.MATERIAL_3 -> default
        AppStyle.MATERIAL_3_EXPRESSIVE -> default
    }
}

/** Spacing, elevation, border and motion tokens used by all appearance components. */
data class AppDimens(
    val spacingXs: Dp = 4.dp,
    val spacingSmall: Dp = 8.dp,
    val spacingMedium: Dp = 16.dp,
    val spacingLarge: Dp = 20.dp,
    val spacingXl: Dp = 28.dp,
    val minTouchTarget: Dp = 48.dp,
    val borderWidth: Dp = 1.dp,
    val elevationLow: Dp = 2.dp,
    val elevationMedium: Dp = 4.dp,
    val elevationHigh: Dp = 8.dp,
    val animationDurationMillis: Int = 220,
    val shortAnimationDurationMillis: Int = 100,
)

/** Provides the current semantic palette; defaults to Material 1 Indigo + Pink light palette. */
val LocalAppColors = staticCompositionLocalOf { Material1IndigoLightColors }

/** Provides the current scaled shape tokens; defaults to Material 1 crisp 2dp paper corners. */
val LocalAppShapes = staticCompositionLocalOf { DefaultAppShapes }

/** Provides current spacing/effect tokens, including zero durations when motion is reduced. */
val LocalAppDimens = staticCompositionLocalOf { DefaultAppDimens }

/** Provides the active Material generation style. */
val LocalAppStyle = staticCompositionLocalOf { AppStyle.MATERIAL_1 }

/** The original user preferences, before system accessibility overrides are applied. */
val LocalAppearanceSettings = staticCompositionLocalOf { AppearanceSettings() }

/** Whether motion has been disabled by preferences or by the system animation scale. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Whether translucency has been disabled by preferences or by the system accessibility setting. */
val LocalReduceTransparency = staticCompositionLocalOf { false }

/** Default unscaled Material 1 crisp paper corner radii. */
val DefaultAppShapes = AppShapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(4.dp),
)

/** Default appearance metrics and effect strengths. */
val DefaultAppDimens = AppDimens()

/** Classic Android 5.0 Material 1 Indigo 500 primary. */
internal val Material1Indigo500 = Color(0xFF3F51B5)
