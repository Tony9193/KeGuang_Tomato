package com.yl.focus.data.settings

import com.yl.focus.core.PlannerDefaults
import com.yl.focus.core.SubjectConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDefaultsTest {
    @Test
    fun `default planner matches required four subjects and values`() {
        val planner = SettingsRepository.defaultPlanner()

        assertEquals(
            listOf(
                SubjectConfig("math1", "数学一", 1100.0, "#35508F", 0),
                SubjectConfig("comm801", "801通信原理", 500.0, "#1F6C87", 1),
                SubjectConfig("english1", "英语一", 200.0, "#4C4691", 2),
                SubjectConfig("politics", "政治", 200.0, "#41587A", 3),
            ),
            planner.subjects,
        )
        assertEquals(2000.0, planner.totalTargetHours, 0.0)
        assertEquals(PlannerDefaults.TARGET_DATE_EPOCH_DAY, planner.targetDateEpochDay)
        assertEquals(1.25, planner.levelCurveExponent, 0.0)
        assertEquals(0.25, planner.overTargetRate, 0.0)
        assertEquals(100, planner.quoteLevel)
    }

    @Test
    fun `legacy default colors migrate case insensitively`() {
        val legacyColors = mapOf(
            "math1" to "#4568DC",
            "comm801" to "#238AAD",
            "english1" to "#7566C8",
            "politics" to "#526D96",
        )
        val currentColors = PlannerDefaults.SUBJECTS.associate { it.id to it.color }

        legacyColors.forEach { (subjectId, legacyColor) ->
            assertEquals(
                currentColors[subjectId],
                SettingsRepository.migrateLegacyDefaultColor(subjectId, legacyColor.lowercase()),
            )
        }
    }

    @Test
    fun `custom and unknown subject colors are preserved`() {
        assertEquals("#123456", SettingsRepository.migrateLegacyDefaultColor("math1", "#123456"))
        assertEquals("#4568DC", SettingsRepository.migrateLegacyDefaultColor("custom", "#4568DC"))
    }

    @Test
    fun `planner normalization migrates colors and sorts subjects`() {
        val planner = SettingsRepository.defaultPlanner().copy(
            subjects = listOf(
                SubjectConfig("politics", "政治", 200.0, "#526D96", 3),
                SubjectConfig("math1", "数学一", 1100.0, "#4568dc", 0),
            ),
        ).normalized()

        assertEquals(listOf("math1", "politics"), planner.subjects.map { it.id })
        assertEquals("#35508F", planner.subjects[0].color)
        assertEquals("#41587A", planner.subjects[1].color)
        assertFalse(planner.subjects[0].color.contains("4568"))
    }

    @Test
    fun `appearance normalization uppercases enums and clamps scales`() {
        val appearance = AppearancePrefs(
            style = " material_1 ",
            palettePreset = " teal_amber ",
            mode = " dark ",
            accentHex = "#abc",
            cornerScale = 9f,
            fontScale = 0.1f,
        ).normalized()

        assertEquals("MATERIAL_1", appearance.style)
        assertEquals("TEAL_AMBER", appearance.palettePreset)
        assertEquals("DARK", appearance.mode)
        assertEquals("#AABBCC", appearance.accentHex)
        assertEquals(1.5f, appearance.cornerScale, 0f)
        assertEquals(0.85f, appearance.fontScale, 0f)
        assertTrue(appearance.accentHex.startsWith("#"))
    }
}
