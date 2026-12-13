package com.yl.focus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.TimerMode
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Generation-authentic bottom navigation for the two top-level destinations: 0=Focus, 1=Stats.
 * - MATERIAL_1 (2014): solid paper sheet with crisp 8dp upward elevation shadow, no pill indicator, bold ink ripple.
 * - MATERIAL_2 (2018): crisp 1dp top border, clean surface, primary text/icon highlight without pill.
 * - MATERIAL_3 (2021): standard M3 tonal NavigationBar with oval pill active indicator.
 * - MATERIAL_3_EXPRESSIVE (2025): detached floating pill dock with bold high-chroma active capsule.
 */
@Composable
fun AppBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current

    when (style) {
        AppStyle.MATERIAL_1 -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(8f)
                    .shadow(
                        elevation = 8.dp,
                        shape = RectangleShape,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.44f),
                        clip = false,
                    )
                    .background(colors.surface)
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClassicNavItem(
                        selected = selected == 0,
                        label = "专注",
                        selectedIcon = Icons.Rounded.Timer,
                        unselectedIcon = Icons.Outlined.Timer,
                        activeColor = colors.primary,
                        inactiveColor = colors.textSecondary,
                        showTopIndicator = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(0) },
                    )
                    ClassicNavItem(
                        selected = selected == 1,
                        label = "统计",
                        selectedIcon = Icons.Rounded.BarChart,
                        unselectedIcon = Icons.Outlined.BarChart,
                        activeColor = colors.primary,
                        inactiveColor = colors.textSecondary,
                        showTopIndicator = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(1) },
                    )
                }
            }
        }

        AppStyle.MATERIAL_2 -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .navigationBarsPadding(),
            ) {
                HorizontalDivider(thickness = 1.dp, color = colors.divider)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ClassicNavItem(
                        selected = selected == 0,
                        label = "专注",
                        selectedIcon = Icons.Rounded.Timer,
                        unselectedIcon = Icons.Outlined.Timer,
                        activeColor = colors.primary,
                        inactiveColor = colors.textSecondary,
                        showTopIndicator = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(0) },
                    )
                    ClassicNavItem(
                        selected = selected == 1,
                        label = "统计",
                        selectedIcon = Icons.Rounded.BarChart,
                        unselectedIcon = Icons.Outlined.BarChart,
                        activeColor = colors.primary,
                        inactiveColor = colors.textSecondary,
                        showTopIndicator = false,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(1) },
                    )
                }
            }
        }

        AppStyle.MATERIAL_3 -> {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = colors.onPrimaryContainer,
                selectedTextColor = colors.textPrimary,
                indicatorColor = colors.primaryContainer,
                unselectedIconColor = colors.textSecondary,
                unselectedTextColor = colors.textSecondary,
            )
            NavigationBar(
                containerColor = colors.surfaceContainerLow,
                contentColor = colors.textPrimary,
                tonalElevation = 0.dp,
            ) {
                NavigationBarItem(
                    selected = selected == 0,
                    onClick = { onSelect(0) },
                    icon = {
                        Icon(
                            imageVector = if (selected == 0) Icons.Rounded.Timer else Icons.Outlined.Timer,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = "专注",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected == 0) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    colors = itemColors,
                )
                NavigationBarItem(
                    selected = selected == 1,
                    onClick = { onSelect(1) },
                    icon = {
                        Icon(
                            imageVector = if (selected == 1) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = "统计",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected == 1) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    colors = itemColors,
                )
            }
        }

        AppStyle.MATERIAL_3_EXPRESSIVE -> {
            val dockShape = RoundedCornerShape(32.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 28.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 6.dp,
                            shape = dockShape,
                            ambientColor = colors.primary.copy(alpha = 0.14f),
                            spotColor = colors.primary.copy(alpha = 0.22f),
                            clip = false,
                        )
                        .clip(dockShape)
                        .background(colors.surface)
                        .border(1.dp, colors.divider, dockShape)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpressiveDockItem(
                        selected = selected == 0,
                        label = "专注",
                        icon = if (selected == 0) Icons.Rounded.Timer else Icons.Outlined.Timer,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(0) },
                    )
                    ExpressiveDockItem(
                        selected = selected == 1,
                        label = "统计",
                        icon = if (selected == 1) Icons.Rounded.BarChart else Icons.Outlined.BarChart,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(1) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicNavItem(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    activeColor: Color,
    inactiveColor: Color,
    showTopIndicator: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val tint = if (selected) activeColor else inactiveColor
    Box(
        modifier = modifier
            .height(56.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = activeColor),
                role = Role.Tab,
                onClick = onClick,
            ),
    ) {
        if (showTopIndicator && selected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .align(Alignment.TopCenter)
                    .background(activeColor),
            )
        }
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = tint,
            )
        }
    }
}

@Composable
private fun ExpressiveDockItem(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val pillShape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(pillShape)
            .background(if (selected) colors.primary else Color.Transparent)
            .clickable(
                role = Role.Tab,
                onClick = onClick,
            ),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.onPrimary else colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (selected) colors.onPrimary else colors.textSecondary,
        )
    }
}

/** Mini-player bar shown above the bottom bar when a focus timer is active in background. */
@Composable
fun ActiveTimerMiniBar(
    state: FocusUiState,
    onOpenTimer: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val running = state.running ?: return
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val subject = state.planner.subjects.firstOrNull { it.id == running.subjectId }
    val subjectColor = parseHexColor(subject?.color.orEmpty()) ?: colors.primary
    val clockText = if (running.mode == TimerMode.POMODORO) {
        DurationFormatter.formatCountdownClock(state.remainingMs)
    } else {
        DurationFormatter.formatTimerClock(state.elapsedMs)
    }
    val shape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(8.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(20.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(28.dp)
    }
    val elevation = when (style) {
        AppStyle.MATERIAL_1 -> 6.dp
        AppStyle.MATERIAL_2 -> 2.dp
        AppStyle.MATERIAL_3 -> 0.dp
        AppStyle.MATERIAL_3_EXPRESSIVE -> 2.dp
    }
    val containerColor = when (style) {
        AppStyle.MATERIAL_3 -> colors.surfaceContainerHigh
        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.primaryContainer
        else -> colors.surface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.25f else 0.10f),
                        spotColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.40f else 0.16f),
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(containerColor)
            .then(
                if (style == AppStyle.MATERIAL_2) {
                    Modifier.border(1.dp, colors.outline, shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onOpenTimer)
            .padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (running.isPaused) colors.textSecondary else subjectColor),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subject?.name ?: running.subjectName.ifBlank { "专注中" },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when {
                    running.isPaused -> "已暂停 · 点击返回专注表盘"
                    running.mode == TimerMode.POMODORO -> "番茄倒计时进行中"
                    else -> "正向计时进行中"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
            )
        }
        Text(
            text = clockText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
            ),
            color = subjectColor,
        )
        IconButton(
            onClick = onTogglePause,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(subjectColor.copy(alpha = 0.14f)),
        ) {
            Icon(
                imageVector = if (running.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (running.isPaused) "继续计时" else "暂停计时",
                tint = subjectColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Icon(
            imageVector = Icons.Rounded.OpenInFull,
            contentDescription = "打开计时页",
            tint = colors.textSecondary,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(18.dp),
        )
    }
}
