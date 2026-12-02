package com.yl.focus.timer

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import com.yl.focus.R
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.TimerMode
import java.util.Locale

enum class OemIslandVendor(val displayName: String) {
    XIAOMI("小米澎湃焦点通知 / 灵动岛"),
    OPPO("OPPO / 一加流体云"),
    VIVO("vivo 原子岛"),
    HONOR("荣耀灵动胶囊"),
    ANDROID_LIVE("Android 实时活动胶囊"),
}

object IslandNotificationHelper {
    private const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"
    private const val EXTRA_SHORT_CRITICAL_TEXT = "android.shortCriticalText"
    private const val XIAOMI_ICON_KEY = "miui.focus.pic_timer"

    @JvmStatic
    fun detectVendor(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty(),
    ): OemIslandVendor {
        val combined = "${manufacturer.lowercase(Locale.ROOT)} ${brand.lowercase(Locale.ROOT)}"
        return when {
            "xiaomi" in combined || "redmi" in combined || "poco" in combined -> OemIslandVendor.XIAOMI
            "oppo" in combined || "oneplus" in combined || "realme" in combined -> OemIslandVendor.OPPO
            "vivo" in combined || "iqoo" in combined -> OemIslandVendor.VIVO
            "honor" in combined -> OemIslandVendor.HONOR
            else -> OemIslandVendor.ANDROID_LIVE
        }
    }

    /**
     * Builds Xiaomi HyperOS OS2/OS3/OS4 `miui.focus.param` JSON without depending on Android
     * `JSONObject` stubs so it is deterministic and 100% testable in pure JVM unit tests.
     *
     * `filterWhenNoPermission` is explicitly `false` so unwhitelisted builds always retain the
     * standard ongoing notification gracefully.
     */
    @JvmStatic
    fun buildXiaomiFocusParamJson(
        title: String,
        content: String,
        ticker: String,
        isPaused: Boolean,
        isPomodoro: Boolean,
        nowMs: Long,
        targetEpochMs: Long,
        totalDurationMs: Long,
        iconKey: String = XIAOMI_ICON_KEY,
    ): String {
        val timerType = when {
            isPomodoro && !isPaused -> -1
            isPomodoro && isPaused -> -2
            !isPomodoro && !isPaused -> 1
            else -> 2
        }
        val safeTitle = escapeJson(title)
        val safeContent = escapeJson(content)
        val safeTicker = escapeJson(ticker)
        val safeIcon = escapeJson(iconKey)
        val totalField = if (totalDurationMs > 0L) ""","timerTotal":$totalDurationMs""" else ""
        val timerJson =
            """{"timerType":$timerType,"timerWhen":$targetEpochMs,"timerSystemCurrent":$nowMs$totalField}"""
        val picJson = """{"type":1,"pic":"$safeIcon"}"""

        return buildString(512) {
            append("""{"param_v2":{""")
            append(""""protocol":1,""")
            append(""""business":"focus_timer",""")
            append(""""ticker":"$safeTicker",""")
            append(""""enableFloat":false,""")
            append(""""updatable":true,""")
            append(""""filterWhenNoPermission":false,""")
            append(""""timerInfo":$timerJson,""")
            append(""""param_island":{""")
            append(""""islandProperty":1,""")
            append(""""bigIslandArea":{""")
            append(""""imageTextInfoLeft":{"type":1,"picInfo":$picJson,"textInfo":{"title":"$safeTitle","content":"$safeContent"}},""")
            append(""""sameWidthDigitInfo":{"timerInfo":$timerJson}""")
            append("""},""")
            append(""""smallIslandArea":{"picInfo":$picJson}""")
            append("""},""")
            append(""""baseInfo":{"type":2,"title":"$safeTitle","content":"$safeContent"}""")
            append("""}}""")
        }
    }

    fun buildOngoingNotification(
        context: Context,
        channelId: String,
        timer: RunningTimer,
        nowMs: Long,
        enableSystemIsland: Boolean,
        contentIntent: PendingIntent,
        togglePauseIntent: PendingIntent,
        finishIntent: PendingIntent,
    ): Notification {
        val subjectLabel = timer.subjectName.ifBlank { timer.subjectId }
        val isPomodoro = timer.mode == TimerMode.POMODORO
        val elapsedMs = timer.elapsedAt(nowMs)
        val remainingMs = timer.remainingAt(nowMs)

        val title = if (timer.isPaused) {
            "已暂停 · $subjectLabel"
        } else {
            "专注中 · $subjectLabel"
        }
        val text = when {
            timer.isPaused -> "已累计 ${DurationFormatter.formatTimerClock(elapsedMs)}"
            isPomodoro -> {
                val mins = (timer.targetDurationMs / 60_000L).coerceAtLeast(1L)
                "剩余 ${DurationFormatter.formatCountdownClock(remainingMs)} · 番茄 ${mins} 分钟"
            }
            else -> "已专注 ${DurationFormatter.formatTimerClock(elapsedMs)} · 正向计时"
        }
        val tickerClock = if (isPomodoro) {
            DurationFormatter.formatCountdownClock(remainingMs)
        } else {
            DurationFormatter.formatTimerClock(elapsedMs)
        }

        val chronometerTargetWhen = if (isPomodoro) {
            nowMs + remainingMs
        } else {
            nowMs - elapsedMs
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setTicker("$subjectLabel $tickerClock")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(contentIntent)
            .addAction(
                0,
                if (timer.isPaused) "继续" else "暂停",
                togglePauseIntent,
            )
            .addAction(
                0,
                "结算",
                finishIntent,
            )

        if (!timer.isPaused) {
            builder
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(isPomodoro)
                .setWhen(chronometerTargetWhen)
        } else {
            builder
                .setShowWhen(false)
                .setUsesChronometer(false)
        }

        if (enableSystemIsland) {
            runCatching {
                val extras = Bundle().apply {
                    // Android 16/17+ Live Updates & Honor MagicOS / ColorOS / OriginOS / HyperOS unified promotion
                    putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true)
                    if (timer.isPaused) {
                        putString(EXTRA_SHORT_CRITICAL_TEXT, "暂停")
                    }

                    when (detectVendor()) {
                        OemIslandVendor.XIAOMI -> {
                            val paramJson = buildXiaomiFocusParamJson(
                                title = subjectLabel,
                                content = if (timer.isPaused) "已暂停" else "专注中",
                                ticker = "$subjectLabel $tickerClock",
                                isPaused = timer.isPaused,
                                isPomodoro = isPomodoro,
                                nowMs = nowMs,
                                targetEpochMs = chronometerTargetWhen,
                                totalDurationMs = if (isPomodoro) timer.targetDurationMs else 0L,
                            )
                            putString("miui.focus.param", paramJson)
                            putBundle(
                                "miui.focus.pics",
                                Bundle().apply {
                                    putParcelable(
                                        XIAOMI_ICON_KEY,
                                        Icon.createWithResource(context, R.drawable.ic_notification),
                                    )
                                },
                            )
                        }
                        OemIslandVendor.VIVO -> {
                            putInt("notification.superx.operation", 1)
                            putBoolean("notification.superx.showNotify", true)
                            putInt("notification.superx.template", 1)
                            putParcelable("notification.superx.clickResp", contentIntent)
                            putString("notification.superx.scene", "focus_timer")
                            putBundle(
                                "notification.superx.baseInfos",
                                Bundle().apply {
                                    putParcelable(
                                        "notification.superx.baseInfos.icon",
                                        Icon.createWithResource(context, R.drawable.ic_notification),
                                    )
                                    putCharSequence("notification.superx.baseInfos.title", title)
                                    putCharSequence("notification.superx.baseInfos.content", text)
                                },
                            )
                        }
                        OemIslandVendor.OPPO,
                        OemIslandVendor.HONOR,
                        OemIslandVendor.ANDROID_LIVE -> Unit
                    }
                }
                builder.addExtras(extras)
            }
        }

        return builder.build()
    }

    private fun escapeJson(raw: String): String = buildString(raw.length + 8) {
        raw.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
}
