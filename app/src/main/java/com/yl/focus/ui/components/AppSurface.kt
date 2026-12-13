package com.yl.focus.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Shared styled container and the single entry point for all four Material generation surfaces.
 *
 * Surface background/clip/elevation are applied before click handling so Material ink ripples
 * render crisply inside the clipped contour and pressed elevation/morph states react immediately.
 */
@Composable
fun AppSurface(
    modifier: Modifier = Modifier,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
    shape: androidx.compose.foundation.shape.CornerBasedShape = shapes.forStyle(style),
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = LocalAppDimens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(
                color = if (style == AppStyle.MATERIAL_1) colors.primary else colors.textPrimary,
            ),
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .surfaceVisual(style, colors, shape, dimens, elevated, pressed = pressed && onClick != null)
            .then(clickModifier),
        content = content,
    )
}
