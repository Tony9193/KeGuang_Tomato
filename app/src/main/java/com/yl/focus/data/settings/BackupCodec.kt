package com.yl.focus.data.settings

import com.yl.focus.core.FocusSegment
import com.yl.focus.core.FocusSession
import com.yl.focus.core.PlannerConfig
import org.json.JSONArray
import org.json.JSONObject

const val BACKUP_FORMAT: String = "yl-focus-backup"
const val BACKUP_VERSION: Int = 1

data class BackupData(
    val planner: PlannerConfig,
    val appearance: AppearancePrefs,
    val sessions: List<FocusSession>,
)

class BackupFormatException(message: String, cause: Throwable? = null) :
    IllegalArgumentException(message, cause)

/**
 * Serializes all sessions, their segments and both settings groups into the versioned
 * `yl-focus-backup` JSON format. This function is pure: it does not read the clock or perform IO.
 */
fun serializeBackup(
    planner: PlannerConfig,
    appearance: AppearancePrefs,
    sessions: List<FocusSession>,
): String {
    val data = BackupData(planner, appearance, sessions).validated()
    val root = JSONObject().apply {
        put("format", BACKUP_FORMAT)
        put("version", BACKUP_VERSION)
        put("planner", plannerToJson(data.planner))
        put("appearance", appearanceToJson(data.appearance))
        put("sessions", sessionsToJson(data.sessions))
    }
    return root.toString(2)
}

/** Parses and validates a versioned backup, including subject references and duplicate records. */
fun parseBackup(json: String): BackupData {
    require(json.isNotBlank()) { "Backup is empty" }
    return try {
        val root = JSONObject(json)
        require(root.getString("format") == BACKUP_FORMAT) {
            "Unsupported backup format; expected $BACKUP_FORMAT"
        }
        require(root.getInt("version") == BACKUP_VERSION) {
            "Unsupported backup version ${root.getInt("version")}; expected $BACKUP_VERSION"
        }
        val planner = plannerFromJson(root.getJSONObject("planner")).normalized()
        val appearance = appearanceFromJson(root.getJSONObject("appearance")).normalized()
        val sessions = sessionsFromJson(root.getJSONArray("sessions"))
        BackupData(planner, appearance, sessions).validated()
    } catch (error: BackupFormatException) {
        throw error
    } catch (error: Exception) {
        throw BackupFormatException("Invalid backup: ${error.message ?: error.javaClass.simpleName}", error)
    }
}

/** Validates and normalizes data before serialization or import. */
fun BackupData.validated(): BackupData {
    val planner = planner.normalized()
    val appearance = appearance.normalized()
    val validSubjectIds = planner.subjects.mapTo(HashSet()) { it.id }
    val sessions = sessions.normalized(validSubjectIds)
    return BackupData(planner, appearance, sessions)
}

private fun sessionsToJson(sessions: List<FocusSession>): JSONArray = JSONArray().apply {
    sessions.forEach { session ->
        put(JSONObject().apply {
            put("id", session.id)
            put("subjectId", session.subjectId)
            put("startedAt", session.startedAt)
            put("endedAt", session.endedAt)
            put("activeMs", session.activeMs)
            put("endReason", session.endReason)
            put("createdAt", session.createdAt)
            put("segments", JSONArray().apply {
                session.segments.forEach { segment ->
                    put(JSONObject().apply {
                        put("startAt", segment.startAt)
                        put("endAt", segment.endAt)
                    })
                }
            })
        })
    }
}

private fun sessionsFromJson(json: JSONArray): List<FocusSession> = buildList {
    for (index in 0 until json.length()) {
        val item = json.getJSONObject(index)
        val segmentsJson = item.getJSONArray("segments")
        val segments = ArrayList<FocusSegment>(segmentsJson.length())
        for (segmentIndex in 0 until segmentsJson.length()) {
            val segment = segmentsJson.getJSONObject(segmentIndex)
            segments += FocusSegment(
                startAt = segment.getLong("startAt"),
                endAt = segment.getLong("endAt"),
            )
        }
        add(
            FocusSession(
                id = item.getString("id"),
                subjectId = item.getString("subjectId"),
                startedAt = item.getLong("startedAt"),
                endedAt = item.getLong("endedAt"),
                activeMs = item.getLong("activeMs"),
                endReason = item.getString("endReason"),
                segments = segments,
                createdAt = item.getLong("createdAt"),
            ),
        )
    }
}

private fun List<FocusSession>.normalized(validSubjectIds: Set<String>): List<FocusSession> {
    val uniqueSessions = LinkedHashMap<String, FocusSession>()
    forEach { raw ->
        val session = raw.normalized(validSubjectIds)
        val previous = uniqueSessions[session.id]
        when {
            previous == null -> uniqueSessions[session.id] = session
            previous != session -> throw BackupFormatException(
                "Conflicting duplicate session ID: ${session.id}",
            )
            // An identical repeated session is a duplicate and is intentionally skipped.
        }
    }
    return uniqueSessions.values.sortedWith(
        compareBy<FocusSession> { it.startedAt }.thenBy { it.createdAt }.thenBy { it.id },
    )
}

private fun FocusSession.normalized(validSubjectIds: Set<String>): FocusSession {
    val id = requireId(id, "session.id")
    val subjectId = requireId(subjectId, "session.subjectId")
    require(subjectId in validSubjectIds) { "Session $id references unknown subjectId: $subjectId" }
    require(startedAt >= 0L) { "Session $id has a negative startedAt" }
    require(endedAt >= startedAt) { "Session $id ends before it starts" }
    require(activeMs >= 0L) { "Session $id has negative activeMs" }
    require(createdAt >= 0L) { "Session $id has a negative createdAt" }
    val reason = endReason.trim()
    require(reason.isNotEmpty()) { "Session $id has an empty endReason" }

    val uniqueSegments = LinkedHashSet<FocusSegment>()
    segments.forEach { rawSegment ->
        val startAt = rawSegment.startAt
        val endAt = rawSegment.endAt
        require(startAt >= 0L) { "Session $id has a segment with negative startAt" }
        require(endAt > startAt) { "Session $id has a segment with non-positive duration" }
        require(startAt >= startedAt && endAt <= endedAt) {
            "Session $id has a segment outside its session interval"
        }
        uniqueSegments += FocusSegment(startAt, endAt)
    }
    return copy(
        id = id,
        subjectId = subjectId,
        endReason = reason,
        segments = uniqueSegments.sortedWith(compareBy({ it.startAt }, { it.endAt })),
    )
}
