package com.yl.focus.core

/** 实际专注区间；暂停间隙不包含在内。时间戳均为 Unix epoch 毫秒。 */
data class FocusSegment(val startAt: Long, val endAt: Long) {
    val durationMs: Long get() = if (endAt > startAt) endAt - startAt else 0L
}

data class FocusSession(
    val id: String,
    val subjectId: String,
    val startedAt: Long,
    val endedAt: Long,
    val activeMs: Long,
    val endReason: String,
    val segments: List<FocusSegment>,
    val createdAt: Long,
)

object EndReason {
    const val MANUAL = "manual"
    const val POMODORO = "pomodoro"
    const val RECOVERED = "recovered"
}

enum class TimerMode {
    POMODORO,
    STOPWATCH,
}

fun sumSegments(segments: List<FocusSegment>): Long =
    segments.sumOf { it.durationMs }

fun copySegments(segments: List<FocusSegment>): List<FocusSegment> =
    segments.map { it.copy() }
