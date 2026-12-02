package com.yl.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class LevelCalculatorTest {
    @Test
    fun `default configuration preserves four subjects and target date`() {
        val config = PlannerDefaults.DEFAULT_PLANNER_CONFIG
        assertEquals(
            listOf("math1", "comm801", "english1", "politics"),
            config.subjects.map { it.id },
        )
        assertEquals(listOf(1100.0, 500.0, 200.0, 200.0), config.subjects.map { it.targetHours })
        assertEquals(listOf(0, 1, 2, 3), config.subjects.map { it.order })
        assertEquals(2000.0, config.totalTargetHours, 0.0)
        assertEquals(1.25, config.levelCurveExponent, 0.0)
        assertEquals(0.25, config.overTargetRate, 0.0)
        assertEquals(100, config.quoteLevel)
        assertEquals(21170L, config.targetDateEpochDay)
        assertEquals("2027-12-18", config.targetDate.toString())
    }

    @Test
    fun `reference thresholds match original curve`() {
        assertEquals(0.0, LevelCalculator.thresholdForLevel(1), 0.0)
        assertEquals(6.4045, LevelCalculator.thresholdForLevel(2), 0.01)
        assertEquals(15.2326, LevelCalculator.thresholdForLevel(3), 0.01)
        assertEquals(25.2864, LevelCalculator.thresholdForLevel(4), 0.01)
        assertEquals(99.8365, LevelCalculator.thresholdForLevel(10), 0.05)
        assertEquals(830.2925, LevelCalculator.thresholdForLevel(50), 0.1)
        assertEquals(2000.0, LevelCalculator.thresholdForLevel(100), 1e-9)
        assertEquals(25.2206, LevelCalculator.lastLevelStep(), 0.1)
    }

    @Test
    fun `zero negative and twenty hours map to levels 1 1 and 3`() {
        assertEquals(1, LevelCalculator.levelForEffectiveHours(0.0))
        assertEquals(1, LevelCalculator.levelForEffectiveHours(-5.0))
        assertEquals(3, LevelCalculator.levelForEffectiveHours(20.0))
    }

    @Test
    fun `exact level 100 boundary is inclusive`() {
        assertEquals(100, LevelCalculator.levelForEffectiveHours(2000.0))
        assertEquals(99, LevelCalculator.levelForEffectiveHours(1999.9))
    }

    @Test
    fun `level 101 and beyond use last level step`() {
        val step = LevelCalculator.lastLevelStep()
        assertEquals(100, LevelCalculator.levelForEffectiveHours(2000.0 + step - 0.5))
        assertEquals(101, LevelCalculator.levelForEffectiveHours(2000.0 + step))
        assertEquals(102, LevelCalculator.levelForEffectiveHours(2000.0 + step * 2))
        assertEquals(
            2000.0 + step * 3,
            LevelCalculator.thresholdForLevel(103),
            1e-9,
        )
    }

    @Test
    fun `over target hours are credited at 25 percent`() {
        assertEquals(0.0, LevelCalculator.effectiveSubjectHours(0.0, 1000.0), 1e-9)
        assertEquals(500.0, LevelCalculator.effectiveSubjectHours(500.0, 1000.0), 1e-9)
        assertEquals(1025.0, LevelCalculator.effectiveSubjectHours(1100.0, 1000.0), 1e-9)
        assertEquals(525.0, LevelCalculator.effectiveSubjectHours(600.0, 500.0), 1e-9)
        assertEquals(212.5, LevelCalculator.effectiveSubjectHours(250.0, 200.0), 1e-9)
        assertEquals(180.0, LevelCalculator.effectiveSubjectHours(180.0, 200.0), 1e-9)
        assertEquals(0.0, LevelCalculator.effectiveSubjectHours(-10.0, 200.0), 0.0)
    }

    @Test
    fun `custom rate exponent goal and quote level are honored`() {
        val config = PlannerDefaults.DEFAULT_PLANNER_CONFIG.copy(
            totalTargetHours = 100.0,
            levelCurveExponent = 2.0,
            overTargetRate = 0.5,
            quoteLevel = 10,
        )
        assertEquals(0.0, LevelCalculator.thresholdForLevel(1, config), 0.0)
        assertEquals(100.0 / 81.0, LevelCalculator.thresholdForLevel(2, config), 1e-9)
        assertEquals(100.0, LevelCalculator.thresholdForLevel(10, config), 1e-9)
        val step = 100.0 - 100.0 * (8.0 / 9.0).pow(2)
        assertEquals(step, LevelCalculator.lastLevelStep(config), 1e-9)
        assertEquals(11, LevelCalculator.levelForEffectiveHours(100.0 + step, config))
        assertEquals(150.0, LevelCalculator.effectiveSubjectHours(200.0, 100.0, 0.5), 1e-9)
    }

    @Test
    fun `total effective hours folds each configured subject independently`() {
        val raw = mapOf("math1" to 120.0, "english1" to 50.0, "unknown" to 100.0)
        val subjects = listOf(
            SubjectConfig("math1", "数学一", 100.0, "#000000", 0),
            SubjectConfig("english1", "英语一", 100.0, "#111111", 1),
        )
        assertEquals(155.0, LevelCalculator.totalEffectiveHours(raw, subjects), 1e-9)
        assertEquals(180.0, LevelCalculator.totalEffectiveHours(raw, mapOf("math1" to 100.0, "english1" to 100.0)), 1e-9)
    }

    @Test
    fun `progress is bounded and remaining reaches next threshold`() {
        val info = LevelCalculator.progressFor(20.0)
        assertEquals(3, info.level)
        assertTrue(info.progress in 0.0..1.0)
        assertTrue(info.nextLevelHours > info.levelStartHours)
        assertEquals(info.nextLevelHours - 20.0, info.remainingHours, 1e-9)
        assertEquals(0.0, LevelCalculator.progressFor(-1.0).progress, 0.0)
        assertEquals(0.0, LevelCalculator.progressFor(LevelCalculator.thresholdForLevel(3)).progress, 1e-9)
        assertEquals(1.0, LevelCalculator.progressFor(LevelCalculator.thresholdForLevel(4) - 1e-6).progress, 1e-5)
    }
}
