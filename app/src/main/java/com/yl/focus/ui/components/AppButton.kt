package com.yl.focus.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tonal: Boolean = false,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
    content: @Composable RowScope.() -> Unit,
) {
    val dimens = LocalAppDimens.current
    val background = when {
        tonal -> colors.surfaceElevated
        enabled -> colors.accent
        else -> colors.accent.copy(alpha = 0.42f)
    }
    val contentColor = when {
        !enabled -> colors.textSecondary
        tonal -> colors.textPrimary
        else -> colors.onAccent
    }
    val outlineColor = if (tonal) colors.outline else background
    AppSurface(
        modifier = modifier
            .heightIn(min = dimens.minTouchTarget)
            .alpha(if (enabled) 1f else 0.55f)
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            },
        style = style,
        colors = colors.copy(
            surface = background,
            surfaceElevated = background,
            outline = outlineColor,
        ),
        shapes = shapes,
        shape = shapes.medium,
        elevated = true,
        onClick = if (enabled) onClick else null,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
