package com.yl.focus.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout

/**
 * Right-side vertical navigation rail for unfolded foldables (Xiaomi 18 Fold / iPhone Duo style),
 * adapting its elevation, dividers, indicators, and FAB silhouette across all 4 Material generations.
 */
@Composable
fun RightNavigationRail(
    selectedTab: Int,
    sidebarExpanded: Boolean,
    hasRunningTimer: Boolean,
    onSelectTab: (Int) -> Unit,
    onToggleSidebar: () -> Unit,
    onQuickStartOrOpenTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val foldable = LocalFoldableLayout.current
    val railWidth = if (foldable.supportsSideBySidePanes) 74.dp else 64.dp

    when (style) {
        AppStyle.MATERIAL_3_EXPRESSIVE -> {
            val dockShape = RoundedCornerShape(32.dp)
            Box(
                modifier = modifier
                    .fillMaxHeight()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(end = 10.dp, top = 10.dp, bottom = 10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(railWidth)
                        .fillMaxHeight()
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
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    SidebarToggleItem(
                        expanded = sidebarExpanded,
                        style = style,
                        onClick = onToggleSidebar,
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RailDestination(
                            selected = selectedTab == 0,
                            label = "专注",
                            selectedIcon = Icons.Rounded.Timer,
                            unselectedIcon = Icons.Outlined.Timer,
                            style = style,
                            onClick = { onSelectTab(0) },
                        )
                        RailDestination(
                            selected = selectedTab == 1,
                            label = "统计",
                            selectedIcon = Icons.Rounded.BarChart,
                            unselectedIcon = Icons.Outlined.BarChart,
                            style = style,
                            onClick = { onSelectTab(1) },
                        )
                        RailDestination(
                            selected = selectedTab == 2,
                            label = "设置",
                            selectedIcon = Icons.Rounded.Settings,
                            unselectedIcon = Icons.Outlined.Settings,
                            style = style,
                            onClick = { onSelectTab(2) },
                        )
                    }
                    CompactRailFab(
                        hasRunningTimer = hasRunningTimer,
                        style = style,
                        onClick = onQuickStartOrOpenTimer,
                    )
                }
            }
        }

        else -> {
            val containerColor = when (style) {
                AppStyle.MATERIAL_3 -> colors.surfaceContainerLow
                else -> colors.surface
            }
            val railModifier = when (style) {
                AppStyle.MATERIAL_1 -> Modifier
                    .zIndex(8f)
                    .shadow(
                        elevation = 6.dp,
                        shape = RectangleShape,
                        ambientColor = Color.Black.copy(alpha = 0.24f),
                        spotColor = Color.Black.copy(alpha = 0.40f),
                        clip = false,
                    )
                else -> Modifier
            }
            Row(
                modifier = modifier
                    .fillMaxHeight()
                    .then(railModifier)
                    .background(containerColor),
            ) {
                if (style == AppStyle.MATERIAL_2) {
                    VerticalDivider(thickness = 1.dp, color = colors.divider)
                }
                Column(
                    modifier = Modifier
                        .width(railWidth)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    SidebarToggleItem(
                        expanded = sidebarExpanded,
                        style = style,
                        onClick = onToggleSidebar,
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RailDestination(
                            selected = selectedTab == 0,
                            label = "专注",
                            selectedIcon = Icons.Rounded.Timer,
                            unselectedIcon = Icons.Outlined.Timer,
                            style = style,
                            onClick = { onSelectTab(0) },
                        )
                        RailDestination(
                            selected = selectedTab == 1,
                            label = "统计",
                            selectedIcon = Icons.Rounded.BarChart,
                            unselectedIcon = Icons.Outlined.BarChart,
                            style = style,
                            onClick = { onSelectTab(1) },
                        )
                        RailDestination(
                            selected = selectedTab == 2,
                            label = "设置",
                            selectedIcon = Icons.Rounded.Settings,
                            unselectedIcon = Icons.Outlined.Settings,
                            style = style,
                            onClick = { onSelectTab(2) },
                        )
                    }
                    CompactRailFab(
                        hasRunningTimer = hasRunningTimer,
                        style = style,
                        onClick = onQuickStartOrOpenTimer,
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarToggleItem(
    expanded: Boolean,
    style: AppStyle,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val shape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(6.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(14.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> CircleShape
    }
    Column(
        modifier = Modifier
            .clip(shape)
            .background(if (expanded) colors.primaryContainer else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .semantics { contentDescription = if (expanded) "收起右侧栏" else "展开右侧栏" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = if (expanded) {
                Icons.AutoMirrored.Rounded.KeyboardArrowRight
            } else {
                Icons.AutoMirrored.Rounded.KeyboardArrowLeft
            },
            contentDescription = null,
            tint = if (expanded) colors.onPrimaryContainer else colors.textSecondary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = if (expanded) "收起" else "侧栏",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (expanded) FontWeight.Bold else FontWeight.Normal,
            color = if (expanded) colors.onPrimaryContainer else colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun RailDestination(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    style: AppStyle,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val activeTint = when {
        style == AppStyle.MATERIAL_3_EXPRESSIVE && selected -> colors.onPrimary
        style == AppStyle.MATERIAL_3 && selected -> colors.onPrimaryContainer
        selected -> colors.primary
        else -> colors.textSecondary
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = colors.primary),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (style == AppStyle.MATERIAL_1 && selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(3.dp)
                    .height(36.dp)
                    .background(colors.primary),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            val pillBg = when {
                !selected -> Color.Transparent
                style == AppStyle.MATERIAL_3 -> colors.primaryContainer
                style == AppStyle.MATERIAL_3_EXPRESSIVE -> colors.primary
                else -> Color.Transparent
            }
            val pillShape = RoundedCornerShape(999.dp)
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(32.dp)
                    .clip(pillShape)
                    .background(pillBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = null,
                    tint = activeTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) colors.primary else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun CompactRailFab(
    hasRunningTimer: Boolean,
    style: AppStyle,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val fabShape = when (style) {
        AppStyle.MATERIAL_1, AppStyle.MATERIAL_2 -> CircleShape
        AppStyle.MATERIAL_3 -> RoundedCornerShape(14.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(18.dp)
    }
    val bg = when (style) {
        AppStyle.MATERIAL_1 -> colors.accent
        AppStyle.MATERIAL_2 -> colors.primary
        AppStyle.MATERIAL_3 -> colors.primaryContainer
        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.accent
    }
    val fg = when (style) {
        AppStyle.MATERIAL_1 -> colors.onAccent
        AppStyle.MATERIAL_2 -> colors.onPrimary
        AppStyle.MATERIAL_3 -> colors.onPrimaryContainer
        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.onAccent
    }
    val elevation = when (style) {
        AppStyle.MATERIAL_1 -> 6.dp
        AppStyle.MATERIAL_2 -> 3.dp
        AppStyle.MATERIAL_3 -> 1.dp
        AppStyle.MATERIAL_3_EXPRESSIVE -> 3.dp
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .shadow(
                elevation = elevation,
                shape = fabShape,
                ambientColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.28f else 0.14f),
                spotColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.44f else 0.22f),
                clip = false,
            )
            .clip(fabShape)
            .background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = if (hasRunningTimer) "返回计时" else "开始专注" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (hasRunningTimer) Icons.Rounded.Timer else Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(24.dp),
        )
    }
}

/**
 * Dual-pane foldable layout with a right-side expandable supporting pane:
 * - On unfolded displays (>= 540dp): true iPhone Duo / Master-Detail side-by-side split with center
 *   fold divider, smoothly collapsing/expanding the right pane when toggled.
 * - On narrow displays when user manually forces Foldable mode: right-side sliding overlay drawer
 *   adjacent to the RightNavigationRail so nothing ever cramps.
 */
@Composable
fun FoldableSplitContainer(
    sidebarExpanded: Boolean,
    onDismissOverlaySidebar: () -> Unit,
    modifier: Modifier = Modifier,
    mainPane: @Composable () -> Unit,
    supportingPane: @Composable () -> Unit,
) {
    val foldable = LocalFoldableLayout.current
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current

    if (foldable.supportsSideBySidePanes) {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val supportingWidth = (maxWidth * foldable.supportingPaneWeight).coerceIn(240.dp, 460.dp)
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    mainPane()
                }
                AnimatedVisibility(
                    visible = sidebarExpanded,
                    enter = expandHorizontally(expandFrom = Alignment.End) + fadeIn(),
                    exit = shrinkHorizontally(shrinkTowards = Alignment.End) + fadeOut(),
                ) {
                    Row(
                        modifier = Modifier
                            .width(supportingWidth)
                            .fillMaxHeight(),
                    ) {
                        // Clean fold-seam divider visually separating left & right displays
                        VerticalDivider(thickness = 1.dp, color = colors.divider)
                        Box(modifier = Modifier.fillMaxSize()) {
                            supportingPane()
                        }
                    }
                }
            }
        }
    } else {
        // Compact forced-foldable mode: right-side expandable drawer panel next to the rail
        Box(modifier = modifier.fillMaxSize()) {
            mainPane()
            AnimatedVisibility(
                visible = sidebarExpanded,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissOverlaySidebar,
                        ),
                )
            }
            AnimatedVisibility(
                visible = sidebarExpanded,
                enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                val drawerBg = if (style == AppStyle.MATERIAL_1) colors.background else colors.surface
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.86f)
                        .widthIn(max = 320.dp)
                        .shadow(
                            elevation = if (style == AppStyle.MATERIAL_1) 12.dp else 6.dp,
                            shape = RectangleShape,
                            ambientColor = Color.Black.copy(alpha = 0.30f),
                            spotColor = Color.Black.copy(alpha = 0.45f),
                            clip = false,
                        )
                        .background(drawerBg),
                ) {
                    VerticalDivider(thickness = 1.dp, color = colors.divider)
                    Box(modifier = Modifier.fillMaxSize()) {
                        supportingPane()
                    }
                }
            }
        }
    }
}
