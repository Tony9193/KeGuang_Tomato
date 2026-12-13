package com.yl.focus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.FocusSession
import com.yl.focus.core.SubjectStat
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.components.AppCard
import com.yl.focus.ui.components.AppProgressBar
import com.yl.focus.ui.components.AppTopBar
import com.yl.focus.ui.components.FoldableSplitContainer
import com.yl.focus.ui.components.hasColoredTopBar
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SessionTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

@Composable
fun StatsScreen(
    state: FocusUiState,
    onOpenHeatmap: () -> Unit,
    onOpenSettings: () -> Unit,
    sidebarExpanded: Boolean = true,
    onDismissOverlaySidebar: () -> Unit = {},
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val foldable = LocalFoldableLayout.current
    val stats = state.stats
    val coloredBar = style.hasColoredTopBar()

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "统计",
            subtitle = if (stats != null && stats.daysToTarget >= 0L) {
                "距目标日 ${state.planner.targetDate} 还有 ${stats.daysToTarget} 天"
            } else {
                "每一段专注都算数"
            },
            actions = {
                PillBadge(
                    text = "Lv.${stats?.level ?: 1}",
                    containerColor = if (coloredBar) colors.onPrimary.copy(alpha = 0.20f) else colors.primaryContainer,
                    contentColor = if (coloredBar) colors.onPrimary else colors.onPrimaryContainer,
                )
                if (!foldable.useFoldableLayout) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "打开设置",
                            tint = if (coloredBar) colors.onPrimary else colors.textSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            },
        )

        if (stats == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(dimens.spacingXl),
                contentAlignment = Alignment.Center,
            ) {
                CenteredMessage(if (state.loading) "正在读取学习记录…" else "暂无统计数据")
            }
        } else if (foldable.useFoldableLayout) {
            FoldableSplitContainer(
                sidebarExpanded = sidebarExpanded,
                onDismissOverlaySidebar = onDismissOverlaySidebar,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                mainPane = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(dimens.spacingMedium),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
                    ) {
                        item(key = "hero") { HeroSummaryCard(state = state) }
                        item(key = "trend") { TrendCard(state = state, onOpenHeatmap = onOpenHeatmap) }
                    }
                },
                supportingPane = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding(),
                        contentPadding = PaddingValues(dimens.spacingMedium),
                        verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
                    ) {
                        item(key = "subjects") { SubjectSection(state = state) }
                        item(key = "history") { HistorySection(state = state) }
                    }
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = dimens.spacingMedium,
                    top = dimens.spacingMedium,
                    end = dimens.spacingMedium,
                    bottom = dimens.spacingXl,
                ),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
            ) {
                item(key = "hero") { HeroSummaryCard(state = state) }
                item(key = "trend") { TrendCard(state = state, onOpenHeatmap = onOpenHeatmap) }
                item(key = "subjects") { SubjectSection(state = state) }
                item(key = "history") { HistorySection(state = state) }
            }
        }
    }
}

@Composable
private fun HeroSummaryCard(state: FocusUiState) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val stats = requireNotNull(state.stats)

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
            ) {
                MetricColumn(
                    label = "今日专注",
                    value = DurationFormatter.formatTodayDuration(stats.todayMs).ifBlank { "0 分钟" },
                    detail = "今日 ${stats.todayCount} 次",
                    modifier = Modifier.weight(1f),
                )
                MetricColumn(
                    label = "连续打卡",
                    value = "${stats.streakDays} 天",
                    detail = "稳定节奏",
                    modifier = Modifier.weight(1f),
                )
                MetricColumn(
                    label = "总有效经验",
                    value = DurationFormatter.formatHoursPrecise(stats.effectiveHours),
                    detail = "目标 ${formatDecimal(state.planner.totalTargetHours)} h",
                    modifier = Modifier.weight(1f),
                )
            }
            AppProgressBar(progress = { stats.targetProgress.toFloat() }, height = 8.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
            ) {
                Text(
                    text = "总目标达成 ${formatPercent(stats.targetProgress)}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Text(
                    text = "原始累计 ${DurationFormatter.formatHoursPrecise(stats.rawHoursTotal)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun MetricColumn(
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TrendCard(
    state: FocusUiState,
    onOpenHeatmap: () -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val stats = requireNotNull(state.stats)
    val week = stats.dailySeries.takeLast(7)
    val weekMax = week.maxOfOrNull { it.ms } ?: 0L
    val monthMax = stats.dailySeries.maxOfOrNull { it.ms } ?: 0L

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "近 7 日趋势",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Text(
                    text = "热力图日历 ›",
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenHeatmap)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                week.forEachIndexed { index, point ->
                    val ratio = if (weekMax > 0L) point.ms.toFloat() / weekMax.toFloat() else 0f
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (point.ms > 0L) shortDuration(point.ms) else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.surfaceElevated),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            if (point.ms > 0L) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp * ratio.coerceIn(0.12f, 1f))
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(colors.accent),
                                )
                            }
                        }
                        Text(
                            text = if (index == week.lastIndex) "今日" else point.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (index == week.lastIndex) colors.accent else colors.textSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenHeatmap),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                stats.dailySeries.forEach { point ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(heatColorFor(point.ms, monthMax, colors)),
                    )
                }
            }
            Text(
                text = "近 ${stats.dailySeries.size} 天 · 颜色越深，当天专注越久",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun SubjectSection(state: FocusUiState) {
    val dimens = LocalAppDimens.current
    val stats = requireNotNull(state.stats)
    var expanded by rememberSaveable { mutableStateOf(true) }

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            SectionHeader(
                title = "科目完成度",
                trailing = "${stats.subjectStats.size} 个科目",
                expanded = expanded,
                onToggle = { expanded = !expanded },
            )
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                    stats.subjectStats.forEach { subject ->
                        SubjectRow(subject = subject)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectRow(subject: SubjectStat) {
    val colors = LocalAppColors.current
    val subjectColor = parseHexColor(subject.color) ?: colors.accent
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(subjectColor),
            )
            Text(
                text = subject.name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${DurationFormatter.formatHoursPrecise(subject.rawHours)} / ${formatDecimal(subject.targetHours)} h",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
            Text(
                text = formatPercent(subject.targetPercent),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = subjectColor,
            )
        }
        AppProgressBar(
            progress = { subject.targetPercent.toFloat() },
            height = 5.dp,
            colors = colors.copy(accent = subjectColor),
        )
    }
}

@Composable
private fun HistorySection(state: FocusUiState) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val stats = requireNotNull(state.stats)
    var expanded by rememberSaveable { mutableStateOf(false) }
    val subjectNames = state.planner.subjects.associate { it.id to it.name }
    val subjectColors = state.planner.subjects.associate { it.id to it.color }

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            SectionHeader(
                title = "最近专注记录",
                trailing = "共 ${stats.sessionCount} 次",
                expanded = expanded,
                onToggle = { expanded = !expanded },
            )
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingSmall)) {
                    if (state.sessions.isEmpty()) {
                        Text(
                            text = "暂无专注记录，开始第一段专注吧",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    } else {
                        state.sessions.take(10).forEach { session ->
                            HistoryRow(
                                session = session,
                                subjectName = subjectNames[session.subjectId] ?: session.subjectId,
                                subjectColor = parseHexColor(subjectColors[session.subjectId].orEmpty())
                                    ?: colors.accent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    session: FocusSession,
    subjectName: String,
    subjectColor: Color,
) {
    val colors = LocalAppColors.current
    val time = Instant.ofEpochMilli(session.startedAt)
        .atZone(ZoneId.systemDefault())
        .format(SessionTimeFormatter)
    val reasonLabel = when (session.endReason) {
        "pomodoro" -> "番茄"
        "recovered" -> "恢复"
        else -> "专注"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(subjectColor),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subjectName,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
        }
        PillBadge(
            text = reasonLabel,
            containerColor = subjectColor.copy(alpha = 0.12f),
            contentColor = subjectColor,
        )
        Text(
            text = DurationFormatter.formatDurationHuman(session.activeMs),
            modifier = Modifier.width(76.dp),
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    trailing: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
        )
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起" else "展开",
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun shortDuration(ms: Long): String = when {
    ms < 60_000L -> "<1m"
    ms < 3_600_000L -> "${ms / 60_000L}m"
    else -> String.format(Locale.ROOT, "%.1fh", ms / 3_600_000.0)
}
