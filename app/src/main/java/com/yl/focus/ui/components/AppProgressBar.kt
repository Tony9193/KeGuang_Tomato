package com.yl.focus.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalReduceTransparency

/**
 * Capsule determinate linear progress indicator with rounded fill end-caps.
 */
@Composable
fun AppProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
) {
    val reduceTransparency = LocalReduceTransparency.current
    val trackColor = colors.outline.copy(alpha = if (reduceTransparency) 0.65f else 0.45f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .progressSemantics(progress()),
    ) {
        val radius = size.height / 2f
        val corner = CornerRadius(radius, radius)
        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = corner,
        )
        val clamped = progress().coerceIn(0f, 1f)
        if (clamped > 0f) {
            val fillWidth = (size.width * clamped).coerceAtLeast(size.height.coerceAtMost(size.width))
            val brush = Brush.horizontalGradient(
                colors = listOf(
                    colors.accent.copy(alpha = 0.88f),
                    colors.accent,
                ),
            )
            drawRoundRect(
                brush = brush,
                size = Size(fillWidth, size.height),
                cornerRadius = corner,
            )
        }
    }
}
