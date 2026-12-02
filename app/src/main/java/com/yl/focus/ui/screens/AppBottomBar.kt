package com.yl.focus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.TimerMode
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.theme.LocalAppColors

/** Bottom navigation for the two top-level destinations: 0=Focus, 1=Stats. */
@Composable
fun AppBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val colors = LocalAppColors.current
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = colors.accent,
        selectedTextColor = colors.accent,
        indicatorColor = colors.accent.copy(alpha = 0.14f),
        unselectedIconColor = colors.textSecondary,
        unselectedTextColor = colors.textSecondary,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 0.6.dp, color = colors.outline.copy(alpha = 0.6f))
        NavigationBar(
            containerColor = colors.surface.copy(alpha = 0.96f),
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
}

/** Floating capsule mini-player shown above the bottom bar when a focus timer is active in background. */
@Composable
fun ActiveTimerMiniBar(
    state: FocusUiState,
    onOpenTimer: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val running = state.running ?: return
    val colors = LocalAppColors.current
    val subject = state.planner.subjects.firstOrNull { it.id == running.subjectId }
    val subjectColor = parseHexColor(subject?.color.orEmpty()) ?: colors.accent
    val clockText = if (running.mode == TimerMode.POMODORO) {
        DurationFormatter.formatCountdownClock(state.remainingMs)
    } else {
        DurationFormatter.formatTimerClock(state.elapsedMs)
    }
    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(6.dp, shape, ambientColor = Color.Black.copy(alpha = 0.08f), spotColor = Color.Black.copy(alpha = 0.12f))
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, subjectColor.copy(alpha = 0.35f), shape)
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
