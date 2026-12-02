package com.yl.focus.timer

import android.annotation.SuppressLint
import android.content.Context
import com.yl.focus.core.FocusSegment
import com.yl.focus.core.TimerMode
import org.json.JSONArray
import org.json.JSONObject

data class ActiveSnapshot(
    val sessionId: String,
    val subjectId: String,
    val subjectName: String = "",
    val mode: TimerMode = TimerMode.STOPWATCH,
    val targetDurationMs: Long = 0L,
    val isPaused: Boolean = false,
    val startedAt: Long,
    val currentRunStartAt: Long,
    val completedSegments: List<FocusSegment>,
    val checkpointAt: Long,
    val savedSegments: List<FocusSegment>,
)

// Checkpoints use commit() intentionally: the write must be durable before the timer continues.
@SuppressLint("ApplySharedPref")
class TimerStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("yl_app_pref", Context.MODE_PRIVATE)

    @Synchronized
    fun save(snapshot: ActiveSnapshot) {
        val completed = JSONArray()
        snapshot.completedSegments.forEach { completed.put(segmentJson(it)) }
        val saved = JSONArray()
        snapshot.savedSegments.forEach { saved.put(segmentJson(it)) }
        val json = JSONObject()
            .put("sessionId", snapshot.sessionId)
            .put("subjectId", snapshot.subjectId)
            .put("subjectName", snapshot.subjectName)
            .put("mode", snapshot.mode.name)
            .put("targetDurationMs", snapshot.targetDurationMs)
            .put("state", if (snapshot.isPaused) "paused" else "running")
            .put("startedAt", snapshot.startedAt)
            .put("currentRunStartAt", snapshot.currentRunStartAt)
            .put("completedSegments", completed)
            .put("checkpointAt", snapshot.checkpointAt)
            .put("savedActiveMs", snapshot.savedSegments.sumOf { (it.endAt - it.startAt).coerceAtLeast(0) })
            .put("savedSegments", saved)
        prefs.edit().putString(KEY_ACTIVE_SESSION, json.toString()).commit()
    }

    @Synchronized
    fun load(): ActiveSnapshot? {
        val raw = prefs.getString(KEY_ACTIVE_SESSION, null) ?: return null
        return try {
            val json = JSONObject(raw)
            val id = json.getString("sessionId")
            val rawMode = json.optString("mode", TimerMode.STOPWATCH.name)
            val mode = TimerMode.entries.firstOrNull { it.name == rawMode } ?: TimerMode.STOPWATCH
            if (id.isBlank()) null else ActiveSnapshot(
                sessionId = id,
                subjectId = json.getString("subjectId"),
                subjectName = json.optString("subjectName", ""),
                mode = mode,
                targetDurationMs = json.optLong("targetDurationMs", 0L),
                isPaused = json.optString("state", "running") == "paused",
                startedAt = json.getLong("startedAt"),
                currentRunStartAt = json.optLong("currentRunStartAt"),
                completedSegments = json.optJSONArray("completedSegments").toSegments(),
                checkpointAt = json.getLong("checkpointAt"),
                savedSegments = json.optJSONArray("savedSegments").toSegments(),
            )
        } catch (_: Exception) {
            clear()
            null
        }
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove(KEY_ACTIVE_SESSION).commit()
    }

    private fun JSONArray?.toSegments(): List<FocusSegment> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { index ->
            try {
                val item = getJSONObject(index)
                FocusSegment(item.getLong("startAt"), item.getLong("endAt"))
            } catch (_: Exception) { null }
        }.filter { it.endAt > it.startAt }
    }

    private fun segmentJson(segment: FocusSegment) = JSONObject()
        .put("startAt", segment.startAt).put("endAt", segment.endAt)

    companion object { const val KEY_ACTIVE_SESSION = "active_session_v1" }
}
