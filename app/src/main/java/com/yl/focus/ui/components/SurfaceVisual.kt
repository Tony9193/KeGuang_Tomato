package com.yl.focus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppDimens
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalReduceMotion

/**
 * Unified surface visual treatment for all four generations of Google Material Design:
 * - MATERIAL_1 (2014): tactile Quantum Paper cards with realistic Z-axis shadows, top-edge bevel
 *   highlight, zero outline strokes, and physical elevation lift on press.
 * - MATERIAL_2 (2018): crisp 1dp outlined surfaces with subtle elevation in light mode and
 *   #121212 white-tint elevation tiers in dark mode.
 * - MATERIAL_3 (2021): shadowless, borderless tonal surface containers.
 * - MATERIAL_3_EXPRESSIVE (2025): bold super-rounded tonal containers with spring press response.
 */
@Composable
internal fun Modifier.surfaceVisual(
    style: AppStyle,
    colors: AppColors,
    shape: CornerBasedShape,
    dimens: AppDimens,
    elevated: Boolean,
    pressed: Boolean = false,
): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val isLight = colors.background.luminance() > 0.5f
    val fill = when (style) {
        AppStyle.MATERIAL_1, AppStyle.MATERIAL_2 -> if (elevated) colors.surfaceElevated else colors.surface
        AppStyle.MATERIAL_3 -> if (elevated) colors.surfaceContainerHigh else colors.surfaceContainerLow
        AppStyle.MATERIAL_3_EXPRESSIVE -> if (elevated) colors.primaryContainer else colors.surface
    }

    val targetElevation = when (style) {
        AppStyle.MATERIAL_1 -> when {
            pressed -> 8.dp
            elevated -> 6.dp
            else -> 3.5.dp
        }
        AppStyle.MATERIAL_2 -> when {
            !isLight -> 0.dp
            pressed -> 3.dp
            elevated -> 2.dp
            else -> 1.dp
        }
        AppStyle.MATERIAL_3 -> 0.dp
        AppStyle.MATERIAL_3_EXPRESSIVE -> 0.dp
    }
    val elevation by animateDpAsState(
        targetValue = targetElevation,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = dimens.shortAnimationDurationMillis),
        label = "surfaceElevation",
    )

    val expressiveScale by animateFloatAsState(
        targetValue = if (style == AppStyle.MATERIAL_3_EXPRESSIVE && pressed && !reduceMotion) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "expressiveScale",
    )

    val elevationModifier = if (elevation > 0.dp) {
        val ambientAlpha = when (style) {
            AppStyle.MATERIAL_1 -> if (isLight) 0.24f else 0.55f
            else -> if (isLight) 0.08f else 0.22f
        }
        val spotAlpha = when (style) {
            AppStyle.MATERIAL_1 -> if (isLight) 0.42f else 0.78f
            else -> if (isLight) 0.14f else 0.30f
        }
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = ambientAlpha),
            spotColor = Color.Black.copy(alpha = spotAlpha),
            clip = false,
        )
    } else {
        Modifier
    }

    val scaleModifier = if (style == AppStyle.MATERIAL_3_EXPRESSIVE && !reduceMotion) {
        Modifier.graphicsLayer {
            scaleX = expressiveScale
            scaleY = expressiveScale
        }
    } else {
        Modifier
    }

    val borderOrBevelModifier = when (style) {
        // Material 1 Quantum Paper: no outer stroke, subtle top-edge light bevel simulating physical card thickness.
        AppStyle.MATERIAL_1 -> Modifier.drawWithContent {
            drawContent()
            val bevelAlpha = if (isLight) 0.75f else 0.09f
            drawLine(
                color = Color.White.copy(alpha = bevelAlpha),
                start = Offset(0f, 0.5.dp.toPx()),
                end = Offset(size.width, 0.5.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
        }
        // Material 2: signature crisp 1dp border
        AppStyle.MATERIAL_2 -> Modifier.border(1.dp, colors.outline, shape)
        // Material 3: pure tonal surface, no border
        AppStyle.MATERIAL_3 -> Modifier
        // Material 3 Expressive: subtle chromatic border only on non-elevated white cards in light mode
        AppStyle.MATERIAL_3_EXPRESSIVE -> if (!elevated && isLight) {
            Modifier.border(1.dp, colors.divider, shape)
        } else {
            Modifier
        }
    }

    return this
        .then(scaleModifier)
        .then(elevationModifier)
        .clip(shape)
        .background(fill)
        .then(borderOrBevelModifier)
}
