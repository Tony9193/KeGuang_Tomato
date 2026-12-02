package com.yl.focus.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.FocusSession
import com.yl.focus.core.PlannerConfig
import com.yl.focus.core.PlannerDefaults
import com.yl.focus.core.StatsCalculator
import com.yl.focus.core.StudyStats
import com.yl.focus.core.TimerMode
import com.yl.focus.data.FocusRepository
import com.yl.focus.data.db.FocusDatabase
import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.data.settings.FileRepository
import com.yl.focus.data.settings.ImportResult
import com.yl.focus.data.settings.SettingsRepository
import com.yl.focus.data.settings.TimerPrefs
import com.yl.focus.timer.RunningTimer
import com.yl.focus.timer.TimerController
import com.yl.focus.ui.theme.AppearanceSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.ZoneId

data class FocusUiState(
    val loading: Boolean = true,
    val planner: PlannerConfig,
    val appearance: AppearancePrefs,
    val timerPrefs: TimerPrefs = TimerPrefs(),
    val stats: StudyStats? = null,
    val sessions: List<FocusSession> = emptyList(),
    val running: RunningTimer? = null,
    val elapsedMs: Long = 0L,
    val remainingMs: Long = 0L,
    val timerProgress: Float = 0f,
    val levelUp: Int? = null,
    val message: String? = null,
)

class FocusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FocusRepository(FocusDatabase.get(application).focusDao())
    val settings = SettingsRepository(application)
    val files = FileRepository(application, settings, repository)
    private val zone = ZoneId.systemDefault()
    private val ticker = flow {
        while (true) {
            val now = System.currentTimeMillis()
            if (TimerController.running.value?.isPomodoroDue(now) == true) {
                TimerController.checkAutoComplete(now)
            }
            emit(now)
            delay(500L)
        }
    }
    private val transient = MutableStateFlow(TransientState())

    data class TransientState(val levelUp: Int? = null, val message: String? = null)

    private data class CoreState(
        val planner: PlannerConfig,
        val appearance: AppearancePrefs,
        val timerPrefs: TimerPrefs,
        val sessions: List<FocusSession>,
        val running: RunningTimer?,
        val now: Long,
    )

    val state: StateFlow<FocusUiState> = combine(
        settings.planner,
        settings.appearance,
        settings.timerPrefs,
        repository.observeSessions(),
        TimerController.running,
    ) { planner, appearance, timerPrefs, sessions, running ->
        CoreState(planner, appearance, timerPrefs, sessions, running, System.currentTimeMillis())
    }.combine(ticker) { base, now ->
        base.copy(now = now)
    }.combine(transient) { core, transientState ->
        FocusUiState(
            loading = false,
            planner = core.planner,
            appearance = core.appearance,
            timerPrefs = core.timerPrefs,
            stats = StatsCalculator.studyStats(core.sessions, core.now, core.planner, zoneId = zone),
            sessions = core.sessions,
            running = core.running,
            elapsedMs = core.running?.elapsedAt(core.now) ?: 0L,
            remainingMs = core.running?.remainingAt(core.now) ?: 0L,
            timerProgress = core.running?.progressAt(core.now) ?: 0f,
            levelUp = transientState.levelUp,
            message = transientState.message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusUiState(
            loading = true,
            planner = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
            appearance = AppearancePrefs(),
            timerPrefs = TimerPrefs(),
        ),
    )

    init {
        viewModelScope.launch {
            TimerController.events.collect { event ->
                when (event) {
                    is TimerController.TimerEvent.Saved -> onSaved(event.session, event.pomodoroCompleted)
                    is TimerController.TimerEvent.Recovered -> {
                        transient.value = transient.value.copy(
                            message = "已恢复上次未结算专注（${DurationFormatter.formatDurationHuman(event.session.activeMs)}）",
                        )
                    }
                    is TimerController.TimerEvent.Abandoned -> {
                        transient.value = transient.value.copy(message = "已放弃本次专注")
                    }
                    is TimerController.TimerEvent.Error -> {
                        transient.value = transient.value.copy(message = event.message)
                    }
                    null -> Unit
                }
                if (event != null) {
                    TimerController.consumeEvent()
                }
            }
        }
    }

    private suspend fun onSaved(session: FocusSession, pomodoroCompleted: Boolean) {
        val planner = settings.currentPlanner()
        val allSessions = repository.getAllSessions()
        val now = System.currentTimeMillis()
        val before = StatsCalculator.studyStats(allSessions.filter { it.id != session.id }, now, planner, zoneId = zone)
        val after = StatsCalculator.studyStats(allSessions, now, planner, zoneId = zone)
        val prefix = if (pomodoroCompleted) "番茄钟完成" else "专注已记录"
        transient.value = transient.value.copy(
            levelUp = after.level.takeIf { it > before.level },
            message = "$prefix · 本次累计 ${DurationFormatter.formatDurationHuman(session.activeMs)}",
        )
    }

    fun setTimerMode(mode: TimerMode) {
        val current = state.value.timerPrefs
        viewModelScope.launch {
            settings.updateTimerPrefs(mode, current.pomodoroMinutes)
        }
    }

    fun setPomodoroMinutes(minutes: Int) {
        val current = state.value.timerPrefs
        viewModelScope.launch {
            settings.updateTimerPrefs(current.mode, minutes)
        }
    }

    fun setHomeDisplayPrefs(
        showOverviewDetail: Boolean? = null,
        showSubjectProgress: Boolean? = null,
    ) {
        viewModelScope.launch {
            settings.updateHomeDisplayPrefs(
                showOverviewDetail = showOverviewDetail,
                showSubjectProgress = showSubjectProgress,
            )
        }
    }

    fun setIslandPrefs(
        enableSystemIsland: Boolean? = null,
        enableFloatingCapsule: Boolean? = null,
    ) {
        viewModelScope.launch {
            settings.updateIslandPrefs(
                enableSystemIsland = enableSystemIsland,
                enableFloatingCapsule = enableFloatingCapsule,
            )
        }
    }

    fun start(subjectId: String) {
        val currentState = state.value
        val subjectName = currentState.planner.subjects.firstOrNull { it.id == subjectId }?.name.orEmpty()
        val prefs = currentState.timerPrefs
        viewModelScope.launch {
            try {
                TimerController.start(
                    subjectId = subjectId,
                    subjectName = subjectName,
                    mode = prefs.mode,
                    targetDurationMs = prefs.pomodoroMinutes.toLong() * 60_000L,
                )
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = error.message ?: "无法开始计时")
            }
        }
    }

    fun togglePause() {
        viewModelScope.launch {
            try {
                TimerController.togglePause()
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = error.message ?: "操作失败")
            }
        }
    }

    fun finish() {
        viewModelScope.launch {
            try {
                TimerController.finish(autoCompleted = false)
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = "保存失败，已保留检查点：${error.message}")
            }
        }
    }

    fun abandon() {
        viewModelScope.launch {
            try {
                TimerController.abandon()
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = error.message ?: "放弃失败")
            }
        }
    }

    fun dismissLevelUp() {
        transient.value = transient.value.copy(levelUp = null)
    }

    fun clearMessage() {
        transient.value = transient.value.copy(message = null)
    }

    fun savePlanner(config: PlannerConfig, onError: (String) -> Unit = { transient.value = transient.value.copy(message = it) }) {
        viewModelScope.launch {
            try {
                settings.updatePlanner(config)
            } catch (error: Exception) {
                onError(error.message ?: "保存失败")
            }
        }
    }

    fun saveAppearance(appearance: AppearanceSettings, onError: (String) -> Unit = { transient.value = transient.value.copy(message = it) }) {
        viewModelScope.launch {
            try {
                settings.updateAppearance(appearance.toPrefs())
            } catch (error: Exception) {
                onError(error.message ?: "保存失败")
            }
        }
    }

    fun resetSubjects() {
        viewModelScope.launch {
            try {
                settings.resetSubjects()
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = error.message ?: "恢复失败")
            }
        }
    }

    fun export(uri: android.net.Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                files.exportToUri(uri)
                onResult("备份已导出")
            } catch (error: Exception) {
                onResult("导出失败：${error.message}")
            }
        }
    }

    fun import(uri: android.net.Uri, onResult: (ImportResult) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(files.importFromUri(uri))
            } catch (error: Exception) {
                transient.value = transient.value.copy(message = "导入失败：${error.message}")
            }
        }
    }
}
