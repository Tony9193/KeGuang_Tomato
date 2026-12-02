package com.yl.focus.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppDimens
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Shared styled container and the single entry point for all style-specific painting.
 *
 * Content is arranged in a [Column]. Omit [onClick] for a static container, or provide it
 * to get an accessible clickable surface. [shape] defaults to the style's shape token.
 * Glass surfaces adapt automatically to the active transparency preference and liquid
 * glass automatically falls back to glass below Android 13.
 *
 * @param modifier modifier applied to the outer surface.
 * @param style visual style; defaults to [LocalAppStyle].
 * @param colors semantic palette; defaults to [LocalAppColors].
 * @param shapes shape tokens; defaults to [LocalAppShapes].
 * @param shape optional explicit contour, otherwise derived from [shapes] and [style].
 * @param elevated uses `surfaceElevated` instead of `surface`.
 * @param onClick optional click action; `null` produces a non-clickable container.
 * @param content content inside the surface's column.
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
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .then(clickModifier)
            .surfaceVisual(style, colors, shape, dimens, elevated),
        content = content,
    )
}
