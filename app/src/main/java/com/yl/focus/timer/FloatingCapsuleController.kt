package com.yl.focus.timer

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.yl.focus.MainActivity
import com.yl.focus.core.DurationFormatter
import com.yl.focus.core.TimerMode
import kotlin.math.abs

/**
 * Universal top-of-screen Dynamic Island / Capsule ("上窗灵动胶囊") built on `WindowManager`
 * `TYPE_APPLICATION_OVERLAY` using lightweight native Views so it runs cleanly inside
 * [FocusService] across Xiaomi, OPPO, vivo, Honor, and AOSP without OEM whitelist restrictions.
 */
class FloatingCapsuleController(
    private val context: Context,
    private val onTogglePause: () -> Unit,
    private val onFinish: () -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private var rootView: FrameLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var compactContainer: LinearLayout? = null
    private var expandedContainer: LinearLayout? = null

    private var compactDot: View? = null
    private var compactSubjectView: TextView? = null
    private var compactClockView: TextView? = null

    private var expandedDot: View? = null
    private var expandedTitleView: TextView? = null
    private var expandedModeView: TextView? = null
    private var expandedClockView: TextView? = null
    private var expandedProgressBar: ProgressBar? = null
    private var pauseActionView: TextView? = null

    private var isExpanded = false
    private var attached = false

    fun update(timer: RunningTimer, subjectColorHex: String?, nowMs: Long) {
        mainHandler.post {
            if (!Settings.canDrawOverlays(context)) {
                detachInternal()
                return@post
            }
            ensureAttached()
            bindState(timer, subjectColorHex, nowMs)
        }
    }

    fun dismiss() {
        mainHandler.post {
            detachInternal()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun ensureAttached() {
        if (attached && rootView != null) return

        val root = FrameLayout(context)
        val compact = buildCompactView()
        val expanded = buildExpandedView()
        root.addView(compact)
        root.addView(expanded)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = dp(10)
        }

        val touchSlop = dp(6)
        var downRawX = 0f
        var downRawY = 0f
        var startX = 0
        var startY = 0
        var dragging = false

        val dragListener = View.OnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = params.x
                    startY = params.y
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
                        dragging = true
                    }
                    if (dragging) {
                        params.x = startX + dx
                        params.y = (startY + dy).coerceAtLeast(0)
                        runCatching { windowManager.updateViewLayout(root, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        setExpanded(!isExpanded)
                    }
                    true
                }
                else -> false
            }
        }
        compact.setOnTouchListener(dragListener)

        runCatching {
            windowManager.addView(root, params)
            rootView = root
            layoutParams = params
            compactContainer = compact
            expandedContainer = expanded
            attached = true
            setExpanded(false)
        }
    }

    private fun setExpanded(expand: Boolean) {
        isExpanded = expand
        compactContainer?.visibility = if (expand) View.GONE else View.VISIBLE
        expandedContainer?.visibility = if (expand) View.VISIBLE else View.GONE
        val root = rootView ?: return
        val params = layoutParams ?: return
        runCatching { windowManager.updateViewLayout(root, params) }
    }

    private fun buildCompactView(): LinearLayout {
        val pill = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(7), dp(14), dp(7))
            elevation = dp(8).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(999).toFloat()
                setColor(Color.parseColor("#F20F172A"))
                setStroke(dp(1), Color.parseColor("#4D748FFC"))
            }
        }

        val dot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                marginEnd = dp(8)
            }
            background = circleDrawable(Color.parseColor("#20C997"))
        }
        val subjectText = TextView(context).apply {
            maxWidth = dp(96)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(Color.parseColor("#E2E8F0"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                marginEnd = dp(10)
            }
        }
        val clockText = TextView(context).apply {
            maxLines = 1
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.MONOSPACE
        }

        pill.addView(dot)
        pill.addView(subjectText)
        pill.addView(clockText)

        compactDot = dot
        compactSubjectView = subjectText
        compactClockView = clockText
        return pill
    }

    private fun buildExpandedView(): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            minimumWidth = dp(286)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            elevation = dp(12).toFloat()
            visibility = View.GONE
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24).toFloat()
                setColor(Color.parseColor("#F70F172A"))
                setStroke(dp(1), Color.parseColor("#59748FFC"))
            }
        }

        val headerRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val dot = View(context).apply {
            layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                marginEnd = dp(8)
            }
            background = circleDrawable(Color.parseColor("#20C997"))
        }
        val titleView = TextView(context).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val modeView = TextView(context).apply {
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                marginEnd = dp(10)
            }
        }
        val collapseBtn = TextView(context).apply {
            text = "收起"
            setTextColor(Color.parseColor("#93C5FD"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setPadding(dp(6), dp(2), dp(2), dp(2))
            setOnClickListener { setExpanded(false) }
        }
        headerRow.addView(dot)
        headerRow.addView(titleView)
        headerRow.addView(modeView)
        headerRow.addView(collapseBtn)

        val clockView = TextView(context).apply {
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
        }

        val trackBg = GradientDrawable().apply {
            cornerRadius = dp(99).toFloat()
            setColor(Color.parseColor("#33475569"))
        }
        val progressFill = ClipDrawable(
            GradientDrawable().apply {
                cornerRadius = dp(99).toFloat()
                setColor(Color.parseColor("#5C7CFA"))
            },
            Gravity.START,
            ClipDrawable.HORIZONTAL,
        )
        val progressBar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            progressDrawable = LayerDrawable(arrayOf(trackBg, progressFill)).apply {
                setId(0, android.R.id.background)
                setId(1, android.R.id.progress)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(5),
            ).apply {
                bottomMargin = dp(12)
            }
        }

        val actionsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val pauseBtn = actionChip("暂停", "#2638BDF8", "#E0F2FE") {
            onTogglePause()
        }
        val finishBtn = actionChip("结算", "#2620C997", "#A7F3D0") {
            setExpanded(false)
            onFinish()
        }
        val openBtn = actionChip("打开", "#2694A3B8", "#F1F5F9") {
            setExpanded(false)
            runCatching {
                context.startActivity(
                    Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                )
            }
        }

        actionsRow.addView(pauseBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) })
        actionsRow.addView(finishBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) })
        actionsRow.addView(openBtn, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        card.addView(headerRow)
        card.addView(clockView)
        card.addView(progressBar)
        card.addView(actionsRow)

        expandedDot = dot
        expandedTitleView = titleView
        expandedModeView = modeView
        expandedClockView = clockView
        expandedProgressBar = progressBar
        pauseActionView = pauseBtn
        return card
    }

    private fun actionChip(
        label: String,
        bgHex: String,
        textHex: String,
        onClick: () -> Unit,
    ): TextView = TextView(context).apply {
        text = label
        gravity = Gravity.CENTER
        setPadding(dp(8), dp(7), dp(8), dp(7))
        setTextColor(Color.parseColor(textHex))
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        typeface = Typeface.DEFAULT_BOLD
        background = GradientDrawable().apply {
            cornerRadius = dp(999).toFloat()
            setColor(Color.parseColor(bgHex))
        }
        setOnClickListener { onClick() }
    }

    private fun bindState(timer: RunningTimer, subjectColorHex: String?, nowMs: Long) {
        val accentColor = parseAndroidColor(subjectColorHex) ?: Color.parseColor("#20C997")
        val dotColor = if (timer.isPaused) Color.parseColor("#FFB020") else accentColor
        val subjectLabel = timer.subjectName.ifBlank { timer.subjectId }
        val clock = if (timer.mode == TimerMode.POMODORO) {
            DurationFormatter.formatCountdownClock(timer.remainingAt(nowMs))
        } else {
            DurationFormatter.formatTimerClock(timer.elapsedAt(nowMs))
        }

        compactDot?.background = circleDrawable(dotColor)
        compactSubjectView?.text = subjectLabel
        compactClockView?.text = if (timer.isPaused) "暂停 $clock" else clock

        expandedDot?.background = circleDrawable(dotColor)
        expandedTitleView?.text = subjectLabel
        expandedModeView?.text = when {
            timer.isPaused -> "已暂停"
            timer.mode == TimerMode.POMODORO -> "番茄钟"
            else -> "正计时"
        }
        expandedClockView?.text = clock
        expandedProgressBar?.progress = (timer.progressAt(nowMs) * 1000f).toInt().coerceIn(0, 1000)
        pauseActionView?.text = if (timer.isPaused) "继续" else "暂停"
    }

    private fun detachInternal() {
        val view = rootView
        if (attached && view != null) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
        attached = false
        isExpanded = false
        rootView = null
        layoutParams = null
        compactContainer = null
        expandedContainer = null
        compactDot = null
        compactSubjectView = null
        compactClockView = null
        expandedDot = null
        expandedTitleView = null
        expandedModeView = null
        expandedClockView = null
        expandedProgressBar = null
        pauseActionView = null
    }

    private fun circleDrawable(color: Int): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    private fun parseAndroidColor(hex: String?): Int? {
        if (hex.isNullOrBlank()) return null
        return runCatching { Color.parseColor(hex.trim()) }.getOrNull()
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics,
        ).toInt()
}
