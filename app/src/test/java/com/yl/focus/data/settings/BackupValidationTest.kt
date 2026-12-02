package com.yl.focus.data.settings

import com.yl.focus.core.FocusSegment
import com.yl.focus.core.FocusSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupValidationTest {
    private val session = FocusSession(
        id = "session-1",
        subjectId = "math1",
        startedAt = 1_000L,
        endedAt = 2_000L,
        activeMs = 1_000L,
        endReason = "manual",
        segments = listOf(FocusSegment(1_000L, 2_000L)),
        createdAt = 2_000L,
    )

    @Test
    fun `identical duplicate sessions and segments are removed`() {
        val duplicateSegmentSession = session.copy(
            segments = listOf(session.segments.single(), session.segments.single()),
        )
        val result = BackupData(
            planner = SettingsRepository.defaultPlanner(),
            appearance = AppearancePrefs(),
            sessions = listOf(session, duplicateSegmentSession),
        ).validated()

        assertEquals(1, result.sessions.size)
        assertEquals(1, result.sessions.single().segments.size)
    }

    @Test
    fun `conflicting duplicate session IDs are rejected`() {
        val conflict = session.copy(activeMs = 500L)
        assertThrows(BackupFormatException::class.java) {
            BackupData(
                planner = SettingsRepository.defaultPlanner(),
                appearance = AppearancePrefs(),
                sessions = listOf(session, conflict),
            ).validated()
        }
    }

    @Test
    fun `unknown subject IDs are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupData(
                planner = SettingsRepository.defaultPlanner(),
                appearance = AppearancePrefs(),
                sessions = listOf(session.copy(subjectId = "missing")),
            ).validated()
        }
    }

    @Test
    fun `segments must have positive duration`() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupData(
                planner = SettingsRepository.defaultPlanner(),
                appearance = AppearancePrefs(),
                sessions = listOf(session.copy(segments = listOf(FocusSegment(1_500L, 1_500L)))),
            ).validated()
        }
    }

    @Test
    fun `segments must remain inside the session interval`() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupData(
                planner = SettingsRepository.defaultPlanner(),
                appearance = AppearancePrefs(),
                sessions = listOf(session.copy(segments = listOf(FocusSegment(900L, 1_500L)))),
            ).validated()
        }
    }
}
