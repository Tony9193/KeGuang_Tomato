package com.yl.focus.core

import java.util.Locale
import kotlin.math.floor

/** 纯展示格式，不依赖 Android Context 或资源文件。 */
object DurationFormatter {
    private const val MS_PER_SECOND = 1_000L
    private const val MS_PER_MINUTE = 60_000L
    private const val MS_PER_HOUR = 3_600_000L

    @JvmStatic
    fun formatHms(totalMs: Long): String {
        val seconds = safeSeconds(totalMs)
        return String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)
    }

    /** 正计时表盘展示：不足 1 小时显示 MM:SS，满 1 小时显示 HH:MM:SS。 */
    @JvmStatic
    fun formatTimerClock(totalMs: Long): String {
        val seconds = safeSeconds(totalMs)
        val hours = seconds / 3600
        val minutes = seconds / 60 % 60
        val secs = seconds % 60
        return if (hours > 0) {
            String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format(Locale.ROOT, "%02d:%02d", minutes, secs)
        }
    }

    /** 倒计时表盘展示：剩余不足整秒时向上取整，避免刚启动即跳秒或在还剩 0.9 秒时提前显示 00:00。 */
    @JvmStatic
    fun formatCountdownClock(remainingMs: Long): String {
        if (remainingMs <= 0L) return "00:00"
        val ceilSeconds = (remainingMs + MS_PER_SECOND - 1L) / MS_PER_SECOND
        val hours = ceilSeconds / 3600
        val minutes = ceilSeconds / 60 % 60
        val secs = ceilSeconds % 60
        return if (hours > 0) {
            String.format(Locale.ROOT, "%02d:%02d:%02d", hours, minutes, secs)
        } else {
            String.format(Locale.ROOT, "%02d:%02d", minutes, secs)
        }
    }

    @JvmStatic
    fun formatDurationHuman(totalMs: Long): String {
        val seconds = safeSeconds(totalMs)
        val hours = seconds / 3600
        val minutes = seconds / 60 % 60
        return when {
            hours > 0 -> if (minutes > 0) "$hours 小时 $minutes 分" else "$hours 小时"
            minutes > 0 -> "$minutes 分"
            else -> "${seconds % 60} 秒"
        }
    }

    @JvmStatic
    fun formatHours(hours: Double): String {
        if (!hours.isFinite() || hours <= 0.0) return "0 h"
        return if (hours < 10.0) String.format(Locale.ROOT, "%.1f h", hours)
        else String.format(Locale.ROOT, "%.0f h", hours)
    }

    @JvmStatic
    fun formatHoursOfMs(totalMs: Long): String {
        if (totalMs <= 0) return "0 h"
        val hours = totalMs.toDouble() / MS_PER_HOUR
        return when {
            hours < 0.1 -> "<0.1 h"
            hours < 10.0 -> String.format(Locale.ROOT, "%.1f h", hours)
            else -> String.format(Locale.ROOT, "%.0f h", hours)
        }
    }

    @JvmStatic
    fun formatHoursPrecise(hours: Double): String {
        if (!hours.isFinite() || hours <= 0.0) return "0 h"
        return when {
            hours < 0.005 -> "<0.01 h"
            hours < 0.1 -> String.format(Locale.ROOT, "%.2f h", hours)
            else -> String.format(Locale.ROOT, "%.1f h", hours)
        }
    }

    /** 今日时长：不展示 0；不足一分钟显示 <1 分；满 60 分进位为小时。 */
    @JvmStatic
    fun formatTodayDuration(totalMs: Long): String {
        if (totalMs <= 0) return ""
        val seconds = safeSeconds(totalMs)
        val hours = seconds / 3600
        val minutes = seconds / 60 % 60
        return when {
            hours > 0 -> if (minutes > 0) "$hours 小时 $minutes 分" else "$hours 小时"
            minutes > 0 -> "$minutes 分"
            else -> "<1 分"
        }
    }

    private fun safeSeconds(totalMs: Long): Long =
        if (totalMs <= 0) 0L else totalMs / MS_PER_SECOND
}
