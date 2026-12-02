package com.yl.focus.data.settings

import com.yl.focus.core.PlannerConfig
import com.yl.focus.core.SubjectConfig
import org.json.JSONArray
import org.json.JSONObject

internal fun plannerToJson(planner: PlannerConfig): JSONObject = JSONObject().apply {
    put("subjects", subjectsToJson(planner.subjects))
    put("totalTargetHours", planner.totalTargetHours)
    put("targetDateEpochDay", planner.targetDateEpochDay)
    put("levelCurveExponent", planner.levelCurveExponent)
    put("overTargetRate", planner.overTargetRate)
    put("quoteLevel", planner.quoteLevel)
}

internal fun subjectsToJson(subjects: List<SubjectConfig>): JSONArray = JSONArray().apply {
    subjects.forEach { subject ->
        put(JSONObject().apply {
            put("id", subject.id)
            put("name", subject.name)
            put("targetHours", subject.targetHours)
            put("color", subject.color)
            put("order", subject.order)
        })
    }
}

internal fun plannerFromJson(json: JSONObject): PlannerConfig {
    val subjectsJson = json.getJSONArray("subjects")
    val subjects = ArrayList<SubjectConfig>(subjectsJson.length())
    for (index in 0 until subjectsJson.length()) {
        val item = subjectsJson.getJSONObject(index)
        subjects += SubjectConfig(
            id = item.getString("id"),
            name = item.getString("name"),
            targetHours = item.getDouble("targetHours"),
            color = item.getString("color"),
            order = item.getInt("order"),
        )
    }
    return PlannerConfig(
        subjects = subjects,
        totalTargetHours = json.getDouble("totalTargetHours"),
        targetDateEpochDay = json.getLong("targetDateEpochDay"),
        levelCurveExponent = json.getDouble("levelCurveExponent"),
        overTargetRate = json.getDouble("overTargetRate"),
        quoteLevel = json.getInt("quoteLevel"),
    )
}

internal fun appearanceToJson(appearance: AppearancePrefs): JSONObject = JSONObject().apply {
    put("style", appearance.style)
    put("mode", appearance.mode)
    put("accentHex", appearance.accentHex)
    put("cornerScale", appearance.cornerScale)
    put("fontScale", appearance.fontScale)
    put("reduceMotion", appearance.reduceMotion)
    put("reduceTransparency", appearance.reduceTransparency)
    put("dynamicColor", appearance.dynamicColor)
}

internal fun appearanceFromJson(json: JSONObject): AppearancePrefs = AppearancePrefs(
    style = json.optString("style", AppearancePrefs.DEFAULT_STYLE),
    mode = json.optString("mode", AppearancePrefs.DEFAULT_MODE),
    accentHex = json.optString("accentHex", AppearancePrefs.DEFAULT_ACCENT_HEX),
    cornerScale = json.optDouble("cornerScale", 1.0).toFloat(),
    fontScale = json.optDouble("fontScale", 1.0).toFloat(),
    reduceMotion = json.optBoolean("reduceMotion", false),
    reduceTransparency = json.optBoolean("reduceTransparency", false),
    dynamicColor = json.optBoolean("dynamicColor", false),
)
