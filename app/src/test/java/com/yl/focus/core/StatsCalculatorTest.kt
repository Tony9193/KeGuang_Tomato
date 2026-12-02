package com.yl.focus.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatsCalculatorTest {
    @Test
    fun `empty and invalid ranges produce empty statistics`() {
        val empty = emptyList<FocusSession>()
        assertEquals(0L, StatsCalculator.totalMs(empty))
        assertEquals(0, StatsCalculator.sessionCount(empty))
        assertEquals(0L, StatsCalculator.maxSessionMs(empty))
        assertTrue(StatsCalculator.subjectMs(empty).isEmpty())
        assertTrue(StatsCalculator.dailyMs(empty).isEmpty())
        assertEquals(0, StatsCalculator.streakDays(emptyMap(), at("2026-03-10")))
        val sessions = listOf(session("s", "math1", at("2026-03-10", 9) to at("2026-03-10", 10)))
        assertEquals(0L, StatsCalculator.totalMs(sessions, 100L, 100L))
        assertEquals(0, StatsCalculator.sessionCount(sessions, 200L, 100L))
        assertTrue(StatsCalculator.dailyMs(sessions, 200L, 100L).isEmpty())
    }

    @Test
    fun `statistics use segments rather than cached active time`() {
        val base = at("2026-03-10", 9)
        val sessions = listOf(
            session("s", "math1", base to base + 3_600_000L, activeMs = 999_999_999L),
            session("invalid", "english1", base to base, base + 1_000L to base),
        )
        assertEquals(3_600_000L, StatsCalculator.totalMs(sessions))
        assertEquals(3_600_000L, StatsCalculator.subjectMs(sessions)["math1"])
        assertEquals(1, StatsCalculator.sessionCount(sessions))
        assertEquals(3_600_000L, StatsCalculator.maxSessionMs(sessions))
        assertEquals(3_600_000L, StatsCalculator.sumSegmentsOf(sessions))
        assertEquals(0L, FocusSegment(base + 1L, base).durationMs)
    }

    @Test
    fun `pause gaps are excluded and session counts once`() {
        val base = at("2026-03-10", 9)
        val sessions = listOf(
            session("s", "english1", base to base + 180_000L, base + 300_000L to base + 480_000L),
        )
        assertEquals(360_000L, StatsCalculator.totalMs(sessions))
        assertEquals(1, StatsCalculator.sessionCount(sessions))
        assertEquals(360_000L, StatsCalculator.maxSessionMs(sessions))
    }

    @Test
    fun `range clipping is half open and applied per segment`() {
        val base = at("2026-03-10", 9)
        val sessions = listOf(
            session("s", "math1", base to base + 1_200_000L),
        )
        assertEquals(300_000L, StatsCalculator.totalMs(sessions, base + 600_000L, base + 900_000L))
        assertEquals(0L, StatsCalculator.totalMs(sessions, base + 600_000L, base + 600_000L))
        assertEquals(600_000L, StatsCalculator.totalMs(sessions, base + 300_000L, base + 900_000L))
        assertEquals(1, StatsCalculator.sessionCount(sessions, base + 600_000L, base + 900_000L))
        assertEquals(0, StatsCalculator.sessionCount(sessions, base + 600_000L, base + 600_000L))
        assertEquals(600_000L, StatsCalculator.maxSessionMs(sessions, base + 300_000L, base + 900_000L))
    }

    @Test
    fun `cross midnight is split into local date buckets without losing duration`() {
        val start = at("2026-01-31", 23, 50)
        val sessions = listOf(
            session("s", "math1", start to start + 9 * 60_000L, start + 15 * 60_000L to start + 20 * 60_000L),
        )
        val daily = StatsCalculator.dailyMs(sessions)
        assertEquals(mapOf("2026-01-31" to 540_000L, "2026-02-01" to 300_000L), daily)
        assertEquals(840_000L, daily.values.sum())
        assertEquals(1, StatsCalculator.sessionCount(sessions))
        assertEquals(840_000L, StatsCalculator.totalMs(sessions))
    }

    @Test
    fun `cross year and leap day are split and yearly range clips correctly`() {
        val start = at("2026-12-31", 23, 40)
        val sessions = listOf(session("s", "politics", start to start + 40 * 60_000L))
        assertEquals(
            mapOf("2026-12-31" to 1_200_000L, "2027-01-01" to 1_200_000L),
            StatsCalculator.dailyMs(sessions),
        )
        val from2026 = at("2026-01-01")
        val to2027 = at("2027-01-01")
        assertEquals(1_200_000L, StatsCalculator.totalMs(sessions, from2026, to2027))
        assertEquals(1_200_000L, StatsCalculator.totalMs(sessions, to2027, at("2028-01-01")))
        assertEquals(1_200_000L, StatsCalculator.yearlyMs(sessions, 2026))
        assertEquals(1_200_000L, StatsCalculator.yearlyMs(sessions, 2027))

        val leapStart = at("2024-02-28", 23, 55)
        val leapSessions = listOf(session("leap", "math1", leapStart to leapStart + 10 * 60_000L))
        assertEquals(
            mapOf("2024-02-28" to 300_000L, "2024-02-29" to 300_000L),
            StatsCalculator.dailyMs(leapSessions),
        )
        val heatmap = StatsCalculator.heatmap(leapSessions, 2024)
        assertEquals(366, heatmap.daysInYear)
        assertEquals(300_000L, heatmap.dailyMs[59])
    }

    @Test
    fun `subject stats clip per subject across midnight`() {
        val start = at("2026-12-01", 23, 50)
        val sessions = listOf(session("s", "math1", start to start + 1_200_000L))
        val midnight = at("2026-12-02")
        assertEquals(600_000L, StatsCalculator.subjectMs(sessions, at("2026-12-01"), midnight)["math1"])
        assertEquals(600_000L, StatsCalculator.subjectMs(sessions, midnight, at("2026-12-03"))["math1"])
        assertEquals(1_200_000L, StatsCalculator.totalMs(sessions))
    }

    @Test
    fun `spring forward day has 23 hours but still counts as a calendar day`() {
        val start = at("2026-03-08", 0, 0, NEW_YORK)
        val end = at("2026-03-09", 0, 0, NEW_YORK)
        assertEquals(23L * 3_600_000L, end - start)
        val sessions = listOf(session("dst", "math1", start to end))
        assertEquals(mapOf("2026-03-08" to 82_800_000L), StatsCalculator.dailyMs(sessions, zoneId = NEW_YORK))
        assertEquals(82_800_000L, StatsCalculator.totalMs(sessions, start, end))
        assertEquals(LocalDate.of(2026, 3, 8), StatsCalculator.dailyStats(sessions, LocalDate.of(2026, 3, 8), zoneId = NEW_YORK).date)
    }

    @Test
    fun `fall back day has 25 hours and streak uses local dates`() {
        val start = at("2026-11-01", 0, 0, NEW_YORK)
        val end = at("2026-11-02", 0, 0, NEW_YORK)
        assertEquals(25L * 3_600_000L, end - start)
        val sessions = listOf(session("dst", "math1", start to end))
        assertEquals(mapOf("2026-11-01" to 90_000_000L), StatsCalculator.dailyMs(sessions, zoneId = NEW_YORK))
        val now = at("2026-11-02", 12, 0, NEW_YORK)
        assertEquals(1, StatsCalculator.streakDays(StatsCalculator.dailyMs(sessions, zoneId = NEW_YORK), now, NEW_YORK))
        assertEquals(1L, StatsCalculator.daysBetween(start, now, NEW_YORK))
    }

    @Test
    fun `streak starts today yesterday or zero and stops at gaps`() {
        val now = at("2026-03-10", 12)
        val today = StatsCalculator.dailyMs(listOf(session("s", "math1", at("2026-03-10", 9) to at("2026-03-10", 10))))
        assertEquals(1, StatsCalculator.streakDays(today, now))

        val todayAndBefore = linkedMapOf(
            "2026-03-10" to 1L,
            "2026-03-09" to 1L,
            "2026-03-08" to 1L,
        )
        assertEquals(3, StatsCalculator.streakDays(todayAndBefore, now))
        assertEquals(2, StatsCalculator.streakDays(todayAndBefore - "2026-03-10", now))
        assertEquals(0, StatsCalculator.streakDays(todayAndBefore - "2026-03-09" - "2026-03-10", now))
        assertEquals(1, StatsCalculator.streakDays(mapOf("2026-03-10" to 1L, "2026-03-08" to 1L), now))
        assertEquals(0, StatsCalculator.streakDays(mapOf("2026-03-10" to 0L), now))
        assertEquals(0, StatsCalculator.streakDays(mapOf("2026-03-10" to -1L), now))
    }

    @Test
    fun `streak across DST boundary does not skip a date`() {
        val now = at("2026-03-10", 12, 0, NEW_YORK)
        val daily = mapOf("2026-03-10" to 1L, "2026-03-09" to 1L, "2026-03-08" to 1L, "2026-03-07" to 1L)
        assertEquals(4, StatsCalculator.streakDays(daily, now, NEW_YORK))
    }

    @Test
    fun `monthly yearly and daily series aggregate correctly`() {
        val sessions = listOf(
            session("a", "math1", at("2026-01-31", 23) to at("2026-02-01", 1)),
            session("b", "english1", at("2026-12-31", 23) to at("2027-01-01", 1)),
        )
        val daily = StatsCalculator.dailyMs(sessions)
        val monthly2026 = StatsCalculator.monthlyMs(daily, 2026)
        assertEquals(12, monthly2026.size)
        assertEquals(3_600_000L, monthly2026[0])
        assertEquals(3_600_000L, monthly2026[1])
        assertEquals(3_600_000L, monthly2026[11])
        assertEquals(10_800_000L, monthly2026.sum())
        assertEquals(listOf(3_600_000L, 3_600_000L, 3_600_000L), StatsCalculator.yearlyMonthlyMs(sessions, 2026).filter { it > 0L })

        val series = StatsCalculator.dailySeries(daily, 7, at("2027-01-03", 12))
        assertEquals(7, series.size)
        assertEquals("2026-12-28", series.first().dateKey)
        assertEquals("2027-01-03", series.last().dateKey)
        assertEquals("12/31", series[3].label)
        assertEquals(3_600_000L, series[3].ms)
        assertEquals(0L, series[0].ms)
        assertTrue(StatsCalculator.dailySeries(daily, 0, at("2027-01-03")).isEmpty())
        assertFalse(StatsCalculator.dailySeries(daily, -1, at("2027-01-03")).any())
    }

    @Test
    fun `monthly stats and heatmap use local year boundaries`() {
        val sessions = listOf(session("s", "math1", at("2026-12-31", 23) to at("2027-01-01", 1)))
        val december = StatsCalculator.monthlyStats(sessions, 2026, 12)
        val january = StatsCalculator.monthlyStats(sessions, 2027, 1)
        assertEquals(3_600_000L, december.totalMs)
        assertEquals(3_600_000L, january.totalMs)
        assertEquals(1, december.sessionCount)
        assertEquals(1, january.sessionCount)
        val heatmap = StatsCalculator.heatmap(sessions, 2026)
        assertEquals(365, heatmap.daysInYear)
        assertEquals(3_600_000L, heatmap.dailyMs[364])
        assertEquals(3_600_000L, StatsCalculator.heatmap(sessions, 2027).dailyMs[0])
    }

    @Test
    fun `today effective hours use cumulative before and after per subject`() {
        val config = testConfig(targetHours = 1.0)
        val now = at("2026-03-10", 12)
        val sessions = listOf(
            session("before", "math1", at("2026-03-09", 20) to at("2026-03-09", 20, 45)),
            session("today", "math1", at("2026-03-10", 9) to at("2026-03-10", 9, 30)),
            session("other", "english1", at("2026-03-09", 19) to at("2026-03-09", 19, 30)),
            session("future", "english1", at("2026-03-11", 9) to at("2026-03-11", 11)),
        )
        // math: 0.75h -> 1.25h, effective 0.75h -> 1.0625h; 今日增加 0.3125h。
        // english: 0.5h -> 0.5h，今日增加 0，未来记录不计入 now 以前。
        assertEquals(0.3125, StatsCalculator.todayEffectiveHours(sessions, now, config), 1e-9)
        assertEquals(0.125, StatsCalculator.todayEffectiveHours(
            listOf(session("over", "math1", at("2026-03-09", 23) to at("2026-03-10", 0, 30))),
            now,
            config,
        ), 1e-9)
        assertEquals(0.0, StatsCalculator.todayEffectiveHours(emptyList(), now, config), 0.0)
    }

    @Test
    fun `daily and study stats include all four subjects and effective level`() {
        val config = PlannerDefaults.DEFAULT_PLANNER_CONFIG
        val now = at("2027-12-18", 12)
        val start = at("2027-12-17", 23)
        val sessions = listOf(
            session("math", "math1", start to start + 2 * 3_600_000L),
            session("english", "english1", at("2027-12-18", 9) to at("2027-12-18", 10)),
        )
        val daily = StatsCalculator.dailyStats(sessions, LocalDate.of(2027, 12, 18), config)
        assertEquals(2 * 3_600_000L, daily.totalMs)
        assertEquals(2, daily.sessionCount)
        assertEquals(2.0, daily.effectiveHours, 1e-9)
        val stats = StatsCalculator.studyStats(sessions, now, config)
        assertEquals(3 * 3_600_000L, stats.totalMs)
        assertEquals(2, stats.sessionCount)
        assertEquals(5_400_000L, stats.avgMs)
        assertEquals(2 * 3_600_000L, stats.maxSessionMs)
        assertEquals(1, stats.level)
        assertEquals(3.0, stats.effectiveHours, 1e-9)
        assertEquals(3.0, stats.rawHoursTotal, 1e-9)
        assertEquals(3.0 / 2000.0, stats.targetProgress, 1e-9)
        assertEquals(0L, stats.daysToTarget)
        assertEquals(listOf("math1", "comm801", "english1", "politics"), stats.subjectStats.map { it.subjectId })
        assertEquals(2 * 3_600_000L, stats.subjectStats[0].rawMs)
        assertEquals(0L, stats.subjectStats[1].rawMs)
        assertEquals(3_600_000L, stats.subjectStats[2].todayMs)
        assertEquals(2 * 3_600_000L, stats.todayMs)
        assertEquals(2, stats.todayCount)
        assertEquals(2.0, stats.todayEffectiveHours, 1e-9)
        assertEquals(30, stats.dailySeries.size)
        assertEquals(365, stats.heatmap.daysInYear)
    }
}
