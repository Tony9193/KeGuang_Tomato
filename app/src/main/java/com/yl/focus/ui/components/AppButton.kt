package com.yl.focus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.yl.focus.ui.theme.LocalReduceMotion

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
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val background = when (style) {
        AppStyle.MATERIAL_1 -> when {
            tonal -> colors.surface
            enabled -> colors.primary
            else -> colors.primary.copy(alpha = 0.42f)
        }
        AppStyle.MATERIAL_2 -> when {
            tonal -> Color.Transparent
            enabled -> colors.primary
            else -> colors.primary.copy(alpha = 0.42f)
        }
        AppStyle.MATERIAL_3 -> when {
            tonal -> colors.primaryContainer
            enabled -> colors.primary
            else -> colors.primary.copy(alpha = 0.42f)
        }
        AppStyle.MATERIAL_3_EXPRESSIVE -> when {
            tonal -> colors.primaryContainer
            enabled -> colors.primary
            else -> colors.primary.copy(alpha = 0.42f)
        }
    }

    val contentColor = when {
        !enabled -> colors.textSecondary
        tonal && style == AppStyle.MATERIAL_1 -> colors.primary
        tonal && style == AppStyle.MATERIAL_2 -> colors.primary
        tonal -> colors.onPrimaryContainer
        else -> colors.onPrimary
    }

    val expressiveCorner by animateDpAsState(
        targetValue = if (style == AppStyle.MATERIAL_3_EXPRESSIVE && pressed && !reduceMotion) 12.dp else 28.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "m3eBtnCorner",
    )

    val buttonShape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(4.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(50)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(expressiveCorner)
    }

    val md1Elevation by animateDpAsState(
        targetValue = when {
            style != AppStyle.MATERIAL_1 -> 0.dp
            !enabled -> 0.dp
            tonal -> if (pressed) 4.dp else 2.dp
            else -> if (pressed) 7.dp else 3.dp
        },
        animationSpec = if (reduceMotion) tween(0) else tween(100),
        label = "md1BtnElevation",
    )

    val shadowModifier = if (style == AppStyle.MATERIAL_1 && md1Elevation > 0.dp) {
        Modifier.shadow(
            elevation = md1Elevation,
            shape = buttonShape,
            ambientColor = Color.Black.copy(alpha = 0.25f),
            spotColor = Color.Black.copy(alpha = 0.40f),
            clip = false,
        )
    } else if (style == AppStyle.MATERIAL_2 && !tonal && enabled) {
        Modifier.shadow(
            elevation = if (pressed) 3.dp else 1.dp,
            shape = buttonShape,
            ambientColor = Color.Black.copy(alpha = 0.12f),
            spotColor = Color.Black.copy(alpha = 0.20f),
            clip = false,
        )
    } else {
        Modifier
    }

    val borderModifier = if (style == AppStyle.MATERIAL_2 && tonal) {
        Modifier.border(1.dp, colors.outline, buttonShape)
    } else {
        Modifier
    }

    val minHeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) 52.dp else dimens.minTouchTarget

    Row(
        modifier = modifier
            .heightIn(min = minHeight)
            .alpha(if (enabled) 1f else 0.55f)
            .then(shadowModifier)
            .clip(buttonShape)
            .background(background)
            .then(borderModifier)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(
                    color = if (tonal) colors.primary else contentColor,
                ),
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}
