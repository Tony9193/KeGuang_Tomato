package com.yl.focus.timer

import android.content.Context
import com.yl.focus.core.EndReason
import com.yl.focus.core.FocusSegment
import com.yl.focus.core.FocusSession
import com.yl.focus.core.TimerMode
import com.yl.focus.data.FocusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

data class RunningTimer(
    val sessionId: String,
    val subjectId: String,
    val subjectName: String = "",
    val mode: TimerMode = TimerMode.STOPWATCH,
    val targetDurationMs: Long = 25 * 60_000L,
    val isPaused: Boolean = false,
    val startedAt: Long,
    val currentRunStartAt: Long,
    val completedSegments: List<FocusSegment> = emptyList(),
    val activeMs: Long = 0,
) {
    fun elapsedAt(now: Long): Long {
        val completed = completedSegments.sumOf { (it.endAt - it.startAt).coerceAtLeast(0L) }
        val current = if (isPaused || currentRunStartAt <= 0L) {
            0L
        } else {
            (now - currentRunStartAt).coerceAtLeast(0L)
        }
        return completed + current
    }

    fun remainingAt(now: Long): Long =
        if (mode == TimerMode.POMODORO) (targetDurationMs - elapsedAt(now)).coerceAtLeast(0L) else 0L

    fun progressAt(now: Long): Float =
        if (mode == TimerMode.POMODORO && targetDurationMs > 0L) {
            (elapsedAt(now).toDouble() / targetDurationMs.toDouble()).toFloat().coerceIn(0f, 1f)
        } else {
            ((elapsedAt(now) % 3_600_000L).toDouble() / 3_600_000.0).toFloat().coerceIn(0f, 1f)
        }

    fun isPomodoroDue(now: Long): Boolean =
        mode == TimerMode.POMODORO && !isPaused && targetDurationMs > 0L && elapsedAt(now) >= targetDurationMs
}

object TimerController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()
    private lateinit var appContext: Context
    private lateinit var repository: FocusRepository
    private lateinit var store: TimerStore
    private val _running = MutableStateFlow<RunningTimer?>(null)
    val running: StateFlow<RunningTimer?> = _running.asStateFlow()
    private val _events = MutableStateFlow<TimerEvent?>(null)
    val events: StateFlow<TimerEvent?> = _events.asStateFlow()

    sealed interface TimerEvent {
        data class Saved(val session: FocusSession, val pomodoroCompleted: Boolean = false) : TimerEvent
        data class Recovered(val session: FocusSession) : TimerEvent
        data object Abandoned : TimerEvent
        data class Error(val message: String) : TimerEvent
    }

    fun initialize(context: Context, repository: FocusRepository) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
        this.repository = repository
        store = TimerStore(appContext)
        scope.launch { recover() }
    }

    suspend fun start(
        subjectId: String,
        subjectName: String = "",
        mode: TimerMode = TimerMode.POMODORO,
        targetDurationMs: Long = 25 * 60_000L,
    ) = mutex.withLock {
        if (_running.value != null) return@withLock
        val now = System.currentTimeMillis()
        val safeTarget = if (mode == TimerMode.POMODORO) targetDurationMs.coerceAtLeast(60_000L) else 0L
        val timer = RunningTimer(
            sessionId = UUID.randomUUID().toString(),
            subjectId = subjectId,
            subjectName = subjectName,
            mode = mode,
            targetDurationMs = safeTarget,
            isPaused = false,
            startedAt = now,
            currentRunStartAt = now,
        )
        store.save(snapshot(timer, now))
        _running.value = timer
        FocusService.start(appContext)
    }

    suspend fun pause() = mutex.withLock {
        val timer = _running.value ?: return@withLock
        if (timer.isPaused) return@withLock
        val now = System.currentTimeMillis().coerceAtLeast(timer.currentRunStartAt)
        val updatedSegments = timer.completedSegments + listOfNotNull(
            FocusSegment(timer.currentRunStartAt, now).takeIf { now > timer.currentRunStartAt },
        )
        val paused = timer.copy(
            isPaused = true,
            currentRunStartAt = 0L,
            completedSegments = updatedSegments,
            activeMs = updatedSegments.sumOf { it.durationMs },
        )
        store.save(snapshot(paused, now))
        _running.value = paused
    }

    suspend fun resume() = mutex.withLock {
        val timer = _running.value ?: return@withLock
        if (!timer.isPaused) return@withLock
        val now = System.currentTimeMillis()
        val resumed = timer.copy(
            isPaused = false,
            currentRunStartAt = now,
        )
        store.save(snapshot(resumed, now))
        _running.value = resumed
        FocusService.start(appContext)
    }

    suspend fun togglePause() {
        val current = _running.value ?: return
        if (current.isPaused) resume() else pause()
    }

    suspend fun checkpoint() = mutex.withLock {
        val timer = _running.value ?: return@withLock
        val now = System.currentTimeMillis()
        store.save(snapshot(timer, now))
        _running.value = timer.copy(activeMs = timer.elapsedAt(now))
    }

    suspend fun checkAutoComplete(now: Long = System.currentTimeMillis()): FocusSession? {
        val current = _running.value ?: return null
        if (!current.isPomodoroDue(now)) return null
        return finish(autoCompleted = true)
    }

    suspend fun finish(autoCompleted: Boolean = false): FocusSession? = mutex.withLock {
        val timer = _running.value ?: return@withLock null
        val rawNow = System.currentTimeMillis()
        val segments = if (timer.isPaused || timer.currentRunStartAt <= 0L) {
            timer.completedSegments
        } else {
            val endAt = rawNow.coerceAtLeast(timer.currentRunStartAt)
            timer.completedSegments + listOfNotNull(
                FocusSegment(timer.currentRunStartAt, endAt).takeIf { endAt > timer.currentRunStartAt },
            )
        }
        val finalSegments = segments.filter { it.endAt > it.startAt }
        val active = finalSegments.sumOf { it.endAt - it.startAt }
        if (active > 0L) {
            val maxSegmentEnd = finalSegments.maxOf { it.endAt }
            val sessionEnd = maxOf(rawNow, maxSegmentEnd, timer.startedAt)
            val reason = if (autoCompleted && timer.mode == TimerMode.POMODORO) {
                EndReason.POMODORO
            } else {
                EndReason.MANUAL
            }
            val session = FocusSession(
                id = timer.sessionId,
                subjectId = timer.subjectId,
                startedAt = timer.startedAt,
                endedAt = sessionEnd,
                activeMs = active,
                endReason = reason,
                segments = finalSegments,
                createdAt = sessionEnd,
            )
            repository.insertSession(session)
            store.clear()
            _running.value = null
            FocusService.stop(appContext)
            if (autoCompleted) {
                FocusService.notifyCompleted(
                    context = appContext,
                    subjectName = timer.subjectName.ifBlank { "专注" },
                    activeMs = active,
                )
            }
            _events.value = TimerEvent.Saved(session, pomodoroCompleted = autoCompleted)
            session
        } else {
            store.clear()
            _running.value = null
            FocusService.stop(appContext)
            null
        }
    }

    suspend fun abandon() = mutex.withLock {
        if (_running.value == null) return@withLock
        store.clear()
        _running.value = null
        FocusService.stop(appContext)
        _events.value = TimerEvent.Abandoned
    }

    private suspend fun recover() = mutex.withLock {
        val snapshot = store.load() ?: return@withLock
        if (repository.exists(snapshot.sessionId)) {
            store.clear()
            return@withLock
        }
        val segments = snapshot.savedSegments.filter { it.endAt > it.startAt }
        val active = segments.sumOf { it.endAt - it.startAt }
        if (active > 0L) {
            val endedAt = maxOf(snapshot.checkpointAt, segments.maxOf { it.endAt }, snapshot.startedAt)
            val session = FocusSession(
                id = snapshot.sessionId,
                subjectId = snapshot.subjectId,
                startedAt = snapshot.startedAt,
                endedAt = endedAt,
                activeMs = active,
                endReason = EndReason.RECOVERED,
                segments = segments,
                createdAt = System.currentTimeMillis().coerceAtLeast(endedAt),
            )
            repository.insertSession(session)
            _events.value = TimerEvent.Recovered(session)
        }
        store.clear()
    }

    private fun snapshot(timer: RunningTimer, now: Long): ActiveSnapshot {
        val saved = if (timer.isPaused || timer.currentRunStartAt <= 0L) {
            timer.completedSegments
        } else {
            timer.completedSegments + listOfNotNull(
                FocusSegment(timer.currentRunStartAt, now).takeIf { now > timer.currentRunStartAt },
            )
        }
        return ActiveSnapshot(
            sessionId = timer.sessionId,
            subjectId = timer.subjectId,
            subjectName = timer.subjectName,
            mode = timer.mode,
            targetDurationMs = timer.targetDurationMs,
            isPaused = timer.isPaused,
            startedAt = timer.startedAt,
            currentRunStartAt = timer.currentRunStartAt,
            completedSegments = timer.completedSegments,
            checkpointAt = now,
            savedSegments = saved,
        )
    }

    fun displayElapsed(now: Long = System.currentTimeMillis()): Long =
        _running.value?.elapsedAt(now) ?: 0L

    fun consumeEvent() {
        _events.value = null
    }
}
