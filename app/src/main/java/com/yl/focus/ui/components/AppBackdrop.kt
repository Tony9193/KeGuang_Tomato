package com.yl.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalReduceTransparency

/**
 * Clean ambient backdrop with subtle soft radial glow for modern depth.
 */
@Composable
fun AppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val reduceTransparency = LocalReduceTransparency.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .drawBehind {
                if (reduceTransparency) return@drawBehind
                val topAlpha = when (style) {
                    AppStyle.LIQUID_GLASS -> 0.14f
                    AppStyle.GLASS, AppStyle.SOFT -> 0.09f
                    AppStyle.CLASSIC -> 0.06f
                    AppStyle.SKETCH -> 0.04f
                    AppStyle.MATERIAL_YOU -> 0f
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.accent.copy(alpha = topAlpha), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.06f),
                        radius = size.minDimension * 0.85f,
                    ),
                    radius = size.minDimension * 0.85f,
                    center = Offset(size.width * 0.85f, size.height * 0.06f),
                )
                if (style == AppStyle.GLASS || style == AppStyle.LIQUID_GLASS) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(colors.accent.copy(alpha = topAlpha * 0.65f), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.72f),
                            radius = size.minDimension * 0.75f,
                        ),
                        radius = size.minDimension * 0.75f,
                        center = Offset(size.width * 0.12f, size.height * 0.72f),
                    )
                }
            },
    ) {
        content()
    }
}
