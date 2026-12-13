package com.yl.focus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.TimerMode
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.components.AppTopBar
import com.yl.focus.ui.components.hasColoredTopBar
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout
import com.yl.focus.ui.theme.LocalReduceMotion
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TimerScreen(
    state: FocusUiState,
    onMinimize: () -> Unit,
    onTogglePause: () -> Unit,
    onFinish: () -> Unit,
    onAbandon: () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val foldable = LocalFoldableLayout.current
    val running = state.running
    val subject = state.planner.subjects.firstOrNull { it.id == running?.subjectId }
    val subjectColor = parseHexColor(subject?.color.orEmpty()) ?: colors.primary
    val isPomodoro = running?.mode == TimerMode.POMODORO
    val isPaused = running?.isPaused == true
    val coloredBar = style.hasColoredTopBar()

    var zenMode by rememberSaveable { mutableStateOf(false) }
    var showAbandonDialog by rememberSaveable { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }

    val clockText = if (isPomodoro) {
        DurationFormatter.formatCountdownClock(state.remainingMs)
    } else {
        DurationFormatter.formatTimerClock(state.elapsedMs)
    }
    val modeStatusText = when {
        isPaused -> "已暂停"
        isPomodoro -> "番茄钟 · ${((running?.targetDurationMs ?: 0L) / 60_000L).coerceAtLeast(1)} 分钟"
        else -> "正向计时"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interaction,
                indication = null,
            ) { if (zenMode) zenMode = false },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            AnimatedVisibility(visible = !zenMode, enter = fadeIn(), exit = fadeOut()) {
                AppTopBar(
                    title = subject?.name ?: running?.subjectName.orEmpty().ifBlank { "专注中" },
                    subtitle = modeStatusText,
                    navigationIcon = {
                        IconButton(onClick = onMinimize) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "收起至后台",
                                tint = if (coloredBar) colors.onPrimary else colors.textSecondary,
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { zenMode = true }) {
                            Icon(
                                imageVector = Icons.Outlined.VisibilityOff,
                                contentDescription = "极简沉浸",
                                tint = if (coloredBar) colors.onPrimary else colors.textSecondary,
                            )
                        }
                    },
                )
            }
            if (zenMode) {
                Box(modifier = Modifier.statusBarsPadding())
            }

            val dialContent: @Composable (Modifier) -> Unit = { containerModifier ->
                Column(
                    modifier = containerModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (zenMode) {
                        Row(
                            modifier = Modifier.padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(subjectColor),
                            )
                            Text(
                                text = subject?.name ?: running?.subjectName.orEmpty().ifBlank { "专注中" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.textSecondary,
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val dialSize = minOf(
                            maxWidth * 0.78f,
                            maxHeight * 0.88f,
                            296.dp,
                        ).coerceAtLeast(200.dp)

                        val dialPlatterModifier = when (style) {
                            // Material 1 tactile physical circular paper dial platter
                            AppStyle.MATERIAL_1 -> Modifier
                                .shadow(
                                    elevation = 6.dp,
                                    shape = CircleShape,
                                    ambientColor = Color.Black.copy(alpha = 0.24f),
                                    spotColor = Color.Black.copy(alpha = 0.40f),
                                    clip = false,
                                )
                                .clip(CircleShape)
                                .background(colors.surface)
                            AppStyle.MATERIAL_2 -> Modifier
                                .clip(CircleShape)
                                .background(colors.surface)
                                .border(1.dp, colors.outline, CircleShape)
                            AppStyle.MATERIAL_3 -> Modifier
                                .clip(CircleShape)
                                .background(colors.surfaceContainerLow)
                            AppStyle.MATERIAL_3_EXPRESSIVE -> Modifier
                                .clip(CircleShape)
                                .background(colors.primaryContainer.copy(alpha = 0.48f))
                        }

                        Box(
                            modifier = Modifier
                                .size(dialSize)
                                .then(dialPlatterModifier)
                                .padding(if (style == AppStyle.MATERIAL_1) 10.dp else 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val radius = size.minDimension / 2f
                                val tickOuter = radius - 2.dp.toPx()
                                val majorTickInner = tickOuter - 10.dp.toPx()
                                val minorTickInner = tickOuter - 5.dp.toPx()
                                val cap = if (style == AppStyle.MATERIAL_1) StrokeCap.Butt else StrokeCap.Round

                                repeat(60) { index ->
                                    val major = index % 5 == 0
                                    val angle = Math.toRadians((index * 6.0) - 90.0)
                                    val startRadius = if (major) majorTickInner else minorTickInner
                                    val start = Offset(
                                        x = center.x + (cos(angle) * startRadius).toFloat(),
                                        y = center.y + (sin(angle) * startRadius).toFloat(),
                                    )
                                    val end = Offset(
                                        x = center.x + (cos(angle) * tickOuter).toFloat(),
                                        y = center.y + (sin(angle) * tickOuter).toFloat(),
                                    )
                                    drawLine(
                                        color = colors.outline.copy(alpha = if (major) 0.75f else 0.35f),
                                        start = start,
                                        end = end,
                                        strokeWidth = if (major) 1.6.dp.toPx() else 1.dp.toPx(),
                                        cap = cap,
                                    )
                                }

                                val arcRadius = radius - 20.dp.toPx()
                                val stroke = when (style) {
                                    AppStyle.MATERIAL_1 -> 6.dp.toPx()
                                    AppStyle.MATERIAL_2 -> 7.dp.toPx()
                                    AppStyle.MATERIAL_3 -> 9.dp.toPx()
                                    AppStyle.MATERIAL_3_EXPRESSIVE -> 13.dp.toPx()
                                }
                                val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
                                val arcSize = Size(arcRadius * 2f, arcRadius * 2f)
                                val activeArcColor = if (style == AppStyle.MATERIAL_1) colors.accent else subjectColor

                                drawArc(
                                    color = colors.outline.copy(alpha = 0.32f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = cap),
                                )

                                val sweep = 360f * state.timerProgress.coerceIn(0f, 1f)
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = activeArcColor,
                                        startAngle = -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = arcTopLeft,
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = cap),
                                    )
                                    if (style != AppStyle.MATERIAL_1) {
                                        val endAngle = Math.toRadians((sweep - 90f).toDouble())
                                        val tip = Offset(
                                            x = center.x + (cos(endAngle) * arcRadius).toFloat(),
                                            y = center.y + (sin(endAngle) * arcRadius).toFloat(),
                                        )
                                        drawCircle(color = activeArcColor, radius = stroke / 2f, center = tip)
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = when {
                                        isPaused -> "已暂停"
                                        isPomodoro -> "剩余时间"
                                        else -> "专注时长"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textSecondary,
                                )
                                Text(
                                    text = clockText,
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) {
                                            FontWeight.ExtraBold
                                        } else {
                                            FontWeight.Medium
                                        },
                                        fontSize = if (clockText.length > 5) 36.sp else 44.sp,
                                        letterSpacing = 1.sp,
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    textAlign = TextAlign.Center,
                                )
                                AnimatedVisibility(visible = !zenMode) {
                                    Text(
                                        text = if (isPomodoro) {
                                            "已专注 ${DurationFormatter.formatTimerClock(state.elapsedMs)}"
                                        } else {
                                            "保持心流"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val controlsContent: @Composable (Modifier) -> Unit = { containerModifier ->
                val primaryFabColor = if (style == AppStyle.MATERIAL_1) colors.accent else subjectColor
                Column(
                    modifier = containerModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ControlButton(
                            icon = Icons.Rounded.Close,
                            label = "放弃",
                            tint = colors.textSecondary,
                            background = colors.surface,
                            borderColor = colors.outline,
                            isPrimary = false,
                            onClick = {
                                if (state.elapsedMs >= 10_000L) showAbandonDialog = true else onAbandon()
                            },
                        )
                        ControlButton(
                            icon = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            label = if (isPaused) "继续" else "暂停",
                            tint = primaryFabColor.contrastingContentColor(),
                            background = primaryFabColor,
                            borderColor = primaryFabColor,
                            size = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) 76.dp else 72.dp,
                            iconSize = 34.dp,
                            isPrimary = true,
                            onClick = onTogglePause,
                        )
                        ControlButton(
                            icon = Icons.Rounded.Check,
                            label = "结算",
                            tint = colors.primary,
                            background = colors.surface,
                            borderColor = colors.primary.copy(alpha = 0.4f),
                            isPrimary = false,
                            onClick = onFinish,
                        )
                    }
                    Text(
                        text = "收起页面或锁屏不会中断计时，支持通知栏与灵动岛实时展示",
                        modifier = Modifier.padding(horizontal = 24.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (foldable.supportsSideBySidePanes && !zenMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    dialContent(Modifier.weight(1f))
                    controlsContent(Modifier.weight(1f))
                }
            } else {
                dialContent(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
                AnimatedVisibility(visible = !zenMode, enter = fadeIn(), exit = fadeOut()) {
                    controlsContent(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 28.dp),
                    )
                }
            }
        }
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = { showAbandonDialog = false },
            containerColor = colors.surface,
            title = { Text("放弃本次专注？", style = MaterialTheme.typography.titleMedium) },
            text = { Text("已计时的片段将不会被保存。", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        onAbandon()
                    },
                ) {
                    Text("放弃", color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonDialog = false }) { Text("继续专注") }
            },
        )
    }
}

@Composable
private fun ControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    background: Color,
    borderColor: Color,
    size: androidx.compose.ui.unit.Dp = 52.dp,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val reduceMotion = LocalReduceMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val expressiveCorner by animateDpAsState(
        targetValue = if (style == AppStyle.MATERIAL_3_EXPRESSIVE && pressed && !reduceMotion) {
            size / 2
        } else {
            if (isPrimary) 24.dp else 18.dp
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "timerBtnCorner",
    )
    val buttonShape = when (style) {
        AppStyle.MATERIAL_1, AppStyle.MATERIAL_2 -> CircleShape
        AppStyle.MATERIAL_3 -> if (isPrimary) RoundedCornerShape(20.dp) else CircleShape
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(expressiveCorner)
    }
    val elevation by animateDpAsState(
        targetValue = when (style) {
            AppStyle.MATERIAL_1 -> when {
                isPrimary && pressed -> 12.dp
                isPrimary -> 6.dp
                pressed -> 6.dp
                else -> 3.dp
            }
            AppStyle.MATERIAL_2 -> if (isPrimary) 4.dp else 0.dp
            AppStyle.MATERIAL_3 -> 0.dp
            AppStyle.MATERIAL_3_EXPRESSIVE -> if (isPrimary) 4.dp else 0.dp
        },
        animationSpec = if (reduceMotion) tween(0) else tween(110),
        label = "timerBtnElev",
    )
    val showBorder = style == AppStyle.MATERIAL_2 && !isPrimary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .then(
                    if (elevation > 0.dp) {
                        Modifier.shadow(
                            elevation = elevation,
                            shape = buttonShape,
                            ambientColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.28f else 0.14f),
                            spotColor = Color.Black.copy(alpha = if (style == AppStyle.MATERIAL_1) 0.44f else 0.22f),
                            clip = false,
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(buttonShape)
                .background(background)
                .then(if (showBorder) Modifier.border(1.dp, borderColor, buttonShape) else Modifier)
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = tint),
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(iconSize),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}
