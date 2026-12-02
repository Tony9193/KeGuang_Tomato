package com.yl.focus.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DurationFormatterTest {
    @Test
    fun `hms has unbounded hours and pads fields`() {
        assertEquals("00:00:00", DurationFormatter.formatHms(0L))
        assertEquals("00:00:00", DurationFormatter.formatHms(-1000L))
        assertEquals("01:02:03", DurationFormatter.formatHms(3_723_000L))
        assertEquals("100:00:00", DurationFormatter.formatHms(360_000_000L))
    }

    @Test
    fun `timer clock hides hours until one hour elapsed`() {
        assertEquals("00:00", DurationFormatter.formatTimerClock(0L))
        assertEquals("01:05", DurationFormatter.formatTimerClock(65_000L))
        assertEquals("59:59", DurationFormatter.formatTimerClock(3_599_000L))
        assertEquals("01:01:01", DurationFormatter.formatTimerClock(3_661_000L))
    }

    @Test
    fun `countdown clock rounds partial seconds up`() {
        assertEquals("00:00", DurationFormatter.formatCountdownClock(0L))
        assertEquals("00:00", DurationFormatter.formatCountdownClock(-500L))
        assertEquals("00:01", DurationFormatter.formatCountdownClock(500L))
        assertEquals("25:00", DurationFormatter.formatCountdownClock(25 * 60_000L))
        assertEquals("01:00:01", DurationFormatter.formatCountdownClock(3_600_100L))
    }

    @Test
    fun `human duration omits zero units and truncates seconds`() {
        assertEquals("0 秒", DurationFormatter.formatDurationHuman(0L))
        assertEquals("12 秒", DurationFormatter.formatDurationHuman(12_999L))
        assertEquals("45 分", DurationFormatter.formatDurationHuman(2_700_000L))
        assertEquals("1 小时", DurationFormatter.formatDurationHuman(3_600_000L))
        assertEquals("1 小时 20 分", DurationFormatter.formatDurationHuman(4_800_000L))
        assertEquals("100 小时 2 分", DurationFormatter.formatDurationHuman(360_120_000L))
    }

    @Test
    fun `today duration handles empty minute hour and day boundaries`() {
        assertEquals("", DurationFormatter.formatTodayDuration(0L))
        assertEquals("", DurationFormatter.formatTodayDuration(-1000L))
        assertEquals("<1 分", DurationFormatter.formatTodayDuration(20_000L))
        assertEquals("<1 分", DurationFormatter.formatTodayDuration(59_999L))
        assertEquals("1 分", DurationFormatter.formatTodayDuration(60_000L))
        assertEquals("59 分", DurationFormatter.formatTodayDuration(3_599_000L))
        assertEquals("1 小时", DurationFormatter.formatTodayDuration(3_600_000L))
        assertEquals("1 小时 20 分", DurationFormatter.formatTodayDuration(4_800_000L))
        assertEquals("25 小时", DurationFormatter.formatTodayDuration(90_000_000L))
    }

    @Test
    fun `hours formats avoid showing small nonzero totals as zero`() {
        assertEquals("0 h", DurationFormatter.formatHoursOfMs(0L))
        assertEquals("<0.1 h", DurationFormatter.formatHoursOfMs(60_000L))
        assertEquals("6.1 h", DurationFormatter.formatHoursOfMs(21_960_000L))
        assertEquals("123 h", DurationFormatter.formatHoursOfMs(442_800_000L))
        assertEquals("<0.01 h", DurationFormatter.formatHoursPrecise(0.001))
        assertEquals("0.02 h", DurationFormatter.formatHoursPrecise(0.02))
        assertEquals("6.1 h", DurationFormatter.formatHoursPrecise(6.1))
        assertEquals("1.0 h", DurationFormatter.formatHours(1.0))
        assertEquals("123 h", DurationFormatter.formatHours(123.0))
        assertEquals("0 h", DurationFormatter.formatHours(Double.NaN))
    }
}
