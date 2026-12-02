package com.yl.focus.core

import java.time.LocalDate

data class SubjectStat(
    val subjectId: String,
    val name: String,
    val color: String,
    val rawMs: Long,
    val rawHours: Double,
    val targetHours: Double,
    val effectiveHours: Double,
    val targetPercent: Double,
    val todayMs: Long = 0L,
)

data class DailyPoint(val dateKey: String, val label: String, val ms: Long)

data class DailyStats(
    val date: LocalDate,
    val totalMs: Long,
    val sessionCount: Int,
    val subjectMs: Map<String, Long>,
    val effectiveHours: Double,
)

data class MonthlyStats(val year: Int, val month: Int, val totalMs: Long, val sessionCount: Int)

data class YearHeatmap(
    val year: Int,
    val firstDayOffset: Int, // 周一为 0
    val daysInYear: Int,
    val dailyMs: List<Long>, // 1 月 1 日起按自然日排列，闰年含 2 月 29 日
)

data class StudyStats(
    val totalMs: Long,
    val sessionCount: Int,
    val avgMs: Long,
    val maxSessionMs: Long,
    val streakDays: Int,
    val effectiveHours: Double,
    val rawHoursTotal: Double,
    val level: Int,
    val levelProgress: LevelProgress,
    val targetProgress: Double,
    val daysToTarget: Long,
    val subjectStats: List<SubjectStat>,
    val dailySeries: List<DailyPoint>,
    val todayMs: Long,
    val todayCount: Int,
    val todayEffectiveHours: Double,
    val heatmap: YearHeatmap,
)
