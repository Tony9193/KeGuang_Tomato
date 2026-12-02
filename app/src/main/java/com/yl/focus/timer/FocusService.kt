package com.yl.focus.timer

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.yl.focus.MainActivity
import com.yl.focus.R
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.PlannerDefaults
import com.yl.focus.data.settings.SettingsRepository
import com.yl.focus.data.settings.TimerPrefs
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine

class FocusService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var loopJob: Job? = null
    private var prefsJob: Job? = null
    private var lastCheckpoint = 0L
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var floatingCapsule: FloatingCapsuleController

    @Volatile
    private var latestTimerPrefs: TimerPrefs = TimerPrefs()

    @Volatile
    private var subjectColorsById: Map<String, String> =
        PlannerDefaults.SUBJECTS.associate { it.id to it.color }

    override fun onCreate() {
        super.onCreate()
        ensureChannels(this)
        floatingCapsule = FloatingCapsuleController(
            context = applicationContext,
            onTogglePause = { scope.launch { TimerController.togglePause() } },
            onFinish = { scope.launch { TimerController.finish(autoCompleted = false) } },
        )
        val settingsRepository = SettingsRepository(applicationContext)
        prefsJob = scope.launch {
            combine(settingsRepository.timerPrefs, settingsRepository.planner) { timerPrefs, planner ->
                timerPrefs to planner.subjects.associate { it.id to it.color }
            }.collectLatest { (prefs, colors) ->
                latestTimerPrefs = prefs
                subjectColorsById = colors
            }
        }
        wakeLock = getSystemService(PowerManager::class.java).newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK, "YLFocus:Timer",
        ).apply { acquire(WAKE_LOCK_TIMEOUT_MS) }

        val initialTimer = TimerController.running.value
        val initialNotification = if (initialTimer != null) {
            buildTimerNotification(initialTimer, System.currentTimeMillis())
        } else {
            buildBootstrapNotification()
        }
        startForeground(NOTIFICATION_ID, initialNotification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE_PAUSE -> {
                scope.launch { TimerController.togglePause() }
            }
            ACTION_FINISH -> {
                scope.launch { TimerController.finish(autoCompleted = false) }
            }
        }

        if (loopJob?.isActive == true) return START_STICKY
        loopJob = scope.launch {
            while (TimerController.running.value != null) {
                val now = System.currentTimeMillis()
                val timer = TimerController.running.value
                if (timer != null) {
                    if (timer.isPomodoroDue(now)) {
                        floatingCapsule.dismiss()
                        TimerController.checkAutoComplete(now)
                        break
                    }
                    if (!timer.isPaused) {
                        wakeLock?.let { if (!it.isHeld) it.acquire(WAKE_LOCK_TIMEOUT_MS) }
                    } else {
                        wakeLock?.let { if (it.isHeld) it.release() }
                    }

                    val prefs = latestTimerPrefs
                    val manager = NotificationManagerCompatHolder.get(this@FocusService)
                    if (manager.areNotificationsEnabled()) {
                        manager.notify(NOTIFICATION_ID, buildTimerNotification(timer, now))
                    }

                    if (prefs.enableFloatingCapsule && Settings.canDrawOverlays(this@FocusService)) {
                        floatingCapsule.update(
                            timer = timer,
                            subjectColorHex = subjectColorsById[timer.subjectId],
                            nowMs = now,
                        )
                    } else {
                        floatingCapsule.dismiss()
                    }

                    if (!timer.isPaused && now - lastCheckpoint >= 5_000L) {
                        TimerController.checkpoint()
                        lastCheckpoint = now
                    }
                }
                delay(1_000L)
            }
            floatingCapsule.dismiss()
            stopSelf()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        if (::floatingCapsule.isInitialized) {
            floatingCapsule.dismiss()
        }
        prefsJob?.cancel()
        scope.cancel()
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
        super.onDestroy()
    }

    private fun buildTimerNotification(timer: RunningTimer, nowMs: Long): Notification {
        val open = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            0,
            open,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val togglePending = PendingIntent.getService(
            this,
            2,
            Intent(this, FocusService::class.java).setAction(ACTION_TOGGLE_PAUSE),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val finishPending = PendingIntent.getService(
            this,
            3,
            Intent(this, FocusService::class.java).setAction(ACTION_FINISH),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return IslandNotificationHelper.buildOngoingNotification(
            context = this,
            channelId = CHANNEL_ID,
            timer = timer,
            nowMs = nowMs,
            enableSystemIsland = latestTimerPrefs.enableSystemIsland,
            contentIntent = contentPending,
            togglePauseIntent = togglePending,
            finishIntent = finishPending,
        )
    }

    private fun buildBootstrapNotification(): Notification {
        val open = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("专注准备中")
            .setContentText("正在同步计时状态")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(pending)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "focus_live_timer_v2"
        const val COMPLETE_CHANNEL_ID = "focus_complete"
        const val ACTION_TOGGLE_PAUSE = "com.yl.focus.action.TOGGLE_PAUSE"
        const val ACTION_FINISH = "com.yl.focus.action.FINISH"
        const val NOTIFICATION_ID = 1001
        const val COMPLETE_NOTIFICATION_ID = 1002
        private const val WAKE_LOCK_TIMEOUT_MS = 6 * 60 * 60 * 1000L

        fun ensureChannels(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java)
            // Silent IMPORTANCE_DEFAULT is required for Android Live Updates / OEM capsule promotion
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_channel_description)
                    setShowBadge(false)
                    setSound(null, null)
                    enableVibration(false)
                },
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    COMPLETE_CHANNEL_ID,
                    context.getString(R.string.notification_complete_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = context.getString(R.string.notification_complete_channel_description)
                    setShowBadge(true)
                },
            )
        }

        fun start(context: Context) {
            try {
                context.startForegroundService(Intent(context, FocusService::class.java))
            } catch (_: Exception) {
                // Timer and database checkpointing still work if the OS rejects the service.
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FocusService::class.java))
            context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        }

        fun notifyCompleted(context: Context, subjectName: String, activeMs: Long) {
            try {
                ensureChannels(context)
                val manager = NotificationManagerCompatHolder.get(context)
                if (!manager.areNotificationsEnabled()) return
                val open = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val pending = PendingIntent.getActivity(context, 1, open, PendingIntent.FLAG_IMMUTABLE)
                val notification = NotificationCompat.Builder(context, COMPLETE_CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle("番茄钟完成 · $subjectName")
                    .setContentText("本次专注 ${DurationFormatter.formatDurationHuman(activeMs)}，已自动计入统计")
                    .setAutoCancel(true)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setContentIntent(pending)
                    .build()
                manager.notify(COMPLETE_NOTIFICATION_ID, notification)
            } catch (_: Exception) {
                // Ignore notification errors so persistence is never affected.
            }
        }
    }
}

private object NotificationManagerCompatHolder {
    fun get(context: Context): android.app.NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
}
