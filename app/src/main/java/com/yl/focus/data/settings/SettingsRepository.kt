package com.yl.focus.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yl.focus.core.PlannerConfig
import com.yl.focus.core.PlannerDefaults
import com.yl.focus.core.SubjectConfig
import com.yl.focus.core.TimerMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.IOException
import java.time.LocalDate

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "yl_settings",
)

data class TimerPrefs(
    val mode: TimerMode = TimerMode.POMODORO,
    val pomodoroMinutes: Int = DEFAULT_POMODORO_MINUTES,
    val showHomeOverviewDetail: Boolean = false,
    val showSubjectProgress: Boolean = false,
    val enableSystemIsland: Boolean = true,
    val enableFloatingCapsule: Boolean = false,
) {
    companion object {
        const val DEFAULT_POMODORO_MINUTES = 25
        const val MIN_POMODORO_MINUTES = 5
        const val MAX_POMODORO_MINUTES = 180
        val PRESET_MINUTES = listOf(15, 25, 35, 45, 60, 90)
    }
}

/**
 * Single source of truth for planner and appearance preferences.
 *
 * The primary constructor accepts a [DataStore] so callers and tests can provide an isolated
 * store. Android callers normally use the [Context] constructor.
 */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.applicationContext.settingsDataStore)

    private val preferences: Flow<Preferences> = dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val planner: Flow<PlannerConfig> = preferences.map { stored ->
        decodePlanner(stored[PLANNER_KEY])
    }

    val appearance: Flow<AppearancePrefs> = preferences.map { stored ->
        decodeAppearance(stored[APPEARANCE_KEY])
    }

    val timerPrefs: Flow<TimerPrefs> = preferences.map { stored ->
        val rawMode = stored[TIMER_MODE_KEY]
        val mode = TimerMode.entries.firstOrNull { it.name == rawMode } ?: TimerMode.POMODORO
        val minutes = (stored[POMODORO_MINUTES_KEY] ?: TimerPrefs.DEFAULT_POMODORO_MINUTES)
            .coerceIn(TimerPrefs.MIN_POMODORO_MINUTES, TimerPrefs.MAX_POMODORO_MINUTES)
        TimerPrefs(
            mode = mode,
            pomodoroMinutes = minutes,
            showHomeOverviewDetail = stored[HOME_OVERVIEW_DETAIL_KEY] ?: false,
            showSubjectProgress = stored[HOME_SUBJECT_PROGRESS_KEY] ?: false,
            enableSystemIsland = stored[ENABLE_SYSTEM_ISLAND_KEY] ?: true,
            enableFloatingCapsule = stored[ENABLE_FLOATING_CAPSULE_KEY] ?: false,
        )
    }

    val subjectColors: Flow<Map<String, String>> = planner.map { config ->
        config.subjects.associate { subject -> subject.id to subject.color }
    }

    fun observePlanner(): Flow<PlannerConfig> = planner

    fun observeAppearance(): Flow<AppearancePrefs> = appearance

    suspend fun currentPlanner(): PlannerConfig = planner.first()

    suspend fun currentAppearance(): AppearancePrefs = appearance.first()

    suspend fun currentTimerPrefs(): TimerPrefs = timerPrefs.first()

    suspend fun updatePlanner(config: PlannerConfig) {
        val normalized = config.normalized()
        val encoded = plannerToJson(normalized).toString()
        dataStore.edit { preferences -> preferences[PLANNER_KEY] = encoded }
    }

    /** Updates all editable fields of an existing subject, or appends a new subject. */
    suspend fun updateSubject(subject: SubjectConfig) {
        val normalizedSubject = subject.normalized()
        dataStore.edit { preferences ->
            val current = decodePlanner(preferences[PLANNER_KEY])
            val subjects = current.subjects.toMutableList()
            val index = subjects.indexOfFirst { it.id == normalizedSubject.id }
            if (index >= 0) subjects[index] = normalizedSubject else subjects += normalizedSubject
            val updated = current.normalized(subjects.sortedBy { it.order })
            preferences[PLANNER_KEY] = plannerToJson(updated).toString()
        }
    }

    /** Updates only a subject's color while preserving every other planner field. */
    suspend fun updateSubject(subjectId: String, color: String) {
        val normalizedId = requireId(subjectId, "subjectId")
        val normalizedColor = normalizeHexColor(color)
        dataStore.edit { preferences ->
            val current = decodePlanner(preferences[PLANNER_KEY])
            val subjects = current.subjects.map { subject ->
                if (subject.id == normalizedId) subject.copy(color = normalizedColor) else subject
            }
            require(subjects.any { it.id == normalizedId }) { "Unknown subjectId: $normalizedId" }
            preferences[PLANNER_KEY] = plannerToJson(current.normalized(subjects)).toString()
        }
    }

    suspend fun updateSubjectColor(subjectId: String, color: String) =
        updateSubject(subjectId, color)

    /** Restores the four built-in subjects without changing totals, date, level or quote level. */
    suspend fun resetSubjects() {
        dataStore.edit { preferences ->
            val current = decodePlanner(preferences[PLANNER_KEY])
            val reset = current.copy(subjects = PlannerDefaults.SUBJECTS)
            preferences[PLANNER_KEY] = plannerToJson(reset.normalized()).toString()
        }
    }

    suspend fun updateAppearance(appearance: AppearancePrefs) {
        val encoded = appearanceToJson(appearance.normalized()).toString()
        dataStore.edit { preferences -> preferences[APPEARANCE_KEY] = encoded }
    }

    suspend fun resetAppearance() {
        val encoded = appearanceToJson(AppearancePrefs()).toString()
        dataStore.edit { preferences -> preferences[APPEARANCE_KEY] = encoded }
    }

    suspend fun updateTimerPrefs(mode: TimerMode, pomodoroMinutes: Int) {
        val clamped = pomodoroMinutes.coerceIn(
            TimerPrefs.MIN_POMODORO_MINUTES,
            TimerPrefs.MAX_POMODORO_MINUTES,
        )
        dataStore.edit { preferences ->
            preferences[TIMER_MODE_KEY] = mode.name
            preferences[POMODORO_MINUTES_KEY] = clamped
        }
    }

    suspend fun updateHomeDisplayPrefs(
        showOverviewDetail: Boolean? = null,
        showSubjectProgress: Boolean? = null,
    ) {
        dataStore.edit { preferences ->
            showOverviewDetail?.let { preferences[HOME_OVERVIEW_DETAIL_KEY] = it }
            showSubjectProgress?.let { preferences[HOME_SUBJECT_PROGRESS_KEY] = it }
        }
    }

    suspend fun updateIslandPrefs(
        enableSystemIsland: Boolean? = null,
        enableFloatingCapsule: Boolean? = null,
    ) {
        dataStore.edit { preferences ->
            enableSystemIsland?.let { preferences[ENABLE_SYSTEM_ISLAND_KEY] = it }
            enableFloatingCapsule?.let { preferences[ENABLE_FLOATING_CAPSULE_KEY] = it }
        }
    }

    /** Restores both preference groups atomically inside one DataStore transaction. */
    suspend fun restoreConfiguration(planner: PlannerConfig, appearance: AppearancePrefs) {
        val plannerJson = plannerToJson(planner.normalized()).toString()
        val appearanceJson = appearanceToJson(appearance.normalized()).toString()
        dataStore.edit { preferences ->
            preferences[PLANNER_KEY] = plannerJson
            preferences[APPEARANCE_KEY] = appearanceJson
        }
    }

    private fun decodePlanner(raw: String?): PlannerConfig {
        if (raw.isNullOrBlank()) return defaultPlanner()
        return try {
            plannerFromJson(JSONObject(raw)).normalized()
        } catch (_: Exception) {
            defaultPlanner()
        }
    }

    private fun decodeAppearance(raw: String?): AppearancePrefs {
        if (raw.isNullOrBlank()) return AppearancePrefs()
        return try {
            appearanceFromJson(JSONObject(raw)).normalized()
        } catch (_: Exception) {
            AppearancePrefs()
        }
    }

    companion object {
        private val PLANNER_KEY = stringPreferencesKey("planner_config_v1")
        private val APPEARANCE_KEY = stringPreferencesKey("appearance_settings_v1")
        private val TIMER_MODE_KEY = stringPreferencesKey("timer_mode_v1")
        private val POMODORO_MINUTES_KEY = intPreferencesKey("pomodoro_minutes_v1")
        private val HOME_OVERVIEW_DETAIL_KEY = booleanPreferencesKey("home_overview_detail_v1")
        private val HOME_SUBJECT_PROGRESS_KEY = booleanPreferencesKey("home_subject_progress_v1")
        private val ENABLE_SYSTEM_ISLAND_KEY = booleanPreferencesKey("enable_system_island_v1")
        private val ENABLE_FLOATING_CAPSULE_KEY = booleanPreferencesKey("enable_floating_capsule_v1")

        fun defaultPlanner(): PlannerConfig = PlannerDefaults.DEFAULT_PLANNER_CONFIG.copy(
            subjects = PlannerDefaults.SUBJECTS.map { it.copy() },
        )

        /**
         * Old built-in banner colors are treated as defaults and migrated to the current
         * deep-blue palette. Custom colors are preserved unchanged.
         */
        fun migrateLegacyDefaultColor(subjectId: String, color: String): String {
            val normalizedId = subjectId.trim()
            val legacy = LEGACY_DEFAULT_COLORS[normalizedId] ?: return color
            val current = PlannerDefaults.SUBJECTS.firstOrNull { it.id == normalizedId }?.color
                ?: return color
            return if (color.trim().equals(legacy, ignoreCase = true)) current else color
        }

        private val LEGACY_DEFAULT_COLORS = mapOf(
            "math1" to "#4568DC",
            "comm801" to "#238AAD",
            "english1" to "#7566C8",
            "politics" to "#526D96",
        )
    }
}

internal fun PlannerConfig.normalized(subjects: List<SubjectConfig> = this.subjects): PlannerConfig {
    require(subjects.isNotEmpty()) { "At least one subject is required" }
    val normalizedSubjects = subjects.map { it.normalized() }
    val ids = normalizedSubjects.map { it.id }
    require(ids.distinct().size == ids.size) { "Subject IDs must be unique" }
    val normalizedDate = try {
        LocalDate.ofEpochDay(targetDateEpochDay)
    } catch (_: RuntimeException) {
        throw IllegalArgumentException("targetDateEpochDay is outside the supported range")
    }
    return copy(
        subjects = normalizedSubjects.sortedBy { it.order },
        totalTargetHours = finiteDouble(totalTargetHours, "totalTargetHours").also {
            require(it >= 0.0) { "totalTargetHours must not be negative" }
        },
        targetDateEpochDay = normalizedDate.toEpochDay(),
        levelCurveExponent = finiteDouble(levelCurveExponent, "levelCurveExponent").also {
            require(it > 0.0) { "levelCurveExponent must be greater than zero" }
        },
        overTargetRate = finiteDouble(overTargetRate, "overTargetRate").also {
            require(it >= 0.0) { "overTargetRate must not be negative" }
        },
        quoteLevel = quoteLevel.also {
            require(it >= 0) { "quoteLevel must not be negative" }
        },
    )
}

internal fun SubjectConfig.normalized(): SubjectConfig = copy(
    id = requireId(id, "subject.id"),
    name = name.trim().also { require(it.isNotEmpty()) { "subject.name must not be blank" } },
    targetHours = finiteDouble(targetHours, "subject.targetHours").also {
        require(it >= 0.0) { "subject.targetHours must not be negative" }
    },
    color = normalizeHexColor(SettingsRepository.migrateLegacyDefaultColor(id.trim(), color)),
    order = order.also { require(it >= 0) { "subject.order must not be negative" } },
)

internal fun requireId(value: String, field: String): String = value.trim().also {
    require(it.isNotEmpty()) { "$field must not be blank" }
}
