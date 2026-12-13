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
 * Generation-aware canvas backdrop:
 * - MATERIAL_1: authentic flat Quantum Paper desk (#EEEEEE / #303030), zero modern glow.
 * - MATERIAL_2: clean neutral surface (#FAFAFA / #121212).
 * - MATERIAL_3: calm tonal background.
 * - MATERIAL_3_EXPRESSIVE: bold expressive soft chromatic wash.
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
                if (reduceTransparency || style != AppStyle.MATERIAL_3_EXPRESSIVE) return@drawBehind
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.primaryContainer.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.90f, size.height * 0.08f),
                        radius = size.minDimension * 0.85f,
                    ),
                    radius = size.minDimension * 0.85f,
                    center = Offset(size.width * 0.90f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.tertiary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.10f, size.height * 0.78f),
                        radius = size.minDimension * 0.70f,
                    ),
                    radius = size.minDimension * 0.70f,
                    center = Offset(size.width * 0.10f, size.height * 0.78f),
                )
            },
    ) {
        content()
    }
}
