package com.yl.focus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yl.focus.core.FocusSession
import com.yl.focus.core.StatsCalculator
import com.yl.focus.ui.components.AppCard
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapSheet(
    sessions: List<FocusSession>,
    initialDate: LocalDate,
    onDismiss: () -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var year by remember(initialDate) { mutableIntStateOf(initialDate.year) }
    var month by remember(initialDate) { mutableIntStateOf(initialDate.monthValue) }
    var yearMode by remember { mutableStateOf(false) }
    var hideHours by remember { mutableStateOf(false) }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }

    val daily = remember(sessions, year) {
        StatsCalculator.dailyMs(
            sessions = sessions,
            from = StatsCalculator.startOfLocalYear(year),
            to = StatsCalculator.endOfLocalYear(year),
        )
    }
    val heatmap = remember(sessions, year) { StatsCalculator.heatmap(sessions, year) }
    val monthly = remember(daily, year) { StatsCalculator.monthlyMs(daily, year) }
    val selectedStats = remember(sessions, selectedDate) {
        StatsCalculator.dailyStats(sessions, selectedDate)
    }
    val currentMonth = YearMonth.of(year, month)
    val monthMax = monthly.getOrElse(month - 1) { 0L }
    val yearMax = heatmap.dailyMs.maxOrNull() ?: 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.textPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = dimens.spacingMedium,
                    end = dimens.spacingMedium,
                    bottom = dimens.spacingLarge,
                ),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "热力图",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "关闭热力图",
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        if (yearMode) {
                            year -= 1
                            selectedDate = LocalDate.of(year, month, 1)
                        } else {
                            val previous = currentMonth.minusMonths(1)
                            year = previous.year
                            month = previous.monthValue
                            selectedDate = previous.atDay(1)
                        }
                    },
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = if (yearMode) "上一年" else "上个月")
                }
                Text(
                    text = if (yearMode) "$year 年" else String.format(Locale.ROOT, "%04d-%02d", year, month),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                IconButton(
                    onClick = {
                        if (yearMode) {
                            year += 1
                            selectedDate = LocalDate.of(year, month, 1)
                        } else {
                            val next = currentMonth.plusMonths(1)
                            year = next.year
                            month = next.monthValue
                            selectedDate = next.atDay(1)
                        }
                    },
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = if (yearMode) "下一年" else "下个月")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
            ) {
                TextButton(onClick = { yearMode = !yearMode }) {
                    Text(if (yearMode) "查看月度" else "查看年度")
                }
                TextButton(onClick = { hideHours = !hideHours }) {
                    Text(if (hideHours) "显示时长" else "隐藏时长")
                }
            }

            if (yearMode) {
                YearHeatmap(
                    year = year,
                    heatmap = heatmap,
                    daily = daily,
                    maxMs = yearMax,
                    onPickDate = { picked ->
                        selectedDate = picked
                        month = picked.monthValue
                        yearMode = false
                    },
                )
            } else {
                MonthHeatmap(
                    yearMonth = currentMonth,
                    heatmap = heatmap,
                    daily = daily,
                    maxMs = monthMax,
                    selectedDate = selectedDate,
                    hideHours = hideHours,
                    onPickDate = { selectedDate = it },
                )
            }

            HeatLegend(scale = colors.heatScale)

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingSmall)) {
                    if (yearMode) {
                        SummaryLine(
                            title = "全年合计",
                            totalMs = monthly.sum(),
                            activeDays = heatmap.dailyMs.count { it > 0L },
                            totalDays = heatmap.daysInYear,
                        )
                    } else {
                        SummaryLine(
                            title = "本月合计",
                            totalMs = monthly.getOrElse(month - 1) { 0L },
                            activeDays = (1..currentMonth.lengthOfMonth()).count { day ->
                                (daily[currentMonth.atDay(day).toString()] ?: 0L) > 0L
                            },
                            totalDays = currentMonth.lengthOfMonth(),
                        )
                        Text(
                            text = buildString {
                                append(selectedDate)
                                append(" · ")
                                append(if (selectedStats.totalMs > 0L) formatDuration(selectedStats.totalMs) else "没有记录")
                                append(" · ${selectedStats.sessionCount} 次")
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                        )
                        if (selectedStats.subjectMs.isNotEmpty()) {
                            Text(
                                text = "当天按科目拆分统计，暂停间隙不计入时长",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeatmap(
    yearMonth: YearMonth,
    heatmap: com.yl.focus.core.YearHeatmap,
    daily: Map<String, Long>,
    maxMs: Long,
    selectedDate: LocalDate,
    hideHours: Boolean,
    onPickDate: (LocalDate) -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val firstOffset = (yearMonth.atDay(1).dayOfWeek.value + 6) % 7
    val cellCount = firstOffset + yearMonth.lengthOfMonth()
    val rowCount = (cellCount + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
        ) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        repeat(rowCount) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
            ) {
                repeat(7) { column ->
                    val day = row * 7 + column - firstOffset + 1
                    if (day in 1..yearMonth.lengthOfMonth()) {
                        val date = yearMonth.atDay(day)
                        val index = date.toEpochDay() - LocalDate.of(yearMonth.year, 1, 1).toEpochDay()
                        val safeMs = heatmap.dailyMs.getOrElse(index.toInt()) { 0L }
                        val fill = heatColorFor(safeMs, maxMs, colors)
                        val selected = date == selectedDate
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .background(fill, RoundedCornerShape(6.dp))
                                .then(
                                    if (selected) {
                                        Modifier.border(2.dp, colors.accent, RoundedCornerShape(6.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onPickDate(date) }
                                .semantics {
                                    contentDescription = "$date，${formatDuration(safeMs)}"
                                }
                                .padding(vertical = dimens.spacingXs, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = day.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = fill.contrastingContentColor(),
                            )
                            if (!hideHours) {
                                Text(
                                    text = heatDuration(safeMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fill.contrastingContentColor(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Box(modifier = Modifier.weight(1f).heightIn(min = 52.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun YearHeatmap(
    year: Int,
    heatmap: com.yl.focus.core.YearHeatmap,
    daily: Map<String, Long>,
    maxMs: Long,
    onPickDate: (LocalDate) -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingXs)) {
        repeat(12) { monthIndex ->
            val yearMonth = YearMonth.of(year, monthIndex + 1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimens.spacingXs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${monthIndex + 1}月",
                    modifier = Modifier.width(28.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
                repeat(yearMonth.lengthOfMonth()) { dayIndex ->
                    val day = dayIndex + 1
                    val date = yearMonth.atDay(day)
                    val index = date.toEpochDay() - LocalDate.of(year, 1, 1).toEpochDay()
                    val ms = heatmap.dailyMs.getOrElse(index.toInt()) { 0L }
                    val fill = heatColorFor(ms, maxMs, colors)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(18.dp)
                            .background(fill, RoundedCornerShape(2.dp))
                            .clickable { onPickDate(date) }
                            .semantics { contentDescription = "$date，${formatDuration(ms)}" },
                    )
                }
            }
        }
        Text(
            text = "点任意一天查看该月；本年共有 ${daily.values.count { it > 0L }} 天有记录",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun HeatLegend(scale: List<Color>) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "少",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
        scale.forEach { color ->
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(color, RoundedCornerShape(2.dp)),
            )
        }
        Text(
            text = "多",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun SummaryLine(
    title: String,
    totalMs: Long,
    activeDays: Int,
    totalDays: Int,
) {
    val colors = LocalAppColors.current
    val attendance = if (totalDays > 0) activeDays * 100 / totalDays else 0
    Column(verticalArrangement = Arrangement.spacedBy(LocalAppDimens.current.spacingXs)) {
        Text(
            text = "$title ${formatDuration(totalMs)}",
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary,
        )
        Text(
            text = "$activeDays 天有记录 · 出勤 $attendance% · ${attendanceVerdict(totalMs, attendance)}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.success,
        )
    }
}

private fun attendanceVerdict(totalMs: Long, attendance: Int): String = when {
    totalMs <= 0L -> "还没有记录"
    attendance >= 80 -> "非常出色"
    attendance >= 60 -> "稳定推进"
    attendance >= 40 -> "保持节奏"
    else -> "先把节奏找回来"
}

private fun heatDuration(ms: Long): String = when {
    ms <= 0L -> "—"
    ms < 60_000L -> "<1m"
    ms < 3_600_000L -> "${ms / 60_000L}m"
    else -> String.format(Locale.ROOT, "%.1fh", ms / 3_600_000.0)
}

internal fun formatDuration(ms: Long): String = com.yl.focus.core.DurationFormatter.formatDurationHuman(ms)
