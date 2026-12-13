package com.yl.focus.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.LevelQuotes
import com.yl.focus.core.SubjectStat
import com.yl.focus.core.TimerMode
import com.yl.focus.data.settings.TimerPrefs
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.components.AppButton
import com.yl.focus.ui.components.AppCard
import com.yl.focus.ui.components.AppProgressBar
import com.yl.focus.ui.components.AppTopBar
import com.yl.focus.ui.components.FoldableSplitContainer
import com.yl.focus.ui.components.MaterialFab
import com.yl.focus.ui.components.hasColoredTopBar
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HomeDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)

@Composable
fun FocusHomeScreen(
    state: FocusUiState,
    onSelectMode: (TimerMode) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onUpdateHomeDisplay: (Boolean?, Boolean?) -> Unit,
    onUpdateIslandPrefs: (Boolean?, Boolean?) -> Unit,
    onStartSubject: (String) -> Unit,
    onOpenRunningTimer: () -> Unit,
    onTogglePause: () -> Unit = {},
    onFinish: () -> Unit = {},
    sidebarExpanded: Boolean = true,
    onDismissOverlaySidebar: () -> Unit = {},
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val foldable = LocalFoldableLayout.current
    val context = LocalContext.current
    val stats = state.stats
    val level = stats?.level ?: 1
    val progress = stats?.levelProgress?.progress?.toFloat() ?: 0f
    val subjects: List<SubjectStat> = stats?.subjectStats
        ?: state.planner.subjects.map {
            SubjectStat(
                subjectId = it.id,
                name = it.name,
                color = it.color,
                rawMs = 0L,
                rawHours = 0.0,
                targetHours = it.targetHours,
                effectiveHours = 0.0,
                targetPercent = 0.0,
                todayMs = 0L,
            )
        }

    var showTimerDrawer by rememberSaveable { mutableStateOf(false) }

    val requestOverlay: () -> Unit = {
        runCatching {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "刻光",
                subtitle = LocalDate.now().format(HomeDateFormatter),
                actions = {
                    if (!foldable.useFoldableLayout) {
                        TimerModeCapsule(
                            mode = state.timerPrefs.mode,
                            minutes = state.timerPrefs.pomodoroMinutes,
                            expanded = showTimerDrawer,
                            onColoredBar = style.hasColoredTopBar(),
                            onClick = { showTimerDrawer = !showTimerDrawer },
                        )
                    } else {
                        PillBadge(
                            text = if (state.timerPrefs.mode == TimerMode.POMODORO) {
                                "番茄 ${state.timerPrefs.pomodoroMinutes} 分"
                            } else {
                                "正计时"
                            },
                            containerColor = if (style.hasColoredTopBar()) {
                                colors.onPrimary.copy(alpha = 0.20f)
                            } else {
                                colors.primaryContainer
                            },
                            contentColor = if (style.hasColoredTopBar()) colors.onPrimary else colors.onPrimaryContainer,
                        )
                    }
                },
            )

            if (foldable.useFoldableLayout) {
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
                            if (state.loading) {
                                item(key = "loading") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(dimens.spacingLarge),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CenteredMessage("正在整理你的专注记录…")
                                    }
                                }
                            }

                            item(key = "subjects-header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "专注科目",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = colors.textSecondary,
                                    )
                                    Text(
                                        text = if (state.timerPrefs.showSubjectProgress) "隐藏进度" else "显示进度",
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(if (style == AppStyle.MATERIAL_1) 2.dp else 999.dp))
                                            .clickable { onUpdateHomeDisplay(null, !state.timerPrefs.showSubjectProgress) }
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primary,
                                    )
                                }
                            }

                            items(subjects.size, key = { subjects[it].subjectId }) { index ->
                                val subject = subjects[index]
                                val running = state.running?.subjectId == subject.subjectId
                                SubjectCard(
                                    subject = subject,
                                    showProgress = state.timerPrefs.showSubjectProgress,
                                    isRunning = running,
                                    onClick = {
                                        if (running || state.running != null) onOpenRunningTimer() else onStartSubject(subject.subjectId)
                                    },
                                )
                            }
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
                            if (state.running != null) {
                                item(key = "live-timer-panel") {
                                    InlineRunningTimerPanel(
                                        state = state,
                                        onTogglePause = onTogglePause,
                                        onFinish = onFinish,
                                        onOpenFullScreen = onOpenRunningTimer,
                                    )
                                }
                            }
                            item(key = "overview-side") {
                                OverviewCard(
                                    level = level,
                                    progress = progress,
                                    expanded = true,
                                    state = state,
                                    onToggle = { onUpdateHomeDisplay(!state.timerPrefs.showHomeOverviewDetail, null) },
                                )
                            }
                            item(key = "timer-config-side") {
                                TimerConfigDrawer(
                                    state = state,
                                    onSelectMode = onSelectMode,
                                    onSelectMinutes = onSelectMinutes,
                                    onUpdateIslandPrefs = onUpdateIslandPrefs,
                                    onRequestOverlayPermission = requestOverlay,
                                    onCollapse = onDismissOverlaySidebar,
                                )
                            }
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
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
                ) {
                    item(key = "timer-drawer") {
                        AnimatedVisibility(visible = showTimerDrawer) {
                            TimerConfigDrawer(
                                state = state,
                                onSelectMode = onSelectMode,
                                onSelectMinutes = onSelectMinutes,
                                onUpdateIslandPrefs = onUpdateIslandPrefs,
                                onRequestOverlayPermission = requestOverlay,
                                onCollapse = { showTimerDrawer = false },
                            )
                        }
                    }

                    item(key = "overview") {
                        OverviewCard(
                            level = level,
                            progress = progress,
                            expanded = state.timerPrefs.showHomeOverviewDetail,
                            state = state,
                            onToggle = { onUpdateHomeDisplay(!state.timerPrefs.showHomeOverviewDetail, null) },
                        )
                    }

                    if (state.loading) {
                        item(key = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimens.spacingLarge),
                                contentAlignment = Alignment.Center,
                            ) {
                                CenteredMessage("正在整理你的专注记录…")
                            }
                        }
                    }

                    item(key = "subjects-header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "专注科目",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = colors.textSecondary,
                            )
                            Text(
                                text = if (state.timerPrefs.showSubjectProgress) "隐藏进度" else "显示进度",
                                modifier = Modifier
                                    .clip(RoundedCornerShape(if (style == AppStyle.MATERIAL_1) 2.dp else 999.dp))
                                    .clickable { onUpdateHomeDisplay(null, !state.timerPrefs.showSubjectProgress) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                        }
                    }

                    items(subjects.size, key = { subjects[it].subjectId }) { index ->
                        val subject = subjects[index]
                        val running = state.running?.subjectId == subject.subjectId
                        SubjectCard(
                            subject = subject,
                            showProgress = state.timerPrefs.showSubjectProgress,
                            isRunning = running,
                            onClick = {
                                if (running || state.running != null) onOpenRunningTimer() else onStartSubject(subject.subjectId)
                            },
                        )
                    }
                }
            }
        }

        val quickSubjectId = subjects.firstOrNull()?.subjectId
        if (!foldable.useFoldableLayout && (state.running != null || quickSubjectId != null)) {
            MaterialFab(
                icon = if (state.running != null) Icons.Rounded.Timer else Icons.Rounded.PlayArrow,
                label = if (state.running != null) "返回计时" else "开始专注",
                onClick = {
                    if (state.running != null) {
                        onOpenRunningTimer()
                    } else if (quickSubjectId != null) {
                        onStartSubject(quickSubjectId)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp),
            )
        }
    }
}

@Composable
private fun InlineRunningTimerPanel(
    state: FocusUiState,
    onTogglePause: () -> Unit,
    onFinish: () -> Unit,
    onOpenFullScreen: () -> Unit,
) {
    val running = state.running ?: return
    val colors = LocalAppColors.current
    val subject = state.planner.subjects.firstOrNull { it.id == running.subjectId }
    val subjectColor = parseHexColor(subject?.color.orEmpty()) ?: colors.primary
    val clockText = if (running.mode == TimerMode.POMODORO) {
        DurationFormatter.formatCountdownClock(state.remainingMs)
    } else {
        DurationFormatter.formatTimerClock(state.elapsedMs)
    }

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = true,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (running.isPaused) colors.textSecondary else subjectColor),
                )
                Text(
                    text = subject?.name ?: running.subjectName.ifBlank { "专注中" },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = onOpenFullScreen, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "全屏表盘",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = clockText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                ),
                color = colors.textPrimary,
            )
            AppProgressBar(
                progress = { state.timerProgress },
                colors = colors.copy(primary = subjectColor, accent = subjectColor),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppButton(
                    onClick = onTogglePause,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (running.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(if (running.isPaused) "继续" else "暂停", style = MaterialTheme.typography.labelLarge)
                }
                AppButton(
                    onClick = onFinish,
                    modifier = Modifier.weight(1f),
                    tonal = true,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("结算", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TimerModeCapsule(
    mode: TimerMode,
    minutes: Int,
    expanded: Boolean,
    onColoredBar: Boolean,
    onClick: () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val shape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(4.dp)
        AppStyle.MATERIAL_3, AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(999.dp)
    }
    val container = when {
        onColoredBar -> colors.onPrimary.copy(alpha = 0.18f)
        style == AppStyle.MATERIAL_3_EXPRESSIVE -> colors.primaryContainer
        else -> colors.surfaceElevated
    }
    val contentTint = when {
        onColoredBar -> colors.onPrimary
        style == AppStyle.MATERIAL_3_EXPRESSIVE -> colors.onPrimaryContainer
        else -> colors.textPrimary
    }
    Row(
        modifier = Modifier
            .clip(shape)
            .background(container)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    when {
                        onColoredBar && colors.accent != colors.primary -> colors.accent
                        onColoredBar -> colors.onPrimary
                        else -> colors.primary
                    },
                ),
        )
        Text(
            text = if (mode == TimerMode.POMODORO) "番茄 $minutes 分" else "正计时",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = contentTint,
            maxLines = 1,
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起计时设置" else "展开计时设置",
            tint = contentTint.copy(alpha = 0.82f),
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun TimerConfigDrawer(
    state: FocusUiState,
    onSelectMode: (TimerMode) -> Unit,
    onSelectMinutes: (Int) -> Unit,
    onUpdateIslandPrefs: (Boolean?, Boolean?) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onCollapse: () -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val context = LocalContext.current
    var showCustomMinutes by rememberSaveable { mutableStateOf(false) }
    var customText by rememberSaveable { mutableStateOf("") }
    val hasOverlay = Settings.canDrawOverlays(context)

    AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "计时方式",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Text(
                    text = "收起",
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onCollapse)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ModePill(
                    label = "番茄倒计时",
                    selected = state.timerPrefs.mode == TimerMode.POMODORO,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectMode(TimerMode.POMODORO) },
                )
                ModePill(
                    label = "正向计时",
                    selected = state.timerPrefs.mode == TimerMode.STOPWATCH,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectMode(TimerMode.STOPWATCH) },
                )
            }

            if (state.timerPrefs.mode == TimerMode.POMODORO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TimerPrefs.PRESET_MINUTES.forEach { preset ->
                        val selected = state.timerPrefs.pomodoroMinutes == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) colors.accent.copy(alpha = 0.14f) else colors.surfaceElevated,
                                )
                                .clickable { onSelectMinutes(preset) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$preset",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) colors.accent else colors.textSecondary,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepChip(text = "-5 分") {
                        onSelectMinutes(
                            (state.timerPrefs.pomodoroMinutes - 5)
                                .coerceAtLeast(TimerPrefs.MIN_POMODORO_MINUTES),
                        )
                    }
                    Text(
                        text = "${state.timerPrefs.pomodoroMinutes} 分钟 · 自定义",
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                customText = state.timerPrefs.pomodoroMinutes.toString()
                                showCustomMinutes = true
                            }
                            .padding(vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    StepChip(text = "+5 分") {
                        onSelectMinutes(
                            (state.timerPrefs.pomodoroMinutes + 5)
                                .coerceAtMost(TimerPrefs.MAX_POMODORO_MINUTES),
                        )
                    }
                }
            } else {
                Text(
                    text = "不设倒计时上限，按实际专注片段精确累计经验，随时可暂停或结算。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        if (!state.timerPrefs.enableFloatingCapsule) {
                            if (!hasOverlay) onRequestOverlayPermission()
                            onUpdateIslandPrefs(null, true)
                        } else {
                            onUpdateIslandPrefs(null, false)
                        }
                    }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "顶部灵动胶囊悬浮窗",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = when {
                            state.timerPrefs.enableFloatingCapsule && hasOverlay -> "已开启 · 屏幕顶部实时显示"
                            state.timerPrefs.enableFloatingCapsule -> "等待悬浮窗权限授权"
                            else -> "突破厂商白名单限制的通用上岛方案"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }
                PillBadge(
                    text = if (state.timerPrefs.enableFloatingCapsule) "已开启" else "未开启",
                    containerColor = if (state.timerPrefs.enableFloatingCapsule) {
                        colors.accent.copy(alpha = 0.14f)
                    } else {
                        colors.surfaceElevated
                    },
                    contentColor = if (state.timerPrefs.enableFloatingCapsule) colors.accent else colors.textSecondary,
                )
            }
        }
    }

    if (showCustomMinutes) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCustomMinutes = false },
            containerColor = colors.surface,
            title = { Text("自定义番茄时长", style = MaterialTheme.typography.titleMedium) },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = customText,
                    onValueChange = { customText = it.filter { ch -> ch.isDigit() }.take(3) },
                    singleLine = true,
                    label = { Text("分钟（${TimerPrefs.MIN_POMODORO_MINUTES}-${TimerPrefs.MAX_POMODORO_MINUTES}）") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        val parsed = customText.toIntOrNull()
                        if (parsed != null) {
                            onSelectMinutes(
                                parsed.coerceIn(
                                    TimerPrefs.MIN_POMODORO_MINUTES,
                                    TimerPrefs.MAX_POMODORO_MINUTES,
                                ),
                            )
                        }
                        showCustomMinutes = false
                    },
                ) { Text("确定") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showCustomMinutes = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.accent else colors.surfaceElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.onAccent else colors.textSecondary,
        )
    }
}

@Composable
private fun StepChip(text: String, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary,
        )
    }
}

@Composable
private fun OverviewCard(
    level: Int,
    progress: Float,
    expanded: Boolean,
    state: FocusUiState,
    onToggle: () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val stats = state.stats
    val todayText = DurationFormatter.formatTodayDuration(stats?.todayMs ?: 0L).ifBlank { "0 分钟" }
    val expressiveHero = style == AppStyle.MATERIAL_3_EXPRESSIVE
    val titleColor = if (expressiveHero) colors.onPrimaryContainer else colors.textPrimary
    val secondaryColor = if (expressiveHero) colors.onPrimaryContainer.copy(alpha = 0.78f) else colors.textSecondary

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        elevated = expressiveHero,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        onClick = onToggle,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "今日专注",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                    )
                    Text(
                        text = todayText,
                        style = if (expressiveHero) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = if (expressiveHero) FontWeight.ExtraBold else FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                    )
                }
                PillBadge(
                    text = "Lv.$level",
                    containerColor = when (style) {
                        AppStyle.MATERIAL_1 -> colors.primary.copy(alpha = 0.12f)
                        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.accent
                        else -> colors.primaryContainer
                    },
                    contentColor = when (style) {
                        AppStyle.MATERIAL_1 -> colors.primary
                        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.onAccent
                        else -> colors.onPrimaryContainer
                    },
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起等级详情" else "展开等级详情",
                    tint = secondaryColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            AppProgressBar(progress = { progress }, height = 4.dp)
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (style == AppStyle.MATERIAL_1) {
                        HorizontalDivider(thickness = 1.dp, color = colors.divider)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "目标 Lv.${state.planner.quoteLevel}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryColor,
                        )
                        Text(
                            text = stats?.levelProgress?.let {
                                "距下一级还需 ${DurationFormatter.formatHoursPrecise(it.remainingHours)}"
                            } ?: "—",
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryColor,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "今日有效经验 ${DurationFormatter.formatHoursPrecise(stats?.todayEffectiveHours ?: 0.0)}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryColor,
                        )
                        Text(
                            text = "连续 ${stats?.streakDays ?: 0} 天",
                            style = MaterialTheme.typography.labelSmall,
                            color = secondaryColor,
                        )
                    }
                    Text(
                        text = LevelQuotes.forLevel(level, state.planner.quoteLevel),
                        style = MaterialTheme.typography.bodyMedium,
                        color = titleColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectStat,
    showProgress: Boolean,
    isRunning: Boolean,
    onClick: () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val subjectColor = parseHexColor(subject.color) ?: colors.primary

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val avatarShape = when (style) {
                    AppStyle.MATERIAL_1 -> CircleShape
                    AppStyle.MATERIAL_2 -> CircleShape
                    AppStyle.MATERIAL_3 -> RoundedCornerShape(12.dp)
                    AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(16.dp)
                }
                val solidAvatar = style == AppStyle.MATERIAL_1 || style == AppStyle.MATERIAL_3_EXPRESSIVE
                Box(
                    modifier = Modifier
                        .size(if (style == AppStyle.MATERIAL_3_EXPRESSIVE) 44.dp else 40.dp)
                        .clip(avatarShape)
                        .background(if (solidAvatar) subjectColor else subjectColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = subject.name.take(1),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (solidAvatar) subjectColor.contrastingContentColor() else subjectColor,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) FontWeight.Bold else FontWeight.SemiBold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val todayText = DurationFormatter.formatTodayDuration(subject.todayMs)
                    if (todayText.isNotBlank()) {
                        Text(
                            text = "今日 $todayText",
                            style = MaterialTheme.typography.labelSmall,
                            color = subjectColor,
                        )
                    }
                }
                if (isRunning) {
                    PillBadge(
                        text = "进行中",
                        containerColor = subjectColor.copy(alpha = 0.16f),
                        contentColor = subjectColor,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (style == AppStyle.MATERIAL_1) Color.Transparent else subjectColor.copy(alpha = 0.12f),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "开始 ${subject.name}",
                            tint = subjectColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
            AnimatedVisibility(visible = showProgress) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (style == AppStyle.MATERIAL_1) {
                        HorizontalDivider(thickness = 1.dp, color = colors.divider)
                    }
                    AppProgressBar(
                        progress = { subject.targetPercent.toFloat() },
                        height = 5.dp,
                        colors = colors.copy(primary = subjectColor, accent = subjectColor),
                    )
                    Text(
                        text = "累计 ${DurationFormatter.formatHoursPrecise(subject.rawHours)} / " +
                            "${formatDecimal(subject.targetHours)} h · ${formatPercent(subject.targetPercent)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
