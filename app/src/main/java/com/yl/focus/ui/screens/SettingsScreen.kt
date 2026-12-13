package com.yl.focus.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yl.focus.core.PlannerConfig
import com.yl.focus.core.PlannerDefaults
import com.yl.focus.core.SubjectConfig
import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.components.AppButton
import com.yl.focus.ui.components.AppCard
import com.yl.focus.ui.components.AppTopBar
import com.yl.focus.ui.components.FoldableSplitContainer
import com.yl.focus.ui.components.ThemePreview
import com.yl.focus.ui.components.chineseSubtitle
import com.yl.focus.ui.components.chineseTitle
import com.yl.focus.ui.components.eraBadge
import com.yl.focus.ui.components.hasColoredTopBar
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.AppearanceSettings
import com.yl.focus.ui.theme.ColorPreset
import com.yl.focus.ui.theme.LayoutMode
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout
import com.yl.focus.ui.theme.ThemeMode
import com.yl.focus.ui.theme.paletteFor
import com.yl.focus.ui.toUiSettings
import java.time.LocalDate
import java.util.Locale
import java.util.UUID

@Composable
fun SettingsScreen(
    state: FocusUiState,
    onBack: () -> Unit,
    onSaveAppearance: (AppearanceSettings) -> Unit,
    onSavePlanner: (PlannerConfig) -> Unit,
    onUpdateHomeDisplay: (Boolean?, Boolean?) -> Unit,
    onUpdateIslandPrefs: (Boolean?, Boolean?) -> Unit,
    onResetSubjects: () -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    sidebarExpanded: Boolean = true,
    onDismissOverlaySidebar: () -> Unit = {},
) {
    val style = LocalAppStyle.current
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    val foldable = LocalFoldableLayout.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coloredBar = style.hasColoredTopBar()

    var appearance by remember(state.appearance) { mutableStateOf(state.appearance.toUiSettings()) }
    var customAccent by remember(state.appearance.accentHex) {
        mutableStateOf(state.appearance.accentHex)
    }
    var showAdvancedAppearance by rememberSaveable { mutableStateOf(false) }
    var showPlanSection by rememberSaveable { mutableStateOf(false) }
    var showAdvancedCurve by rememberSaveable { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<SubjectConfig?>(null) }
    var showResetSubjectsDialog by rememberSaveable { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasOverlayPermission = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val overlayLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        hasOverlayPermission = Settings.canDrawOverlays(context)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            onExport(uri)
            statusMessage = "已选择备份位置，正在导出"
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            onImport(uri)
            statusMessage = "已选择备份文件，正在导入"
        }
    }

    val foldableLayoutCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "折叠屏与布局样式",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    PillBadge(
                        text = if (foldable.useFoldableLayout) "双栏右侧栏" else "普通单栏",
                    )
                }
                Text(
                    text = foldable.statusSummary(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LayoutMode.entries.forEach { mode ->
                        SelectablePill(
                            label = mode.displayName(),
                            selected = appearance.layoutMode == mode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val updated = appearance.copy(layoutMode = mode)
                                appearance = updated
                                onSaveAppearance(updated)
                            },
                        )
                    }
                }
                Text(
                    text = when (appearance.layoutMode) {
                        LayoutMode.AUTO -> "自动识别：检测到折叠屏内屏展开（≥580dp）自动切换左右双栏 + 右侧展开侧边栏；合盖外屏自动回退普通单栏。"
                        LayoutMode.FOLDABLE -> "已强制启用折叠屏双栏样式：最右侧常驻导航栏，点击右上角「侧栏 / 收起」可随时展开或收起右侧辅助面板。"
                        LayoutMode.STANDARD -> "已强制启用普通单栏样式：无论内屏展开或外屏合盖，均保持经典单栏与底部导航栏。"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                )
            }
        }
    }

    val appearanceCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                Text(
                    text = "Material 四代外观",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )

                ThemePreview(
                    settings = appearance,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text(
                    text = "Material 时代（历代经典风格）",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppStyle.entries.chunked(2).forEach { rowStyles ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowStyles.forEach { targetStyle ->
                                StyleChip(
                                    style = targetStyle,
                                    selected = appearance.style == targetStyle,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val updated = appearance.copy(style = targetStyle)
                                        appearance = updated
                                        onSaveAppearance(updated)
                                    },
                                )
                            }
                            if (rowStyles.size == 1) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text(
                    text = "经典配色与系统取色",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ColorPreset.entries.chunked(2).forEach { rowPresets ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowPresets.forEach { preset ->
                                ColorPresetChip(
                                    preset = preset,
                                    selected = appearance.palettePreset == preset && appearance.accentHex == null,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val updated = appearance.copy(
                                            palettePreset = preset,
                                            dynamicColor = preset == ColorPreset.SYSTEM_DYNAMIC,
                                            accentHex = null,
                                        )
                                        appearance = updated
                                        customAccent = ""
                                        onSaveAppearance(updated)
                                    },
                                )
                            }
                            if (rowPresets.size == 1) {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
                if (appearance.palettePreset == ColorPreset.SYSTEM_DYNAMIC && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    Text(
                        text = "当前系统低于 Android 12，系统壁纸取色将自动回退为经典靛蓝方案。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }

                Text(
                    text = "明暗模式",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        SelectablePill(
                            label = mode.displayName(),
                            selected = appearance.mode == mode,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val updated = appearance.copy(mode = mode)
                                appearance = updated
                                onSaveAppearance(updated)
                            },
                        )
                    }
                }

                SettingSwitchRow(
                    title = "首页默认展开等级卡片",
                    description = "关闭时首页仅显示今日专注与等级徽章",
                    checked = state.timerPrefs.showHomeOverviewDetail,
                    onCheckedChange = { onUpdateHomeDisplay(it, null) },
                )
                SettingSwitchRow(
                    title = "首页科目显示目标进度条",
                    description = "关闭后科目卡片保持极简",
                    checked = state.timerPrefs.showSubjectProgress,
                    onCheckedChange = { onUpdateHomeDisplay(null, it) },
                )

                AccordionHeader(
                    title = "高级外观微调",
                    trailing = "自定义色 · 圆角 · 字体 · 动效",
                    expanded = showAdvancedAppearance,
                    onToggle = { showAdvancedAppearance = !showAdvancedAppearance },
                )
                AnimatedVisibility(visible = showAdvancedAppearance) {
                    Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                        Text(
                            text = "自定义主题色（覆盖配色方案）",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ColorPresets.take(8).forEach { hex ->
                                val swatch = parseHexColor(hex) ?: colors.primary
                                val selected = appearance.accentHex?.equals(hex, ignoreCase = true) == true
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .then(
                                            if (selected) {
                                                Modifier.border(2.dp, colors.textPrimary, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .semantics { contentDescription = "主题色 $hex" }
                                        .clickable(role = Role.Button) {
                                            val updated = appearance.copy(accentHex = hex)
                                            appearance = updated
                                            customAccent = hex
                                            onSaveAppearance(updated)
                                        },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = customAccent,
                            onValueChange = { customAccent = it },
                            label = { Text("自定义主题色（#RRGGBB）") },
                            singleLine = true,
                            isError = customAccent.isNotBlank() &&
                                !Regex("^#[0-9a-fA-F]{6}$").matches(customAccent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                enabled = Regex("^#[0-9a-fA-F]{6}$").matches(customAccent),
                                onClick = {
                                    val updated = appearance.copy(accentHex = customAccent)
                                    appearance = updated
                                    onSaveAppearance(updated)
                                },
                            ) {
                                Text("应用自定义颜色")
                            }
                            TextButton(
                                onClick = {
                                    val updated = appearance.copy(accentHex = null)
                                    appearance = updated
                                    customAccent = ""
                                    onSaveAppearance(updated)
                                },
                            ) {
                                Text("恢复预设配色", color = colors.primary)
                            }
                        }

                        ScaleSlider(
                            label = "圆角缩放",
                            value = appearance.cornerScale,
                            range = AppearancePrefs.MIN_CORNER_SCALE..AppearancePrefs.MAX_CORNER_SCALE,
                            onValueChange = { appearance = appearance.copy(cornerScale = it) },
                            onValueChangeFinished = { onSaveAppearance(appearance) },
                        )
                        ScaleSlider(
                            label = "字体缩放",
                            value = appearance.fontScale,
                            range = AppearancePrefs.MIN_FONT_SCALE..AppearancePrefs.MAX_FONT_SCALE,
                            onValueChange = { appearance = appearance.copy(fontScale = it) },
                            onValueChangeFinished = { onSaveAppearance(appearance) },
                        )

                        SettingSwitchRow(
                            title = "减少动效",
                            description = "关闭纸片按压抬升与表现主义弹簧形变",
                            checked = appearance.reduceMotion,
                            onCheckedChange = {
                                val updated = appearance.copy(reduceMotion = it)
                                appearance = updated
                                onSaveAppearance(updated)
                            },
                        )
                        SettingSwitchRow(
                            title = "减少透明",
                            description = "强制纯实色表面，关闭背景装饰光晕",
                            checked = appearance.reduceTransparency,
                            onCheckedChange = {
                                val updated = appearance.copy(reduceTransparency = it)
                                appearance = updated
                                onSaveAppearance(updated)
                            },
                        )
                    }
                }
            }
        }
    }

    val islandCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "灵动岛与悬浮胶囊",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    PillBadge(text = detectVendorLabel())
                }
                Text(
                    text = "把专注计时送上灵动岛、焦点通知与实时活动，锁屏和切到后台都能一眼看见。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )

                SettingSwitchRow(
                    title = "系统灵动岛 / 实时胶囊",
                    description = "适配小米焦点通知、OPPO 流体云、vivo 原子岛、荣耀灵动胶囊与 Android 实时活动",
                    checked = state.timerPrefs.enableSystemIsland,
                    onCheckedChange = { onUpdateIslandPrefs(it, null) },
                )

                SettingSwitchRow(
                    title = "全局顶部灵动胶囊悬浮窗",
                    description = "不依赖厂商白名单，在屏幕顶部居中展示可展开的灵动胶囊",
                    checked = state.timerPrefs.enableFloatingCapsule,
                    onCheckedChange = { enabled ->
                        if (enabled && !hasOverlayPermission) {
                            runCatching {
                                overlayLauncher.launch(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}"),
                                    ),
                                )
                            }
                        }
                        onUpdateIslandPrefs(null, enabled)
                    },
                )

                if (state.timerPrefs.enableFloatingCapsule && !hasOverlayPermission) {
                    TextButton(
                        onClick = {
                            runCatching {
                                overlayLauncher.launch(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}"),
                                    ),
                                )
                            }
                        },
                    ) {
                        Text("去授权悬浮窗权限", color = colors.primary)
                    }
                }
            }
        }
    }

    val subjectsCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "科目管理",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "添加",
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                val nextOrder = (state.planner.subjects.maxOfOrNull { it.order } ?: -1) + 1
                                editingSubject = SubjectConfig(
                                    id = "custom_${UUID.randomUUID()}",
                                    name = "",
                                    targetHours = 100.0,
                                    color = ColorPresets[nextOrder % ColorPresets.size],
                                    order = nextOrder,
                                )
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                }

                state.planner.subjects.sortedBy { it.order }.forEach { subject ->
                    SubjectRow(
                        subject = subject,
                        onClick = { editingSubject = subject },
                    )
                }

                TextButton(onClick = { showResetSubjectsDialog = true }) {
                    Text("恢复默认科目", color = colors.textSecondary)
                }
            }
        }
    }

    val planCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                AccordionHeader(
                    title = "备考目标与曲线",
                    trailing = "${formatDecimal(state.planner.totalTargetHours)} h · ${state.planner.targetDate}",
                    expanded = showPlanSection,
                    onToggle = { showPlanSection = !showPlanSection },
                )
                AnimatedVisibility(visible = showPlanSection) {
                    PlannerEditor(
                        planner = state.planner,
                        showAdvancedCurve = showAdvancedCurve,
                        onToggleAdvancedCurve = { showAdvancedCurve = !showAdvancedCurve },
                        onSave = { config ->
                            onSavePlanner(config)
                            statusMessage = "计划参数已保存"
                        },
                        onError = { statusMessage = it },
                    )
                }
            }
        }
    }

    val backupCard: @Composable () -> Unit = {
        AppCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
                Text(
                    text = "数据备份与迁移",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                Text(
                    text = "使用系统文件选择器，无需存储权限。备份包含计划、外观与全部专注记录。",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppButton(
                        onClick = { exportLauncher.launch("focus-backup-${LocalDate.now()}.json") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("导出备份", style = MaterialTheme.typography.labelLarge)
                    }
                    AppButton(
                        onClick = {
                            importLauncher.launch(
                                arrayOf("application/json", "application/octet-stream", "text/*"),
                            )
                        },
                        modifier = Modifier.weight(1f),
                        tonal = true,
                    ) {
                        Text("导入备份", style = MaterialTheme.typography.labelLarge)
                    }
                }
                statusMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "设置",
            subtitle = "Material 四代演进 · 折叠屏实时适配",
            navigationIcon = if (!foldable.useFoldableLayout) {
                {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回统计",
                            tint = if (coloredBar) colors.onPrimary else colors.textSecondary,
                        )
                    }
                }
            } else {
                null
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
                        item(key = "foldable-layout") { foldableLayoutCard() }
                        item(key = "appearance") { appearanceCard() }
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
                        item(key = "island") { islandCard() }
                        item(key = "subjects") { subjectsCard() }
                        item(key = "plan") { planCard() }
                        item(key = "backup") { backupCard() }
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
                item(key = "foldable-layout") { foldableLayoutCard() }
                item(key = "appearance") { appearanceCard() }
                item(key = "island") { islandCard() }
                item(key = "subjects") { subjectsCard() }
                item(key = "plan") { planCard() }
                item(key = "backup") { backupCard() }
            }
        }
    }

    editingSubject?.let { subject ->
        SubjectEditorDialog(
            subject = subject,
            canDelete = state.planner.subjects.size > 1,
            onDismiss = { editingSubject = null },
            onSave = { updated ->
                val subjects = state.planner.subjects
                    .filterNot { it.id == updated.id } + updated
                onSavePlanner(
                    state.planner.copy(subjects = subjects.sortedBy { it.order }),
                )
                editingSubject = null
                statusMessage = "科目已保存"
            },
            onDelete = {
                val subjects = state.planner.subjects.filterNot { it.id == subject.id }
                if (subjects.isNotEmpty()) {
                    onSavePlanner(state.planner.copy(subjects = subjects))
                }
                editingSubject = null
                statusMessage = "科目已删除"
            },
        )
    }

    if (showResetSubjectsDialog) {
        AlertDialog(
            onDismissRequest = { showResetSubjectsDialog = false },
            containerColor = colors.surface,
            title = { Text("恢复默认科目") },
            text = { Text("恢复四个默认科目；历史专注记录不会被删除，其他计划参数保持不变。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetSubjects()
                        showResetSubjectsDialog = false
                        statusMessage = "已恢复默认科目"
                    },
                ) { Text("恢复", color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showResetSubjectsDialog = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun SubjectEditorDialog(
    subject: SubjectConfig,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (SubjectConfig) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LocalAppColors.current
    var name by remember(subject.id) { mutableStateOf(subject.name) }
    var targetText by remember(subject.id) { mutableStateOf(formatDecimal(subject.targetHours)) }
    var colorHex by remember(subject.id) { mutableStateOf(subject.color) }
    var error by remember(subject.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(if (subject.name.isBlank()) "新建科目" else "编辑科目") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("科目名称") },
                    isError = name.isBlank(),
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("目标时长（小时）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Text(
                    text = "科目颜色",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ColorPresets.take(8).forEach { hex ->
                        val swatch = parseHexColor(hex) ?: colors.accent
                        val selected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .then(
                                    if (selected) Modifier.border(2.dp, colors.textPrimary, CircleShape) else Modifier,
                                )
                                .clickable { colorHex = hex },
                        )
                    }
                }
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.labelSmall, color = colors.danger)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val target = targetText.trim().toDoubleOrNull()
                    when {
                        name.isBlank() -> error = "名称不能为空"
                        target == null || !target.isFinite() || target < 0.0 -> error = "请输入有效的小时数"
                        parseHexColor(colorHex) == null -> error = "颜色格式无效"
                        else -> onSave(
                            subject.copy(
                                name = name.trim(),
                                targetHours = target,
                                color = colorHex,
                            ),
                        )
                    }
                },
            ) { Text("保存", color = colors.accent) }
        },
        dismissButton = {
            Row {
                if (canDelete) {
                    TextButton(onClick = onDelete) { Text("删除", color = colors.danger) }
                }
                TextButton(onClick = onDismiss) { Text("取消") }
            }
        },
    )
}

@Composable
private fun PlannerEditor(
    planner: PlannerConfig,
    showAdvancedCurve: Boolean,
    onToggleAdvancedCurve: () -> Unit,
    onSave: (PlannerConfig) -> Unit,
    onError: (String) -> Unit,
) {
    val colors = LocalAppColors.current
    var totalText by remember(planner.totalTargetHours) {
        mutableStateOf(formatDecimal(planner.totalTargetHours))
    }
    var dateText by remember(planner.targetDateEpochDay) { mutableStateOf(planner.targetDate.toString()) }
    var exponentText by remember(planner.levelCurveExponent) { mutableStateOf(planner.levelCurveExponent.toString()) }
    var rateText by remember(planner.overTargetRate) { mutableStateOf(planner.overTargetRate.toString()) }
    var quoteLevelText by remember(planner.quoteLevel) { mutableStateOf(planner.quoteLevel.toString()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = totalText,
            onValueChange = { totalText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("有效经验总目标（小时）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        OutlinedTextField(
            value = dateText,
            onValueChange = { dateText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("目标日期（YYYY-MM-DD）") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
        )
        AccordionHeader(
            title = "高级曲线参数",
            trailing = "指数 · 超额率 · 满级",
            expanded = showAdvancedCurve,
            onToggle = onToggleAdvancedCurve,
        )
        AnimatedVisibility(visible = showAdvancedCurve) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = exponentText,
                    onValueChange = { exponentText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("等级曲线指数（大于 0）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("超额经验率（0 到 1）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    value = quoteLevelText,
                    onValueChange = { quoteLevelText = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("满级等级（大于等于 1）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        }
        AppButton(
            onClick = {
                val total = totalText.trim().toDoubleOrNull()
                val exponent = exponentText.trim().toDoubleOrNull()
                val rate = rateText.trim().toDoubleOrNull()
                val quoteLevel = quoteLevelText.trim().toIntOrNull()
                val date = runCatching { LocalDate.parse(dateText.trim()) }.getOrNull()
                when {
                    total == null || !total.isFinite() || total <= 0.0 -> onError("总目标需大于 0")
                    date == null -> onError("日期格式应为 YYYY-MM-DD")
                    exponent == null || !exponent.isFinite() || exponent <= 0.0 -> onError("曲线指数需大于 0")
                    rate == null || !rate.isFinite() || rate !in 0.0..1.0 -> onError("超额经验率需在 0 到 1 之间")
                    quoteLevel == null || quoteLevel < 1 -> onError("满级等级需大于等于 1")
                    else -> onSave(
                        planner.copy(
                            totalTargetHours = total,
                            targetDateEpochDay = date.toEpochDay(),
                            levelCurveExponent = exponent,
                            overTargetRate = rate,
                            quoteLevel = quoteLevel,
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("保存计划参数", style = MaterialTheme.typography.labelLarge)
        }
        Text(
            text = "提示：指数越大，低等级升级越快；超过满级后按最后一级步长继续累计。",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun SubjectRow(subject: SubjectConfig, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    val subjectColor = parseHexColor(subject.color) ?: colors.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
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
            text = "目标 ${formatDecimal(subject.targetHours)} h",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
        )
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "编辑 ${subject.name}",
            tint = colors.textSecondary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun AccordionHeader(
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
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
        )
        Text(
            text = trailing,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "收起" else "展开",
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val activeStyle = LocalAppStyle.current
    val colors = LocalAppColors.current
    val shape = when (activeStyle) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(4.dp)
        AppStyle.MATERIAL_3, AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(999.dp)
    }
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(if (selected) colors.primary else colors.surfaceElevated)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.onPrimary else colors.textSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun StyleChip(
    style: AppStyle,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val activeStyle = LocalAppStyle.current
    val colors = LocalAppColors.current
    val chipShape = when (activeStyle) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(6.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(14.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(20.dp)
    }
    val swatchShape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(4.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(8.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> CircleShape
    }
    val previewPalette = paletteFor(style, dark = colors.background.luminance() < 0.5f)
    Column(
        modifier = modifier
            .clip(chipShape)
            .background(if (selected) colors.primaryContainer else colors.surfaceElevated)
            .then(
                if (selected) {
                    Modifier.border(1.5.dp, colors.primary, chipShape)
                } else {
                    Modifier.border(1.dp, colors.divider, chipShape)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = style.eraBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.primary else colors.textSecondary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(swatchShape)
                        .background(previewPalette.primary),
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(previewPalette.accent),
                )
            }
        }
        Text(
            text = style.chineseTitle.substringAfter("· ").ifBlank { style.chineseTitle },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) colors.onPrimaryContainer else colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = style.chineseSubtitle,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ColorPresetChip(
    preset: ColorPreset,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val activeStyle = LocalAppStyle.current
    val colors = LocalAppColors.current
    val chipShape = when (activeStyle) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(6.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(14.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(20.dp)
    }
    val preview = paletteFor(AppStyle.MATERIAL_1, preset = preset, dark = false)
    Row(
        modifier = modifier
            .clip(chipShape)
            .background(if (selected) colors.primaryContainer else colors.surfaceElevated)
            .then(
                if (selected) {
                    Modifier.border(1.5.dp, colors.primary, chipShape)
                } else {
                    Modifier.border(1.dp, colors.divider, chipShape)
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (preset == ColorPreset.SYSTEM_DYNAMIC) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .border(2.dp, colors.accent, CircleShape),
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(preview.primary),
                )
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(preview.accent)
                        .border(1.dp, colors.surface, CircleShape),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = preset.chineseTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colors.onPrimaryContainer else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = preset.chineseSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ScaleSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary,
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
            )
        }
        Slider(
            value = value.coerceIn(range),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun ThemeMode.displayName(): String = when (this) {
    ThemeMode.SYSTEM -> "跟随系统"
    ThemeMode.LIGHT -> "浅色"
    ThemeMode.DARK -> "深色"
}

private fun LayoutMode.displayName(): String = when (this) {
    LayoutMode.AUTO -> "自动"
    LayoutMode.FOLDABLE -> "折叠屏"
    LayoutMode.STANDARD -> "普通"
}

private fun detectVendorLabel(): String {
    val combined = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase(Locale.ROOT)
    return when {
        "xiaomi" in combined || "redmi" in combined || "poco" in combined -> "小米焦点通知"
        "oppo" in combined || "oneplus" in combined || "realme" in combined -> "OPPO 流体云"
        "vivo" in combined || "iqoo" in combined -> "vivo 原子岛"
        "honor" in combined -> "荣耀灵动胶囊"
        else -> "Android 实时活动"
    }
}
