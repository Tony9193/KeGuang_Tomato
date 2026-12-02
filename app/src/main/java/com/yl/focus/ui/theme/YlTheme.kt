package com.yl.focus.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner

private val AccentHexRegex = Regex("^#?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

/**
 * Applies an [AppearanceSettings] instance and exposes semantic tokens through the
 * `LocalApp*` composition locals and a matching Material 3 theme.
 *
 * Changes to settings are observed during recomposition and take effect immediately.
 * System dark mode, animation-scale and reduce-transparency preferences are also honored.
 * An explicit `reduceMotion`/`reduceTransparency` preference can only disable effects further.
 *
 * @param settings current appearance preferences.
 * @param content content rendered inside the theme.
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
    val effectiveStyle = remember(settings.style) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
            settings.style == AppStyle.LIQUID_GLASS
        ) AppStyle.GLASS else settings.style
    }
    val systemReduced = rememberSystemAccessibility(context, lifecycleOwner)
    val reduceMotion = settings.reduceMotion || systemReduced.reduceMotion
    val reduceTransparency = settings.reduceTransparency || systemReduced.reduceTransparency
    val configuration = LocalConfiguration.current
    val wallpaperScheme = remember(settings.dynamicColor, effectiveStyle, dark, context, configuration) {
        if ((settings.dynamicColor || effectiveStyle == AppStyle.MATERIAL_YOU) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        ) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else null
    }
    val materialYouScheme = if (effectiveStyle == AppStyle.MATERIAL_YOU) {
        wallpaperScheme ?: if (dark) darkColorScheme() else lightColorScheme()
    } else null
    val colors = remember(effectiveStyle, dark, settings.accentHex, wallpaperScheme, materialYouScheme) {
        resolveAppearanceColors(effectiveStyle, dark, settings.accentHex, wallpaperScheme, materialYouScheme)
    }
    val scale = settings.cornerScale.coerceIn(0.5f, 1.5f)
    val fontScale = settings.fontScale.coerceIn(0.85f, 1.3f)
    val shapes = remember(scale) { scaledShapes(scale) }
    val dimens = remember(reduceMotion, reduceTransparency) {
        DefaultAppDimens.copy(
            animationDurationMillis = if (reduceMotion) 0 else DefaultAppDimens.animationDurationMillis,
            shortAnimationDurationMillis = if (reduceMotion) 0 else DefaultAppDimens.shortAnimationDurationMillis,
        )
    }
    // Re-read the Android configuration so an in-place system font-size change is immediate.
    val baseTypography = remember(configuration) { defaultTypography() }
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
    val colorScheme = remember(colors, dark, materialYouScheme) {
        if (materialYouScheme != null) {
            materialYouScheme.copy(primary = colors.accent, onPrimary = colors.onAccent)
        } else if (dark) {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.surfaceElevated,
                onPrimaryContainer = colors.textPrimary,
                secondary = colors.accent,
                onSecondary = colors.onAccent,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceElevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.outline,
                error = colors.danger,
                onError = colors.onAccent,
                inverseSurface = colors.textPrimary,
                inverseOnSurface = colors.background,
            )
        } else {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.surfaceElevated,
                onPrimaryContainer = colors.textPrimary,
                secondary = colors.accent,
                onSecondary = colors.onAccent,
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceElevated,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.outline,
                error = colors.danger,
                onError = colors.onAccent,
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
    dark: Boolean,
    accentHex: String?,
    wallpaperScheme: ColorScheme?,
    materialYouScheme: ColorScheme?,
): AppColors {
    val palette = paletteFor(style, dark)
    val base = if (materialYouScheme != null) {
        palette.copy(
            background = materialYouScheme.background,
            surface = materialYouScheme.surface,
            surfaceElevated = materialYouScheme.surfaceVariant,
            textPrimary = materialYouScheme.onSurface,
            textSecondary = materialYouScheme.onSurfaceVariant,
            outline = materialYouScheme.outlineVariant,
            accent = materialYouScheme.primary,
            onAccent = materialYouScheme.onPrimary,
            danger = materialYouScheme.error,
        )
    } else palette
    val customAccent = accentHex?.let(::parseAccent)
    if (customAccent != null) {
        return base.copy(
            accent = customAccent,
            onAccent = if (customAccent.luminance() > 0.45f) Color.Black else Color.White,
        )
    }
    return if (materialYouScheme == null && wallpaperScheme != null) {
        base.copy(accent = wallpaperScheme.primary, onAccent = wallpaperScheme.onPrimary)
    } else base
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
            // This accessibility query is hidden from the public SDK on some API levels.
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

private fun scaledShapes(scale: Float): AppShapes = AppShapes(
    extraSmall = RoundedCornerShape(6.dp * scale),
    small = RoundedCornerShape(10.dp * scale),
    medium = RoundedCornerShape(16.dp * scale),
    large = RoundedCornerShape(24.dp * scale),
    extraLarge = RoundedCornerShape(32.dp * scale),
)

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

private fun defaultTypography(): Typography {
    // MaterialTheme.typography is not available before the provider; construct M3 defaults.
    return Typography()
}
