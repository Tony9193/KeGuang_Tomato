package com.yl.focus.core

import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * 只按 FocusSession.segments 计算原始时长，不信任 activeMs，也不做经验衰减。
 * 所有范围均为 [from, to)，日界线使用调用方时区的本地午夜。
 */
object StatsCalculator {
    const val MIN_MS: Long = Long.MIN_VALUE
    const val MAX_MS: Long = Long.MAX_VALUE
    const val MS_PER_HOUR = 3_600_000.0
    private val WEEKDAYS = listOf("日", "一", "二", "三", "四", "五", "六")

    @JvmStatic
    fun totalMs(
        sessions: List<FocusSession>,
        from: Long = MIN_MS,
        to: Long = MAX_MS,
    ): Long {
        if (from >= to) return 0L
        var total = 0L
        for (session in sessions) {
            for (segment in session.segments) {
                val start = maxOf(segment.startAt, from)
                val end = minOf(segment.endAt, to)
                if (end > start) total = saturatedAdd(total, end - start)
            }
        }
        return total
    }

    @JvmStatic
    fun subjectMs(
        sessions: List<FocusSession>,
        from: Long = MIN_MS,
        to: Long = MAX_MS,
    ): Map<String, Long> {
        if (from >= to) return emptyMap()
        val result = linkedMapOf<String, Long>()
        for (session in sessions) {
            var sum = 0L
            for (segment in session.segments) {
                val start = maxOf(segment.startAt, from)
                val end = minOf(segment.endAt, to)
                if (end > start) sum = saturatedAdd(sum, end - start)
            }
            if (sum > 0L) result[session.subjectId] = saturatedAdd(result[session.subjectId] ?: 0L, sum)
        }
        return result
    }

    /** 区间内有任意有效 segment 即算一次，跨午夜仍只算一次。 */
    @JvmStatic
    fun sessionCount(sessions: List<FocusSession>, from: Long = MIN_MS, to: Long = MAX_MS): Int {
        if (from >= to) return 0
        return sessions.count { session ->
            session.segments.any { segment ->
                minOf(segment.endAt, to) > maxOf(segment.startAt, from)
            }
        }
    }

    @JvmStatic
    fun maxSessionMs(
        sessions: List<FocusSession>,
        from: Long = MIN_MS,
        to: Long = MAX_MS,
    ): Long {
        if (from >= to) return 0L
        var maximum = 0L
        for (session in sessions) {
            var sum = 0L
            for (segment in session.segments) {
                val start = maxOf(segment.startAt, from)
                val end = minOf(segment.endAt, to)
                if (end > start) sum = saturatedAdd(sum, end - start)
            }
            maximum = maxOf(maximum, sum)
        }
        return maximum
    }

    /** 逐 segment 按本地零点切分；同一天的所有片段合并，暂停间隙不会产生日桶。 */
    @JvmStatic
    fun dailyMs(
        sessions: List<FocusSession>,
        from: Long = MIN_MS,
        to: Long = MAX_MS,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Map<String, Long> {
        if (from >= to) return emptyMap()
        val buckets = linkedMapOf<String, Long>()
        for (session in sessions) {
            for (segment in session.segments) {
                var cursor = maxOf(segment.startAt, from)
                val limit = minOf(segment.endAt, to)
                while (cursor < limit) {
                    val date = localDate(cursor, zoneId)
                    val sliceEnd = minOf(limit, nextLocalMidnight(cursor, zoneId))
                    if (sliceEnd <= cursor) break
                    val key = date.toString()
                    buckets[key] = saturatedAdd(buckets[key] ?: 0L, sliceEnd - cursor)
                    cursor = sliceEnd
                }
            }
        }
        return buckets
    }

    @JvmStatic
    fun localDateKey(ms: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        localDate(ms, zoneId).toString()

    @JvmStatic
    fun monthKey(ms: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val date = localDate(ms, zoneId)
        return "%04d-%02d".format(date.year, date.monthValue)
    }

    @JvmStatic
    fun startOfLocalDay(ms: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        localDate(ms, zoneId).atStartOfDay(zoneId).toInstant().toEpochMilli()

    @JvmStatic
    fun startOfLocalDay(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    @JvmStatic
    fun nextLocalMidnight(ms: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        startOfLocalDay(localDate(ms, zoneId).plusDays(1), zoneId)

    @JvmStatic
    fun startOfLocalYear(year: Int, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        startOfLocalDay(LocalDate.of(year, 1, 1), zoneId)

    @JvmStatic
    fun endOfLocalYear(year: Int, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        startOfLocalYear(year + 1, zoneId)

    /** 今天有记录则从今天起算；只有昨天有则从昨天起算；使用 LocalDate，兼容夏令时。 */
    @JvmStatic
    fun streakDays(
        daily: Map<String, Long>,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Int {
        val today = localDate(now, zoneId)
        val anchor = when {
            (daily[today.toString()] ?: 0L) > 0L -> today
            (daily[today.minusDays(1).toString()] ?: 0L) > 0L -> today.minusDays(1)
            else -> return 0
        }
        var count = 0
        var cursor = anchor
        while ((daily[cursor.toString()] ?: 0L) > 0L) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    /** 12 个月，索引 0 为 1 月。 */
    @JvmStatic
    fun monthlyMs(daily: Map<String, Long>, year: Int): List<Long> {
        val result = LongArray(12)
        for ((key, ms) in daily) {
            val date = parseDateKey(key) ?: continue
            if (date.year == year && ms > 0L) result[date.monthValue - 1] = saturatedAdd(result[date.monthValue - 1], ms)
        }
        return result.toList()
    }

    @JvmStatic
    fun dailySeries(
        daily: Map<String, Long>,
        days: Int,
        now: Long,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<DailyPoint> {
        if (days <= 0) return emptyList()
        val today = localDate(now, zoneId)
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = date.toString()
            DailyPoint(key, "${date.monthValue}/${date.dayOfMonth}", daily[key] ?: 0L)
        }
    }

    @JvmStatic
    fun sumSegmentsOf(sessions: List<FocusSession>): Long =
        sessions.sumOf { session -> session.segments.sumOf { segment -> segment.durationMs } }

    @JvmStatic
    fun dailyStats(
        sessions: List<FocusSession>,
        date: LocalDate,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): DailyStats {
        val from = startOfLocalDay(date, zoneId)
        val to = startOfLocalDay(date.plusDays(1), zoneId)
        val subjects = subjectMs(sessions, from, to, )
        return DailyStats(
            date = date,
            totalMs = subjects.values.sum(),
            sessionCount = sessionCount(sessions, from, to),
            subjectMs = subjects,
            effectiveHours = LevelCalculator.totalEffectiveHours(
                subjects.mapValues { it.value / MS_PER_HOUR }, config.subjects, config.overTargetRate,
            ),
        )
    }

    @JvmStatic
    fun monthlyStats(
        sessions: List<FocusSession>,
        year: Int,
        month: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): MonthlyStats {
        require(month in 1..12) { "month must be in 1..12" }
        val from = startOfLocalDay(LocalDate.of(year, month, 1), zoneId)
        val toMonth = if (month == 12) LocalDate.of(year + 1, 1, 1) else LocalDate.of(year, month + 1, 1)
        val to = startOfLocalDay(toMonth, zoneId)
        return MonthlyStats(year, month, totalMs(sessions, from, to), sessionCount(sessions, from, to))
    }

    @JvmStatic
    fun yearlyMs(
        sessions: List<FocusSession>,
        year: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long = totalMs(sessions, startOfLocalYear(year, zoneId), endOfLocalYear(year, zoneId))

    @JvmStatic
    fun yearlyMonthlyMs(
        sessions: List<FocusSession>,
        year: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<Long> {
        val daily = dailyMs(sessions, startOfLocalYear(year, zoneId), endOfLocalYear(year, zoneId), zoneId)
        return monthlyMs(daily, year)
    }

    @JvmStatic
    fun heatmap(
        sessions: List<FocusSession>,
        year: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): YearHeatmap {
        val firstDay = LocalDate.of(year, 1, 1)
        val daily = dailyMs(sessions, startOfLocalYear(year, zoneId), endOfLocalYear(year, zoneId), zoneId)
        val daysInYear = (LocalDate.of(year + 1, 1, 1).toEpochDay() - firstDay.toEpochDay()).toInt()
        return YearHeatmap(
            year = year,
            firstDayOffset = (firstDay.dayOfWeek.value + 6) % 7,
            daysInYear = daysInYear,
            dailyMs = (0 until daysInYear).map { daily[firstDay.plusDays(it.toLong()).toString()] ?: 0L },
        )
    }

    /**
     * 今日新增有效经验 = F(累计到 now) - F(累计到今日零点)，逐科折算后再相减。
     * 不能直接对今日原始时长套折算率，否则跨越单科目标时会算错。
     */
    @JvmStatic
    fun todayEffectiveHours(
        sessions: List<FocusSession>,
        now: Long,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Double {
        val todayStart = startOfLocalDay(now, zoneId)
        val before = subjectMs(sessions, MIN_MS, todayStart)
        val after = subjectMs(sessions, MIN_MS, now)
        return config.subjects.sumOf { subject ->
            val beforeHours = (before[subject.id] ?: 0L) / MS_PER_HOUR
            val afterHours = (after[subject.id] ?: 0L) / MS_PER_HOUR
            LevelCalculator.effectiveSubjectHours(afterHours, subject.targetHours, config.overTargetRate) -
                LevelCalculator.effectiveSubjectHours(beforeHours, subject.targetHours, config.overTargetRate)
        }
    }

    /** 备考总览：默认统计全部历史；目标等级不受热力图切换年份影响。 */
    @JvmStatic
    fun studyStats(
        sessions: List<FocusSession>,
        now: Long,
        config: PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG,
        from: Long = MIN_MS,
        to: Long = MAX_MS,
        zoneId: ZoneId = ZoneId.systemDefault(),
        seriesDays: Int = 30,
        heatmapYear: Int = localDate(now, zoneId).year,
    ): StudyStats {
        val total = totalMs(sessions, from, to)
        val count = sessionCount(sessions, from, to)
        val rawBySubject = subjectMs(sessions, from, to)
        val daily = dailyMs(sessions, from, to, zoneId)
        val todayStart = startOfLocalDay(now, zoneId)
        val todayEnd = minOf(nextLocalMidnight(now, zoneId), now)
        val todaySubjects = subjectMs(sessions, todayStart, todayEnd)
        val effective = LevelCalculator.totalEffectiveHours(
            rawBySubject.mapValues { it.value / MS_PER_HOUR }, config.subjects, config.overTargetRate,
        )
        val levelProgress = LevelCalculator.progressFor(effective, config)
        val subjectStats = config.subjects.sortedBy { it.order }.map { subject ->
            val rawMs = rawBySubject[subject.id] ?: 0L
            val rawHours = rawMs / MS_PER_HOUR
            SubjectStat(
                subjectId = subject.id,
                name = subject.name,
                color = subject.color,
                rawMs = rawMs,
                rawHours = rawHours,
                targetHours = subject.targetHours,
                effectiveHours = LevelCalculator.effectiveSubjectHours(
                    rawHours, subject.targetHours, config.overTargetRate,
                ),
                targetPercent = if (subject.targetHours > 0.0) (rawHours / subject.targetHours).coerceIn(0.0, 1.0) else 0.0,
                todayMs = todaySubjects[subject.id] ?: 0L,
            )
        }
        return StudyStats(
            totalMs = total,
            sessionCount = count,
            avgMs = if (count > 0) total / count else 0L,
            maxSessionMs = maxSessionMs(sessions, from, to),
            streakDays = streakDays(daily, now, zoneId),
            effectiveHours = effective,
            rawHoursTotal = total / MS_PER_HOUR,
            level = levelProgress.level,
            levelProgress = levelProgress,
            targetProgress = if (config.totalTargetHours > 0.0)
                (effective / config.totalTargetHours).coerceIn(0.0, 1.0) else 0.0,
            daysToTarget = ChronoUnit.DAYS.between(localDate(now, zoneId), config.targetDate),
            subjectStats = subjectStats,
            dailySeries = dailySeries(daily, seriesDays, now, zoneId),
            todayMs = totalMs(sessions, todayStart, todayEnd),
            todayCount = sessionCount(sessions, todayStart, todayEnd),
            todayEffectiveHours = todayEffectiveHours(sessions, now, config, zoneId),
            heatmap = heatmap(sessions, heatmapYear, zoneId),
        )
    }

    @JvmStatic
    fun weekdayLabel(ms: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        WEEKDAYS[localDate(ms, zoneId).dayOfWeek.value % 7]

    @JvmStatic
    fun daysBetween(startMs: Long, endMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): Long =
        ChronoUnit.DAYS.between(localDate(startMs, zoneId), localDate(endMs, zoneId))

    private fun localDate(ms: Long, zoneId: ZoneId): LocalDate =
        java.time.Instant.ofEpochMilli(ms).atZone(zoneId).toLocalDate()

    private fun parseDateKey(key: String): LocalDate? {
        if (key.length != 10 || key[4] != '-' || key[7] != '-') return null
        return try {
            val year = key.substring(0, 4).toInt()
            val month = key.substring(5, 7).toInt()
            val day = key.substring(8, 10).toInt()
            LocalDate.of(year, month, day).also { if (it.toString() != key) return null }
        } catch (_: RuntimeException) {
            null
        }
    }

    private fun saturatedAdd(a: Long, b: Long): Long =
        if (b > 0L && a > Long.MAX_VALUE - b) Long.MAX_VALUE else a + b
}
