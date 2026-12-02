package com.yl.focus.timer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IslandNotificationHelperTest {
    @Test
    fun `detectVendor matches Chinese OEM brands`() {
        assertEquals(OemIslandVendor.XIAOMI, IslandNotificationHelper.detectVendor("Xiaomi", "Xiaomi"))
        assertEquals(OemIslandVendor.XIAOMI, IslandNotificationHelper.detectVendor("Xiaomi", "Redmi"))
        assertEquals(OemIslandVendor.XIAOMI, IslandNotificationHelper.detectVendor("Xiaomi", "POCO"))
        assertEquals(OemIslandVendor.OPPO, IslandNotificationHelper.detectVendor("OPPO", "OPPO"))
        assertEquals(OemIslandVendor.OPPO, IslandNotificationHelper.detectVendor("OnePlus", "OnePlus"))
        assertEquals(OemIslandVendor.OPPO, IslandNotificationHelper.detectVendor("realme", "realme"))
        assertEquals(OemIslandVendor.VIVO, IslandNotificationHelper.detectVendor("vivo", "vivo"))
        assertEquals(OemIslandVendor.VIVO, IslandNotificationHelper.detectVendor("vivo", "iQOO"))
        assertEquals(OemIslandVendor.HONOR, IslandNotificationHelper.detectVendor("HONOR", "HONOR"))
        assertEquals(OemIslandVendor.ANDROID_LIVE, IslandNotificationHelper.detectVendor("Google", "google"))
    }

    @Test
    fun `xiaomi focus param keeps fallback and island payload`() {
        val json = IslandNotificationHelper.buildXiaomiFocusParamJson(
            title = "数学一",
            content = "专注中",
            ticker = "数学一 24:59",
            isPaused = false,
            isPomodoro = true,
            nowMs = 1_000L,
            targetEpochMs = 1_501_000L,
            totalDurationMs = 1_500_000L,
        )

        assertTrue(json.contains("\"param_v2\""))
        assertTrue(json.contains("\"filterWhenNoPermission\":false"))
        assertTrue(json.contains("\"param_island\""))
        assertTrue(json.contains("\"timerType\":-1"))
        assertTrue(json.contains("\"timerTotal\":1500000"))
        assertTrue(json.contains("数学一"))
    }

    @Test
    fun `xiaomi timer type reflects pause and mode`() {
        fun param(paused: Boolean, pomodoro: Boolean) = IslandNotificationHelper.buildXiaomiFocusParamJson(
            title = "t",
            content = "c",
            ticker = "k",
            isPaused = paused,
            isPomodoro = pomodoro,
            nowMs = 0L,
            targetEpochMs = 0L,
            totalDurationMs = 0L,
        )

        assertTrue(param(paused = true, pomodoro = true).contains("\"timerType\":-2"))
        assertTrue(param(paused = false, pomodoro = false).contains("\"timerType\":1"))
        assertTrue(param(paused = true, pomodoro = false).contains("\"timerType\":2"))
        assertTrue(param(paused = false, pomodoro = true).contains("\"timerType\":-1"))
    }

    @Test
    fun `xiaomi json escapes quotes in subject names`() {
        val json = IslandNotificationHelper.buildXiaomiFocusParamJson(
            title = "a\"b",
            content = "c",
            ticker = "k",
            isPaused = false,
            isPomodoro = false,
            nowMs = 0L,
            targetEpochMs = 0L,
            totalDurationMs = 0L,
        )
        assertTrue(json.contains("a\\\"b"))
    }
}
