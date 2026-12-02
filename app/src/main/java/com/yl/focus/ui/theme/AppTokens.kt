package com.yl.focus.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Semantic colors shared by every visual style. Components must consume these tokens
 * instead of hard-coded colors. [heatScale] is ordered from coolest to hottest.
 */
data class AppColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val outline: Color,
    val accent: Color,
    val onAccent: Color,
    val success: Color,
    val danger: Color,
    val heatScale: List<Color>,
)

/** Corner-radius tokens; [AppShapes.forStyle] centralizes style-specific adjustments. */
data class AppShapes(
    val extraSmall: CornerBasedShape,
    val small: CornerBasedShape,
    val medium: CornerBasedShape,
    val large: CornerBasedShape,
    val extraLarge: CornerBasedShape,
) {
    /** Returns the shape appropriate for a component, including style-specific contours. */
    fun forStyle(style: AppStyle, default: CornerBasedShape = medium): CornerBasedShape = when (style) {
        AppStyle.CLASSIC, AppStyle.SKETCH, AppStyle.MATERIAL_YOU -> default
        AppStyle.GLASS, AppStyle.LIQUID_GLASS -> large
        AppStyle.SOFT -> large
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
    val elevationLow: Dp = 1.dp,
    val elevationMedium: Dp = 3.dp,
    val animationDurationMillis: Int = 220,
    val shortAnimationDurationMillis: Int = 100,
    val glassFillAlpha: Float = 0.86f,
    val glassHighlightAlpha: Float = 0.65f,
    val paperTextureAlpha: Float = 0.025f,
    val sketchJitter: Dp = 0.dp,
    val sketchSeed: Int = 1729,
)

/** Provides the current semantic palette; defaults to the classic light palette. */
val LocalAppColors = staticCompositionLocalOf { ClassicLightColors }

/** Provides the current scaled shape tokens; defaults to the unscaled classic shape set. */
val LocalAppShapes = staticCompositionLocalOf { DefaultAppShapes }

/** Provides current spacing/effect tokens, including zero durations when motion is reduced. */
val LocalAppDimens = staticCompositionLocalOf { DefaultAppDimens }

/** Provides the effective style (liquid glass is reported as glass below API 33). */
val LocalAppStyle = staticCompositionLocalOf { AppStyle.CLASSIC }

/** The original user preferences, before system accessibility overrides are applied. */
val LocalAppearanceSettings = staticCompositionLocalOf { AppearanceSettings() }

/** Whether motion has been disabled by preferences or by the system animation scale. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** Whether translucency has been disabled by preferences or by the system accessibility setting. */
val LocalReduceTransparency = staticCompositionLocalOf { false }

/** Default unscaled corner radii. */
val DefaultAppShapes = AppShapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Default appearance metrics and effect strengths. */
val DefaultAppDimens = AppDimens()

/** Default modern indigo accent. */
internal val ClassicBlue = Color(0xFF3B5BDB)
