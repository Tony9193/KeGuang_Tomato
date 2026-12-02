package com.yl.focus.core

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

data class LevelProgress(
    val level: Int,
    val currentHours: Double,
    val levelStartHours: Double,
    val nextLevelHours: Double,
    val progress: Double,
    val remainingHours: Double,
)

/** E(N) = G * ((N - 1) / 99)^p，达到配置上限等级后按最后一级步长线性增长。 */
object LevelCalculator {
    private const val EPSILON = 1e-9

    @JvmStatic
    fun thresholdForLevel(
        level: Int,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
    ): Double {
        if (level <= 1) return 0.0
        val maxLevel = max(1, config.quoteLevel)
        val goal = max(0.0, config.totalTargetHours)
        if (level <= maxLevel) {
            val ratio = (level - 1).toDouble() / (maxLevel - 1).coerceAtLeast(1)
            return goal * ratio.pow(max(0.0, config.levelCurveExponent))
        }
        return goal + (level - maxLevel) * lastLevelStep(config)
    }

    @JvmStatic
    fun lastLevelStep(config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG): Double {
        val maxLevel = max(1, config.quoteLevel)
        return thresholdForLevel(maxLevel, config) - thresholdForLevel(maxLevel - 1, config)
    }

    @JvmStatic
    fun effectiveSubjectHours(
        rawHours: Double,
        targetHours: Double,
        overTargetRate: Double = PlannerDefaults.OVER_TARGET_EXPERIENCE_RATE,
    ): Double {
        val raw = if (rawHours.isFinite()) max(0.0, rawHours) else 0.0
        val target = if (targetHours.isFinite()) max(0.0, targetHours) else 0.0
        val rate = if (overTargetRate.isFinite()) max(0.0, overTargetRate) else 0.0
        return min(raw, target) + max(0.0, raw - target) * rate
    }

    @JvmStatic
    fun levelForEffectiveHours(
        hours: Double,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
    ): Int {
        if (!hours.isFinite() || hours <= 0.0) return 1
        val maxLevel = max(1, config.quoteLevel)
        val goal = max(0.0, config.totalTargetHours)
        if (maxLevel == 1 || goal == 0.0) return 1
        var best = 1
        for (level in 2..maxLevel) {
            if (thresholdForLevel(level, config) <= hours + EPSILON) best = level else break
        }
        if (hours >= goal) {
            val step = lastLevelStep(config)
            if (step > 0.0) {
                val extra = floor((hours - goal) / step + EPSILON).toLong()
                val candidate = if (extra > Int.MAX_VALUE - maxLevel) Int.MAX_VALUE
                else maxLevel + extra.toInt()
                best = max(best, candidate)
            }
        }
        return best
    }

    @JvmStatic
    fun progressFor(
        hours: Double,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
    ): LevelProgress {
        val safe = if (hours.isFinite()) max(0.0, hours) else 0.0
        val level = levelForEffectiveHours(safe, config)
        val start = thresholdForLevel(level, config)
        val next = thresholdForLevel(level + 1, config)
        val span = next - start
        val progress = if (span > 0.0) ((safe - start) / span).coerceIn(0.0, 1.0) else 1.0
        return LevelProgress(level, safe, start, next, progress, max(0.0, next - safe))
    }

    @JvmStatic
    fun totalEffectiveHours(
        rawHoursBySubject: Map<String, Double>,
        targets: Map<String, Double>,
        overTargetRate: Double = PlannerDefaults.OVER_TARGET_EXPERIENCE_RATE,
    ): Double = rawHoursBySubject.entries.sumOf { (subjectId, raw) ->
        effectiveSubjectHours(raw, targets[subjectId] ?: 0.0, overTargetRate)
    }

    @JvmStatic
    fun totalEffectiveHours(
        rawHoursBySubject: Map<String, Double>,
        subjects: List<SubjectConfig>,
        overTargetRate: Double = PlannerDefaults.OVER_TARGET_EXPERIENCE_RATE,
    ): Double = subjects.sumOf { subject ->
        effectiveSubjectHours(rawHoursBySubject[subject.id] ?: 0.0, subject.targetHours, overTargetRate)
    }
}
