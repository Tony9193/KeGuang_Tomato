package com.yl.focus.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

private val AccentHexRegex = Regex("^#?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

/**
 * Applies an [AppearanceSettings] instance across all 4 Material Design generations and exposes
 * semantic tokens through the `LocalApp*` composition locals and a matching Material 3 theme.
 */
@Composable
fun YlTheme(
    settings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val effectiveStyle = settings.style
    val systemReduced = rememberSystemAccessibility(context, lifecycleOwner)
    val reduceMotion = settings.reduceMotion || systemReduced.reduceMotion
    val reduceTransparency = settings.reduceTransparency || systemReduced.reduceTransparency
    val configuration = LocalConfiguration.current
    val wallpaperScheme = remember(settings.usesDynamicColor, dark, context, configuration) {
        if (settings.usesDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else null
    }
    val colors = remember(effectiveStyle, settings.palettePreset, dark, settings.accentHex, wallpaperScheme) {
        resolveAppearanceColors(
            style = effectiveStyle,
            preset = settings.palettePreset,
            dark = dark,
            accentHex = settings.accentHex,
            wallpaperScheme = wallpaperScheme,
        )
    }
    val scale = settings.cornerScale.coerceIn(0.5f, 1.5f)
    val fontScale = settings.fontScale.coerceIn(0.85f, 1.3f)
    val shapes = remember(effectiveStyle, scale) { scaledShapes(effectiveStyle, scale) }
    val dimens = remember(effectiveStyle, reduceMotion) {
        DefaultAppDimens.copy(
            spacingMedium = if (effectiveStyle == AppStyle.MATERIAL_1) 12.dp else 16.dp,
            spacingLarge = if (effectiveStyle == AppStyle.MATERIAL_1) 16.dp else 20.dp,
            animationDurationMillis = if (reduceMotion) 0 else DefaultAppDimens.animationDurationMillis,
            shortAnimationDurationMillis = if (reduceMotion) 0 else DefaultAppDimens.shortAnimationDurationMillis,
        )
    }
    val foldableLayout = rememberFoldableLayoutState(settings.layoutMode)
    val baseTypography = remember(configuration, effectiveStyle) { typographyFor(effectiveStyle) }
    val typography = remember(baseTypography, fontScale) { scaledTypography(baseTypography, fontScale) }
    val materialShapes = remember(shapes) {
        Shapes(
            extraSmall = shapes.extraSmall,
            small = shapes.small,
            medium = shapes.medium,
            large = shapes.large,
            extraLarge = shapes.extraLarge,
        )
    }
    val colorScheme = remember(colors, dark) {
        if (dark) {
            darkColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                primaryContainer = colors.primaryContainer,
                onPrimaryContainer = colors.onPrimaryContainer,
                secondary = colors.accent,
                onSecondary = colors.onAccent,
                tertiary = colors.tertiary,
                onTertiary = colors.onTertiary,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceElevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.outline,
                error = colors.danger,
                onError = Color.White,
                inverseSurface = colors.textPrimary,
                inverseOnSurface = colors.background,
            )
        } else {
            lightColorScheme(
                primary = colors.primary,
                onPrimary = colors.onPrimary,
                primaryContainer = colors.primaryContainer,
                onPrimaryContainer = colors.onPrimaryContainer,
                secondary = colors.accent,
                onSecondary = colors.onAccent,
                tertiary = colors.tertiary,
                onTertiary = colors.onTertiary,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceElevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.outline,
                error = colors.danger,
                onError = Color.White,
                inverseSurface = colors.textPrimary,
                inverseOnSurface = colors.background,
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = materialShapes,
        typography = typography,
    ) {
        CompositionLocalProvider(
            LocalAppColors provides colors,
            LocalAppShapes provides shapes,
            LocalAppDimens provides dimens,
            LocalAppStyle provides effectiveStyle,
            LocalAppearanceSettings provides settings,
            LocalFoldableLayout provides foldableLayout,
            LocalReduceMotion provides reduceMotion,
            LocalReduceTransparency provides reduceTransparency,
            LocalContentColor provides colors.textPrimary,
        ) {
            content()
        }
    }
}

internal fun resolveAppearanceColors(
    style: AppStyle,
    preset: ColorPreset = ColorPreset.INDIGO_PINK,
    dark: Boolean,
    accentHex: String?,
    wallpaperScheme: ColorScheme?,
): AppColors {
    val base = paletteFor(style, preset, dark)
    val dynamicApplied = if (wallpaperScheme != null) {
        val dynPrimary = if (style == AppStyle.MATERIAL_1 && dark) {
            darkenColor(wallpaperScheme.primaryContainer, 0.18f)
        } else {
            wallpaperScheme.primary
        }
        val dynPrimaryDark = darkenColor(dynPrimary, if (dark) 0.30f else 0.24f)
        val dynAccent = when (style) {
            AppStyle.MATERIAL_1, AppStyle.MATERIAL_3_EXPRESSIVE -> wallpaperScheme.tertiary
            AppStyle.MATERIAL_2, AppStyle.MATERIAL_3 -> wallpaperScheme.primary
        }
        when (style) {
            AppStyle.MATERIAL_1, AppStyle.MATERIAL_2 -> base.copy(
                primary = dynPrimary,
                onPrimary = contrastOn(dynPrimary),
                primaryDark = dynPrimaryDark,
                primaryContainer = wallpaperScheme.primaryContainer,
                onPrimaryContainer = wallpaperScheme.onPrimaryContainer,
                accent = dynAccent,
                onAccent = contrastOn(dynAccent),
                tertiary = wallpaperScheme.tertiary,
                onTertiary = wallpaperScheme.onTertiary,
                heatScale = buildHeatScale(dynPrimary, base.background, dark),
            )
            AppStyle.MATERIAL_3 -> base.copy(
                background = wallpaperScheme.background,
                surface = wallpaperScheme.surfaceContainerLow,
                surfaceElevated = wallpaperScheme.surfaceContainerHigh,
                surfaceContainerLow = wallpaperScheme.surfaceContainerLow,
                surfaceContainerHigh = wallpaperScheme.surfaceContainerHigh,
                textPrimary = wallpaperScheme.onSurface,
                textSecondary = wallpaperScheme.onSurfaceVariant,
                outline = wallpaperScheme.outlineVariant,
                divider = wallpaperScheme.outlineVariant,
                primary = wallpaperScheme.primary,
                onPrimary = wallpaperScheme.onPrimary,
                primaryDark = dynPrimaryDark,
                primaryContainer = wallpaperScheme.primaryContainer,
                onPrimaryContainer = wallpaperScheme.onPrimaryContainer,
                accent = wallpaperScheme.primary,
                onAccent = wallpaperScheme.onPrimary,
                tertiary = wallpaperScheme.tertiary,
                onTertiary = wallpaperScheme.onTertiary,
                danger = wallpaperScheme.error,
                heatScale = buildHeatScale(wallpaperScheme.primary, wallpaperScheme.surfaceContainerLow, dark),
            )
            AppStyle.MATERIAL_3_EXPRESSIVE -> {
                val bg = lerp(wallpaperScheme.background, wallpaperScheme.primaryContainer, if (dark) 0.14f else 0.20f)
                base.copy(
                    background = bg,
                    surface = wallpaperScheme.surfaceContainerLowest,
                    surfaceElevated = wallpaperScheme.primaryContainer,
                    surfaceContainerLow = wallpaperScheme.surfaceContainerLow,
                    surfaceContainerHigh = wallpaperScheme.primaryContainer,
                    textPrimary = wallpaperScheme.onSurface,
                    textSecondary = wallpaperScheme.onSurfaceVariant,
                    outline = wallpaperScheme.outlineVariant,
                    divider = wallpaperScheme.outlineVariant,
                    primary = wallpaperScheme.primary,
                    onPrimary = wallpaperScheme.onPrimary,
                    primaryDark = dynPrimaryDark,
                    primaryContainer = wallpaperScheme.primaryContainer,
                    onPrimaryContainer = wallpaperScheme.onPrimaryContainer,
                    accent = wallpaperScheme.tertiary,
                    onAccent = wallpaperScheme.onTertiary,
                    tertiary = wallpaperScheme.tertiary,
                    onTertiary = wallpaperScheme.onTertiary,
                    danger = wallpaperScheme.error,
                    heatScale = buildHeatScale(wallpaperScheme.primary, bg, dark),
                )
            }
        }
    } else base

    val customAccent = accentHex?.let(::parseAccent)
    if (customAccent != null) {
        val customPrimary = if (style == AppStyle.MATERIAL_1 && dark) {
            darkenColor(customAccent, 0.20f)
        } else {
            customAccent
        }
        val customContainer = if (dark) {
            lerp(dynamicApplied.surface, customAccent, 0.34f)
        } else {
            lerp(Color.White, customAccent, 0.18f)
        }
        return dynamicApplied.copy(
            primary = customPrimary,
            onPrimary = contrastOn(customPrimary),
            primaryDark = darkenColor(customPrimary, 0.24f),
            primaryContainer = customContainer,
            onPrimaryContainer = contrastOn(customContainer),
            accent = customAccent,
            onAccent = contrastOn(customAccent),
            heatScale = buildHeatScale(customAccent, dynamicApplied.background, dark),
        )
    }
    return dynamicApplied
}

private data class SystemAccessibility(
    val reduceMotion: Boolean,
    val reduceTransparency: Boolean,
)

@Composable
private fun rememberSystemAccessibility(
    context: Context,
    lifecycleOwner: LifecycleOwner,
): SystemAccessibility {
    var state by remember { mutableStateOf(readSystemAccessibility(context)) }
    DisposableEffect(context, lifecycleOwner) {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                state = readSystemAccessibility(context)
            }
        }
        val resolver = context.contentResolver
        val uris = listOf(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            Settings.Global.getUriFor(Settings.Global.TRANSITION_ANIMATION_SCALE),
        )
        uris.forEach { resolver.registerContentObserver(it, false, observer) }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) state = readSystemAccessibility(context)
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            uris.forEach { resolver.unregisterContentObserver(observer) }
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }
    return state
}

private fun readSystemAccessibility(context: Context): SystemAccessibility {
    val resolver = context.contentResolver
    val durationScale = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    val transitionScale = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f)
    }.getOrDefault(1f)
    val reduceTransparency = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        runCatching {
            val manager = context.getSystemService(Context.UI_MODE_SERVICE) as? android.app.UiModeManager
            manager?.javaClass?.getMethod("isReduceTransparencyDeprecated")?.invoke(manager) as? Boolean == true
        }.getOrDefault(false)
    return SystemAccessibility(
        reduceMotion = durationScale == 0f || transitionScale == 0f,
        reduceTransparency = reduceTransparency,
    )
}

private fun parseAccent(hex: String): Color? {
    val match = AccentHexRegex.matchEntire(hex.trim()) ?: return null
    val value = match.groupValues[1]
    val argb = if (value.length == 6) {
        "FF$value".toLong(16)
    } else {
        value.toLong(16)
    }
    return Color(argb.toInt())
}

private fun scaledShapes(style: AppStyle, scale: Float): AppShapes = when (style) {
    // 2014 Material 1: signature crisp 2dp paper corners (capped subtly even when scaled)
    AppStyle.MATERIAL_1 -> {
        val md1Scale = scale.coerceIn(0.5f, 1.5f)
        AppShapes(
            extraSmall = RoundedCornerShape((2f * md1Scale).dp),
            small = RoundedCornerShape((2f * md1Scale).dp),
            medium = RoundedCornerShape((2f * md1Scale).dp),
            large = RoundedCornerShape((3f * md1Scale).dp),
            extraLarge = RoundedCornerShape((4f * md1Scale).dp),
        )
    }
    // 2018 Material 2: crisp 4dp buttons, 8dp cards, 12dp dialogs
    AppStyle.MATERIAL_2 -> AppShapes(
        extraSmall = RoundedCornerShape((4f * scale).dp),
        small = RoundedCornerShape((4f * scale).dp),
        medium = RoundedCornerShape((8f * scale).dp),
        large = RoundedCornerShape((12f * scale).dp),
        extraLarge = RoundedCornerShape((16f * scale).dp),
    )
    // 2021 Material 3: generous 16dp-24dp tonal container corners
    AppStyle.MATERIAL_3 -> AppShapes(
        extraSmall = RoundedCornerShape((8f * scale).dp),
        small = RoundedCornerShape((12f * scale).dp),
        medium = RoundedCornerShape((20f * scale).dp),
        large = RoundedCornerShape((24f * scale).dp),
        extraLarge = RoundedCornerShape((28f * scale).dp),
    )
    // 2025 Material 3 Expressive: dramatic 28dp super-rounded containers
    AppStyle.MATERIAL_3_EXPRESSIVE -> AppShapes(
        extraSmall = RoundedCornerShape((12f * scale).dp),
        small = RoundedCornerShape((18f * scale).dp),
        medium = RoundedCornerShape((28f * scale).dp),
        large = RoundedCornerShape((32f * scale).dp),
        extraLarge = RoundedCornerShape((36f * scale).dp),
    )
}

private fun TextStyle.scaled(factor: Float): TextStyle = copy(
    fontSize = fontSize * factor,
    lineHeight = lineHeight * factor,
    letterSpacing = letterSpacing * factor,
)

private fun scaledTypography(base: Typography, factor: Float): Typography = base.copy(
    displayLarge = base.displayLarge.scaled(factor),
    displayMedium = base.displayMedium.scaled(factor),
    displaySmall = base.displaySmall.scaled(factor),
    headlineLarge = base.headlineLarge.scaled(factor),
    headlineMedium = base.headlineMedium.scaled(factor),
    headlineSmall = base.headlineSmall.scaled(factor),
    titleLarge = base.titleLarge.scaled(factor),
    titleMedium = base.titleMedium.scaled(factor),
    titleSmall = base.titleSmall.scaled(factor),
    bodyLarge = base.bodyLarge.scaled(factor),
    bodyMedium = base.bodyMedium.scaled(factor),
    bodySmall = base.bodySmall.scaled(factor),
    labelLarge = base.labelLarge.scaled(factor),
    labelMedium = base.labelMedium.scaled(factor),
    labelSmall = base.labelSmall.scaled(factor),
)

private fun typographyFor(style: AppStyle): Typography {
    val base = Typography()
    return when (style) {
        AppStyle.MATERIAL_1 -> base.copy(
            headlineSmall = base.headlineSmall.copy(fontSize = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.15.sp),
            titleMedium = base.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
            labelLarge = base.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.75.sp),
        )
        AppStyle.MATERIAL_2 -> base.copy(
            headlineSmall = base.headlineSmall.copy(fontSize = 22.sp, fontWeight = FontWeight.Medium),
            labelLarge = base.labelLarge.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
        )
        AppStyle.MATERIAL_3 -> base
        AppStyle.MATERIAL_3_EXPRESSIVE -> base.copy(
            displaySmall = base.displaySmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
            headlineSmall = base.headlineSmall.copy(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
            titleLarge = base.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
            labelLarge = base.labelLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}
