package com.yl.focus.core

import java.time.LocalDate
import java.time.ZoneId

internal val SHANGHAI: ZoneId = ZoneId.of("Asia/Shanghai")
internal val NEW_YORK: ZoneId = ZoneId.of("America/New_York")

internal fun at(
    date: String,
    hour: Int = 0,
    minute: Int = 0,
    zoneId: ZoneId = SHANGHAI,
): Long = LocalDate.parse(date).atTime(hour, minute).atZone(zoneId).toInstant().toEpochMilli()

internal fun session(
    id: String,
    subjectId: String = "math1",
    vararg segments: Pair<Long, Long>,
    activeMs: Long = segments.sumOf { (start, end) -> (end - start).coerceAtLeast(0L) },
): FocusSession = FocusSession(
    id = id,
    subjectId = subjectId,
    startedAt = segments.firstOrNull()?.first ?: 0L,
    endedAt = segments.lastOrNull()?.second ?: 0L,
    activeMs = activeMs,
    endReason = EndReason.MANUAL,
    segments = segments.map { (start, end) -> FocusSegment(start, end) },
    createdAt = segments.lastOrNull()?.second ?: 0L,
)

internal fun testConfig(
    targetHours: Double = 1.0,
    overTargetRate: Double = 0.25,
): PlannerConfig = PlannerConfig(
    subjects = listOf(
        SubjectConfig("math1", "数学一", targetHours, "#35508F", 0),
        SubjectConfig("english1", "英语一", targetHours, "#4C4691", 1),
    ),
    totalTargetHours = targetHours * 2,
    targetDateEpochDay = LocalDate.of(2027, 12, 18).toEpochDay(),
    levelCurveExponent = 1.25,
    overTargetRate = overTargetRate,
    quoteLevel = 100,
)
