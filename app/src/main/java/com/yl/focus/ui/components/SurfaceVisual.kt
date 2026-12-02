package com.yl.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppDimens
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalReduceTransparency

internal val LiquidFallbackSdk = 33

internal fun effectiveStyle(style: AppStyle): AppStyle =
    if (android.os.Build.VERSION.SDK_INT < LiquidFallbackSdk && style == AppStyle.LIQUID_GLASS) {
        AppStyle.GLASS
    } else {
        style
    }

/**
 * Clean, unified modern surface styling across all 5 curated presets without jagged borders
 * or muddy shadow offsets.
 */
@Composable
internal fun Modifier.surfaceVisual(
    style: AppStyle,
    colors: AppColors,
    shape: CornerBasedShape,
    dimens: AppDimens,
    elevated: Boolean,
): Modifier {
    val resolved = effectiveStyle(style)
    val reduceTransparency = LocalReduceTransparency.current
    val isLight = colors.background.luminance() > 0.5f
    val fill = if (elevated) colors.surfaceElevated else colors.surface

    val elevationModifier = if (!elevated && isLight && !reduceTransparency) {
        Modifier.shadow(
            elevation = when (resolved) {
                AppStyle.SOFT -> 6.dp
                AppStyle.GLASS, AppStyle.LIQUID_GLASS -> 2.dp
                AppStyle.CLASSIC, AppStyle.SKETCH, AppStyle.MATERIAL_YOU -> 1.dp
            },
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.04f),
            spotColor = Color.Black.copy(alpha = 0.06f),
            clip = false,
        )
    } else {
        Modifier
    }

    val backgroundModifier = when {
        !reduceTransparency && (resolved == AppStyle.GLASS || resolved == AppStyle.LIQUID_GLASS) -> {
            val alpha = if (resolved == AppStyle.LIQUID_GLASS) 0.90f else 0.94f
            Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(
                        fill.copy(alpha = alpha),
                        fill.copy(alpha = (alpha - 0.04f).coerceAtLeast(0.82f)),
                    ),
                ),
            )
        }
        else -> Modifier.background(fill)
    }

    val borderModifier = when (resolved) {
        AppStyle.GLASS, AppStyle.LIQUID_GLASS -> {
            if (reduceTransparency) {
                Modifier.border(1.dp, colors.outline.copy(alpha = 0.7f), shape)
            } else {
                Modifier.border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.outline.copy(alpha = 0.75f),
                            colors.accent.copy(alpha = 0.22f),
                            colors.outline.copy(alpha = 0.55f),
                        ),
                        start = Offset.Zero,
                        end = Offset(900f, 900f),
                    ),
                    shape = shape,
                )
            }
        }
        AppStyle.SOFT -> Modifier.border(
            1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = if (isLight) 0.9f else 0.16f), colors.outline)),
            shape,
        )
        AppStyle.SKETCH -> Modifier.drawWithContent {
            drawContent()
            drawPath(
                path = shape.asDrawPath(size, layoutDirection, this),
                color = colors.textSecondary.copy(alpha = 0.65f),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 2.dp.toPx())),
                ),
            )
        }
        AppStyle.CLASSIC, AppStyle.MATERIAL_YOU -> Modifier.border(1.dp, colors.outline.copy(alpha = 0.65f), shape)
    }

    return this
        .then(elevationModifier)
        .clip(shape)
        .then(backgroundModifier)
        .then(borderModifier)
}

internal fun CornerBasedShape.asDrawPath(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
): Path = createOutline(size, layoutDirection, density).asPath()

private fun Outline.asPath(): Path = when (this) {
    is Outline.Generic -> path
    is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
    is Outline.Rectangle -> Path().apply { addRect(rect) }
}
