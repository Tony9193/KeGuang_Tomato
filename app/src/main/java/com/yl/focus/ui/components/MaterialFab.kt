package com.yl.focus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalReduceMotion

/**
 * Signature Floating Action Button adapted across all four Material Design generations:
 * - MATERIAL_1 (2014): 56dp exact circle in bold contrasting accent color with 6dp -> 12dp physical shadow.
 * - MATERIAL_2 (2018): iconic Extended FAB pill with icon + crisp label.
 * - MATERIAL_3 (2021): 56dp squircle (16dp radius) filled with calm tonal primaryContainer.
 * - MATERIAL_3_EXPRESSIVE (2025): oversized 68dp high-chroma FAB with spring shape morph on press.
 */
@Composable
fun MaterialFab(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    when (style) {
        AppStyle.MATERIAL_1 -> {
            val elevation by animateDpAsState(
                targetValue = if (pressed) 12.dp else 6.dp,
                animationSpec = if (reduceMotion) tween(0) else tween(120),
                label = "md1FabElevation",
            )
            Box(
                modifier = modifier
                    .size(56.dp)
                    .shadow(
                        elevation = elevation,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.30f),
                        spotColor = Color.Black.copy(alpha = 0.48f),
                        clip = false,
                    )
                    .clip(CircleShape)
                    .background(colors.accent)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = Color.White),
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        AppStyle.MATERIAL_2 -> {
            val elevation by animateDpAsState(
                targetValue = if (pressed) 8.dp else 4.dp,
                animationSpec = if (reduceMotion) tween(0) else tween(120),
                label = "md2FabElevation",
            )
            val shape = RoundedCornerShape(50)
            Row(
                modifier = modifier
                    .height(48.dp)
                    .shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.16f),
                        spotColor = Color.Black.copy(alpha = 0.28f),
                        clip = false,
                    )
                    .clip(shape)
                    .background(colors.primary)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = Color.White),
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onPrimary,
                )
            }
        }

        AppStyle.MATERIAL_3 -> {
            val shape = RoundedCornerShape(16.dp)
            Box(
                modifier = modifier
                    .size(56.dp)
                    .shadow(
                        elevation = 2.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.08f),
                        spotColor = Color.Black.copy(alpha = 0.12f),
                        clip = false,
                    )
                    .clip(shape)
                    .background(colors.primaryContainer)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = colors.onPrimaryContainer),
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = label
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        AppStyle.MATERIAL_3_EXPRESSIVE -> {
            val corner by animateDpAsState(
                targetValue = if (pressed && !reduceMotion) 34.dp else 22.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "m3eFabCorner",
            )
            val scale by animateFloatAsState(
                targetValue = if (pressed && !reduceMotion) 0.92f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "m3eFabScale",
            )
            val shape = RoundedCornerShape(corner)
            Box(
                modifier = modifier
                    .size(68.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .shadow(
                        elevation = 4.dp,
                        shape = shape,
                        ambientColor = colors.accent.copy(alpha = 0.22f),
                        spotColor = colors.accent.copy(alpha = 0.34f),
                        clip = false,
                    )
                    .clip(shape)
                    .background(colors.accent)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = colors.onAccent),
                        role = Role.Button,
                        onClick = onClick,
                    )
                    .semantics {
                        role = Role.Button
                        contentDescription = label
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}
