package com.yl.focus

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yl.focus.ui.FocusUiState
import com.yl.focus.ui.FocusViewModel
import com.yl.focus.ui.components.AppBackdrop
import com.yl.focus.ui.components.RightNavigationRail
import com.yl.focus.ui.screens.*
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppStyle
import com.yl.focus.ui.theme.LocalFoldableLayout
import com.yl.focus.ui.theme.YlTheme
import com.yl.focus.ui.toUiSettings
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val viewModel: FocusViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            YlTheme(settings = state.appearance.toUiSettings()) {
                val colors = LocalAppColors.current
                val style = LocalAppStyle.current
                val view = LocalView.current
                SideEffect {
                    val lightStatusBars = when (style) {
                        AppStyle.MATERIAL_1 -> colors.primaryDark.luminance() > 0.5f
                        AppStyle.MATERIAL_2 -> colors.surface.luminance() > 0.5f
                        AppStyle.MATERIAL_3, AppStyle.MATERIAL_3_EXPRESSIVE -> colors.background.luminance() > 0.5f
                    }
                    val lightNavBars = when (style) {
                        AppStyle.MATERIAL_3_EXPRESSIVE -> colors.background.luminance() > 0.5f
                        else -> colors.surface.luminance() > 0.5f
                    }
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = lightStatusBars
                    insetsController.isAppearanceLightNavigationBars = lightNavBars
                }
                AppBackdrop {
                    FocusApp(viewModel, state)
                }
            }
        }
    }
}

private enum class MainTab { FOCUS, STATS, SETTINGS }

@Composable
private fun FocusApp(viewModel: FocusViewModel, state: FocusUiState) {
    val foldable = LocalFoldableLayout.current
    var tab by rememberSaveable { mutableStateOf(MainTab.FOCUS) }
    var showTimerScreen by rememberSaveable { mutableStateOf(state.running != null) }
    var lastAutoOpenedSessionId by rememberSaveable { mutableStateOf<String?>(null) }
    var showHeatmap by rememberSaveable { mutableStateOf(false) }
    var sidebarExpanded by rememberSaveable { mutableStateOf(foldable.supportsSideBySidePanes) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    // Automatically open the right-side supporting pane when unfolding onto the inner screen,
    // and keep it cleanly tucked until tapped when forced on a narrow cover screen.
    LaunchedEffect(foldable.supportsSideBySidePanes) {
        sidebarExpanded = foldable.supportsSideBySidePanes
    }

    val startSubject: (String) -> Unit = { subjectId ->
        val running = state.running
        if (running != null) {
            showTimerScreen = true
        } else {
            if (Build.VERSION.SDK_INT >= 33) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            viewModel.start(subjectId)
            if (foldable.supportsSideBySidePanes) {
                sidebarExpanded = true
            } else {
                showTimerScreen = true
            }
        }
    }

    LaunchedEffect(state.running?.sessionId) {
        val sessionId = state.running?.sessionId
        if (sessionId != null && sessionId != lastAutoOpenedSessionId) {
            lastAutoOpenedSessionId = sessionId
            if (!foldable.supportsSideBySidePanes) {
                showTimerScreen = true
            }
        } else if (sessionId == null) {
            lastAutoOpenedSessionId = null
            showTimerScreen = false
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    BackHandler(enabled = showTimerScreen) {
        showTimerScreen = false
    }
    BackHandler(enabled = !showTimerScreen && tab != MainTab.FOCUS) {
        tab = if (tab == MainTab.SETTINGS && !foldable.useFoldableLayout) MainTab.STATS else MainTab.FOCUS
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (!showTimerScreen && !foldable.useFoldableLayout) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(
                        visible = state.running != null,
                        enter = slideInVertically { it / 2 } + fadeIn(),
                        exit = slideOutVertically { it / 2 } + fadeOut(),
                    ) {
                        ActiveTimerMiniBar(
                            state = state,
                            onOpenTimer = { showTimerScreen = true },
                            onTogglePause = viewModel::togglePause,
                        )
                    }
                    AppBottomBar(
                        selected = if (tab == MainTab.SETTINGS) MainTab.STATS.ordinal else tab.ordinal,
                        onSelect = { index -> tab = MainTab.entries[index] },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (showTimerScreen && state.running != null) {
                TimerScreen(
                    state = state,
                    onMinimize = { showTimerScreen = false },
                    onTogglePause = viewModel::togglePause,
                    onFinish = viewModel::finish,
                    onAbandon = viewModel::abandon,
                )
            } else {
                val activeContent: @Composable () -> Unit = {
                    when (tab) {
                        MainTab.FOCUS -> FocusHomeScreen(
                            state = state,
                            onSelectMode = viewModel::setTimerMode,
                            onSelectMinutes = viewModel::setPomodoroMinutes,
                            onUpdateHomeDisplay = viewModel::setHomeDisplayPrefs,
                            onUpdateIslandPrefs = viewModel::setIslandPrefs,
                            onStartSubject = startSubject,
                            onOpenRunningTimer = { showTimerScreen = true },
                            onTogglePause = viewModel::togglePause,
                            onFinish = viewModel::finish,
                            sidebarExpanded = sidebarExpanded,
                            onDismissOverlaySidebar = { sidebarExpanded = false },
                        )
                        MainTab.STATS -> StatsScreen(
                            state = state,
                            onOpenHeatmap = { showHeatmap = true },
                            onOpenSettings = { tab = MainTab.SETTINGS },
                            sidebarExpanded = sidebarExpanded,
                            onDismissOverlaySidebar = { sidebarExpanded = false },
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            state = state,
                            onBack = { tab = MainTab.STATS },
                            onSaveAppearance = viewModel::saveAppearance,
                            onSavePlanner = viewModel::savePlanner,
                            onUpdateHomeDisplay = viewModel::setHomeDisplayPrefs,
                            onUpdateIslandPrefs = viewModel::setIslandPrefs,
                            onResetSubjects = viewModel::resetSubjects,
                            onExport = { uri ->
                                viewModel.export(uri) { message ->
                                    scope.launch { snackbar.showSnackbar(message) }
                                }
                            },
                            onImport = { uri ->
                                viewModel.import(uri) { result ->
                                    scope.launch {
                                        snackbar.showSnackbar("导入完成：新增 ${result.importedSessions} 条，跳过重复 ${result.duplicateSessions} 条")
                                    }
                                }
                            },
                            sidebarExpanded = sidebarExpanded,
                            onDismissOverlaySidebar = { sidebarExpanded = false },
                        )
                    }
                }

                if (foldable.useFoldableLayout) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            activeContent()
                        }
                        RightNavigationRail(
                            selectedTab = tab.ordinal,
                            sidebarExpanded = sidebarExpanded,
                            hasRunningTimer = state.running != null,
                            onSelectTab = { index -> tab = MainTab.entries[index] },
                            onToggleSidebar = { sidebarExpanded = !sidebarExpanded },
                            onQuickStartOrOpenTimer = {
                                if (state.running != null) {
                                    showTimerScreen = true
                                } else {
                                    val firstId = state.planner.subjects.firstOrNull()?.id
                                    if (firstId != null) startSubject(firstId)
                                }
                            },
                        )
                    }
                } else {
                    activeContent()
                }
            }
        }
    }

    if (showHeatmap) {
        HeatmapSheet(
            sessions = state.sessions,
            initialDate = LocalDate.now(),
            onDismiss = { showHeatmap = false },
        )
    }
    state.levelUp?.let { level ->
        LevelUpDialog(level = level, onDismiss = viewModel::dismissLevelUp)
    }
}
