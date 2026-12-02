package com.yl.focus.data

import com.yl.focus.core.FocusSegment
import com.yl.focus.core.FocusSession
import com.yl.focus.data.db.FocusDao
import com.yl.focus.data.db.FocusSegmentEntity
import com.yl.focus.data.db.FocusSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusRepository(private val dao: FocusDao) {
    fun observeSessions(): Flow<List<FocusSession>> = dao.observeSessions().map { rows ->
        rows.map { row ->
            FocusSession(
                id = row.session.id,
                subjectId = row.session.subjectId,
                startedAt = row.session.startedAt,
                endedAt = row.session.endedAt,
                activeMs = row.session.activeMs,
                endReason = row.session.endReason,
                segments = row.segments.sortedBy { it.sequenceNo }.map {
                    FocusSegment(it.startAt, it.endAt)
                },
                createdAt = row.session.createdAt,
            )
        }
    }

    suspend fun insertSession(session: FocusSession) {
        dao.insertSessionWithSegments(
            FocusSessionEntity(
                session.id, session.subjectId, session.startedAt, session.endedAt,
                session.activeMs, session.endReason, session.createdAt,
            ),
            session.segments.mapIndexed { index, segment ->
                FocusSegmentEntity(session.id, index, segment.startAt, segment.endAt)
            },
        )
    }

    suspend fun exists(sessionId: String): Boolean = dao.exists(sessionId)

    suspend fun getAllSessions(): List<FocusSession> = dao.getAllSessions().map { row ->
        FocusSession(
            id = row.session.id,
            subjectId = row.session.subjectId,
            startedAt = row.session.startedAt,
            endedAt = row.session.endedAt,
            activeMs = row.session.activeMs,
            endReason = row.session.endReason,
            segments = row.segments.sortedBy { it.sequenceNo }.map { FocusSegment(it.startAt, it.endAt) },
            createdAt = row.session.createdAt,
        )
    }
}
