package com.yl.focus.timer

import com.yl.focus.core.FocusSegment
import com.yl.focus.core.TimerMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunningTimerTest {
    private fun stopwatch(
        startedAt: Long = 1_000L,
        currentRunStartAt: Long = 1_000L,
        completed: List<FocusSegment> = emptyList(),
        paused: Boolean = false,
    ) = RunningTimer(
        sessionId = "s1",
        subjectId = "math1",
        subjectName = "数学一",
        mode = TimerMode.STOPWATCH,
        targetDurationMs = 0L,
        isPaused = paused,
        startedAt = startedAt,
        currentRunStartAt = currentRunStartAt,
        completedSegments = completed,
    )

    private fun pomodoro(
        targetMs: Long = 25 * 60_000L,
        currentRunStartAt: Long = 1_000L,
        completed: List<FocusSegment> = emptyList(),
        paused: Boolean = false,
    ) = RunningTimer(
        sessionId = "s2",
        subjectId = "math1",
        subjectName = "数学一",
        mode = TimerMode.POMODORO,
        targetDurationMs = targetMs,
        isPaused = paused,
        startedAt = 1_000L,
        currentRunStartAt = currentRunStartAt,
        completedSegments = completed,
    )

    @Test
    fun `stopwatch elapsed counts running time`() {
        val timer = stopwatch()
        assertEquals(5_000L, timer.elapsedAt(6_000L))
        assertEquals(0L, timer.elapsedAt(1_000L))
    }

    @Test
    fun `paused timer ignores wall clock after pause`() {
        val timer = stopwatch(paused = true, currentRunStartAt = 0L, completed = listOf(FocusSegment(1_000L, 4_000L)))
        assertEquals(3_000L, timer.elapsedAt(999_999L))
    }

    @Test
    fun `paused timer keeps accumulated completed segments`() {
        val timer = stopwatch(
            currentRunStartAt = 10_000L,
            completed = listOf(FocusSegment(1_000L, 4_000L)),
        )
        assertEquals(6_000L, timer.elapsedAt(13_000L))
    }

    @Test
    fun `pomodoro remaining counts down and clamps at zero`() {
        val timer = pomodoro(targetMs = 60_000L)
        assertEquals(59_000L, timer.remainingAt(2_000L))
        assertEquals(0L, timer.remainingAt(120_000L))
    }

    @Test
    fun `pomodoro progress is clamped between zero and one`() {
        val timer = pomodoro(targetMs = 10_000L)
        assertEquals(0.3f, timer.progressAt(4_000L), 0.0001f)
        assertEquals(1f, timer.progressAt(100_000L), 0.0001f)
    }

    @Test
    fun `pomodoro is due only when running and target reached`() {
        val timer = pomodoro(targetMs = 10_000L)
        assertFalse(timer.isPomodoroDue(9_000L))
        assertTrue(timer.isPomodoroDue(11_000L))

        val paused = pomodoro(targetMs = 10_000L, paused = true, currentRunStartAt = 0L)
        assertFalse(paused.isPomodoroDue(999_999L))
    }

    @Test
    fun `stopwatch is never due`() {
        assertFalse(stopwatch().isPomodoroDue(Long.MAX_VALUE / 2))
    }
}
