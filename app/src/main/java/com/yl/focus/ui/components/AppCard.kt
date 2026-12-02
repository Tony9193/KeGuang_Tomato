package com.yl.focus.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Elevated semantic content card with standard inner padding.
 *
 * @param modifier outer card modifier.
 * @param style visual style; defaults to [LocalAppStyle].
 * @param colors semantic palette; defaults to [LocalAppColors].
 * @param shapes shape tokens; defaults to [LocalAppShapes].
 * @param contentPadding padding around [content].
 * @param onClick optional click action; omitted for a static card.
 * @param content card content arranged in a [ColumnScope].
 */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
    elevated: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(LocalAppDimens.current.spacingLarge),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppSurface(
        modifier = modifier,
        style = style,
        colors = colors,
        shapes = shapes,
        elevated = elevated,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}
