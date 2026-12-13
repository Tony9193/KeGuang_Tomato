package com.yl.focus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Generation-authentic determinate linear progress indicator:
 * - MATERIAL_1 (2014): signature 0dp flat sharp-edge bar with 28% primary track + solid fill.
 * - MATERIAL_2 (2018): crisp 2dp subtly rounded bar.
 * - MATERIAL_3 (2021): pill-rounded bar.
 * - MATERIAL_3_EXPRESSIVE (2025): chunky segmented bar with a 4dp gap + trailing stop indicator dot.
 */
@Composable
fun AppProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
) {
    val effectiveHeight = when (style) {
        AppStyle.MATERIAL_1 -> 4.dp
        AppStyle.MATERIAL_2 -> 4.dp
        AppStyle.MATERIAL_3 -> height.coerceAtLeast(6.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> height.coerceAtLeast(10.dp)
    }
    val fillColor = if (style == AppStyle.MATERIAL_1) colors.accent else colors.primary
    val trackColor = when (style) {
        AppStyle.MATERIAL_1 -> fillColor.copy(alpha = 0.26f)
        AppStyle.MATERIAL_2 -> colors.primary.copy(alpha = 0.20f)
        AppStyle.MATERIAL_3 -> colors.primaryContainer
        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.primaryContainer
    }
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(effectiveHeight)
            .progressSemantics(progress()),
    ) {
        val clamped = progress().coerceIn(0f, 1f)
        when (style) {
            AppStyle.MATERIAL_1 -> {
                // Classic 2014 Material 1: razor-sharp 0dp corners, solid flat ink bar
                drawRect(color = trackColor, size = size)
                if (clamped > 0f) {
                    drawRect(color = fillColor, size = Size(size.width * clamped, size.height))
                }
            }
            AppStyle.MATERIAL_2 -> {
                val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                drawRoundRect(color = trackColor, size = size, cornerRadius = corner)
                if (clamped > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        size = Size(size.width * clamped, size.height),
                        cornerRadius = corner,
                    )
                }
            }
            AppStyle.MATERIAL_3 -> {
                val radius = size.height / 2f
                val corner = CornerRadius(radius, radius)
                drawRoundRect(color = trackColor, size = size, cornerRadius = corner)
                if (clamped > 0f) {
                    val fillWidth = (size.width * clamped).coerceAtLeast(size.height.coerceAtMost(size.width))
                    drawRoundRect(
                        color = fillColor,
                        size = Size(fillWidth, size.height),
                        cornerRadius = corner,
                    )
                }
            }
            AppStyle.MATERIAL_3_EXPRESSIVE -> {
                val radius = size.height / 2f
                val corner = CornerRadius(radius, radius)
                val gap = 4.dp.toPx()
                val activeWidth = if (clamped > 0f) {
                    (size.width * clamped).coerceAtLeast(size.height.coerceAtMost(size.width))
                } else {
                    0f
                }
                if (activeWidth > 0f) {
                    drawRoundRect(
                        color = fillColor,
                        size = Size(activeWidth, size.height),
                        cornerRadius = corner,
                    )
                }
                val trackStart = if (activeWidth > 0f) (activeWidth + gap).coerceAtMost(size.width) else 0f
                val remainingWidth = (size.width - trackStart).coerceAtLeast(0f)
                if (remainingWidth > size.height * 0.6f) {
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(trackStart, 0f),
                        size = Size(remainingWidth, size.height),
                        cornerRadius = corner,
                    )
                    // Signature M3 Expressive stop-indicator dot at the trailing edge
                    drawCircle(
                        color = fillColor,
                        radius = (size.height * 0.24f).coerceAtLeast(2.dp.toPx()),
                        center = Offset(size.width - radius, size.height / 2f),
                    )
                }
            }
        }
    }
}
