package com.yl.focus.core

import java.time.LocalDate

data class SubjectConfig(
    val id: String,
    val name: String,
    val targetHours: Double,
    val color: String,
    val order: Int,
)

data class PlannerConfig(
    val subjects: List<SubjectConfig>,
    val totalTargetHours: Double,
    val targetDateEpochDay: Long,
    val levelCurveExponent: Double,
    val overTargetRate: Double,
    val quoteLevel: Int,
) {
    val targetDate: LocalDate get() = LocalDate.ofEpochDay(targetDateEpochDay)
}

object PlannerDefaults {
    const val TOTAL_TARGET_HOURS = 2000.0
    const val LEVEL_CURVE_EXPONENT = 1.25
    const val OVER_TARGET_EXPERIENCE_RATE = 0.25
    const val QUOTE_LEVEL = 100
    const val TARGET_DATE_EPOCH_DAY = 21170L // 2027-12-18

    val SUBJECTS: List<SubjectConfig> = listOf(
        SubjectConfig("math1", "数学一", 1100.0, "#35508F", 0),
        SubjectConfig("comm801", "801通信原理", 500.0, "#1F6C87", 1),
        SubjectConfig("english1", "英语一", 200.0, "#4C4691", 2),
        SubjectConfig("politics", "政治", 200.0, "#41587A", 3),
    )

    val DEFAULT_PLANNER_CONFIG = PlannerConfig(
        subjects = SUBJECTS,
        totalTargetHours = TOTAL_TARGET_HOURS,
        targetDateEpochDay = TARGET_DATE_EPOCH_DAY,
        levelCurveExponent = LEVEL_CURVE_EXPONENT,
        overTargetRate = OVER_TARGET_EXPERIENCE_RATE,
        quoteLevel = QUOTE_LEVEL,
    )
}
