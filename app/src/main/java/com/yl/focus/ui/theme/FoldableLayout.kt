package com.yl.focus.ui.theme

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * Snapshot of current display geometry, foldable hardware presence, and effective layout posture.
 *
 * Calibrated for book-style foldables such as Xiaomi 18 Fold:
 * - Cover screen: 1168x1712 @ 440dpi (~425x623 dp) -> standard single-pane in AUTO mode
 * - Unfolded inner screen: 1672x2364 @ 440dpi (~608x860 dp portrait, ~860x608 dp landscape)
 *   -> dual-pane + right expandable sidebar in AUTO mode
 */
data class FoldableLayoutState(
    val screenWidthDp: Int = 412,
    val screenHeightDp: Int = 915,
    val isFoldableHardware: Boolean = false,
    val isUnfoldedScreen: Boolean = false,
    val layoutMode: LayoutMode = LayoutMode.AUTO,
    val useFoldableLayout: Boolean = false,
    val supportsSideBySidePanes: Boolean = false,
) {
    /** Weight ratio for the primary left pane when rendering true side-by-side dual panes. */
    val primaryPaneWeight: Float
        get() = when {
            screenWidthDp >= 820 -> 0.54f
            screenWidthDp >= 580 -> 0.52f
            else -> 0.50f
        }

    val supportingPaneWeight: Float
        get() = 1f - primaryPaneWeight

    /** Human-readable status summary shown in Settings. */
    fun statusSummary(): String {
        val hw = if (isFoldableHardware) "折叠屏设备" else "标准屏幕"
        val posture = when {
            isFoldableHardware && isUnfoldedScreen -> "已展开内屏"
            isFoldableHardware -> "合盖外屏"
            isUnfoldedScreen -> "宽屏/平板形态"
            else -> "直板形态"
        }
        val active = if (useFoldableLayout) "当前：折叠屏双栏" else "当前：普通单栏"
        return "$hw · $posture（${screenWidthDp}×${screenHeightDp} dp）· $active"
    }

    companion object {
        /** Threshold in dp matching unfolded book-foldables (Xiaomi 18 Fold inner portrait = 608dp). */
        const val UNFOLDED_WIDTH_THRESHOLD_DP = 580
        /** Minimum width to render two panes side-by-side alongside the right navigation rail without cramping. */
        const val SIDE_BY_SIDE_WIDTH_THRESHOLD_DP = 540
    }
}

val LocalFoldableLayout = staticCompositionLocalOf { FoldableLayoutState() }

/** Pure decision function for unit-testable foldable layout resolution. */
internal fun resolveFoldableLayout(
    screenWidthDp: Int,
    screenHeightDp: Int,
    isFoldableHardware: Boolean,
    layoutMode: LayoutMode,
): FoldableLayoutState {
    val unfolded = screenWidthDp >= FoldableLayoutState.UNFOLDED_WIDTH_THRESHOLD_DP
    val useFoldable = when (layoutMode) {
        LayoutMode.AUTO -> unfolded
        LayoutMode.FOLDABLE -> true
        LayoutMode.STANDARD -> false
    }
    val sideBySide = useFoldable && screenWidthDp >= FoldableLayoutState.SIDE_BY_SIDE_WIDTH_THRESHOLD_DP
    return FoldableLayoutState(
        screenWidthDp = screenWidthDp,
        screenHeightDp = screenHeightDp,
        isFoldableHardware = isFoldableHardware,
        isUnfoldedScreen = unfolded,
        layoutMode = layoutMode,
        useFoldableLayout = useFoldable,
        supportsSideBySidePanes = sideBySide,
    )
}

@Composable
internal fun rememberFoldableLayoutState(layoutMode: LayoutMode): FoldableLayoutState {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isFoldableHardware = remember(context) { detectFoldableHardware(context) }
    return remember(
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        isFoldableHardware,
        layoutMode,
    ) {
        resolveFoldableLayout(
            screenWidthDp = configuration.screenWidthDp,
            screenHeightDp = configuration.screenHeightDp,
            isFoldableHardware = isFoldableHardware,
            layoutMode = layoutMode,
        )
    }
}

private fun detectFoldableHardware(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val hasHinge = runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)
        }.getOrDefault(false)
        if (hasHinge) return true
    }
    val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    val multipleDisplays = runCatching {
        val displays = displayManager?.displays ?: emptyArray()
        displays.count { it.displayId == Display.DEFAULT_DISPLAY || it.name.contains("内置") || it.flags != 0 } > 1
    }.getOrDefault(false)
    if (multipleDisplays) return true

    val model = "${Build.MANUFACTURER} ${Build.MODEL}".lowercase()
    return "fold" in model || "flip" in model || "duo" in model
}
