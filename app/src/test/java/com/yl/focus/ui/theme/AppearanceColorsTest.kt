package com.yl.focus.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.ui.toPrefs
import com.yl.focus.ui.toUiSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class AppearanceColorsTest {
    private val wallpaper = lightColorScheme(
        primary = Color(0xFF125688),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCFE6FF),
        onPrimaryContainer = Color(0xFF001D34),
        tertiary = Color(0xFF9A3F6E),
        onTertiary = Color.White,
        background = Color(0xFFF9FAFE),
        surface = Color(0xFFEDF1F8),
        surfaceContainerLow = Color(0xFFF0F4FA),
        surfaceContainerHigh = Color(0xFFE3E9F4),
        onSurface = Color(0xFF151A22),
        onSurfaceVariant = Color(0xFF424A56),
    )

    @Test
    fun `material 1 presets expose classic 500 primary 700 primaryDark and contrasting accent`() {
        val indigo = resolveAppearanceColors(AppStyle.MATERIAL_1, ColorPreset.INDIGO_PINK, false, null, null)
        assertEquals(Color(0xFF3F51B5), indigo.primary)
        assertEquals(Color(0xFF303F9F), indigo.primaryDark)
        assertEquals(Color(0xFFFF4081), indigo.accent)
        assertEquals(Color(0xFFEEEEEE), indigo.background)
        assertEquals(Color(0xFFFFFFFF), indigo.surface)

        val teal = resolveAppearanceColors(AppStyle.MATERIAL_1, ColorPreset.TEAL_AMBER, false, null, null)
        assertEquals(Color(0xFF009688), teal.primary)
        assertEquals(Color(0xFF00796B), teal.primaryDark)
        assertEquals(Color(0xFFFF6D00), teal.accent)

        val blue = resolveAppearanceColors(AppStyle.MATERIAL_1, ColorPreset.BLUE_CORAL, false, null, null)
        assertEquals(Color(0xFF2196F3), blue.primary)
        assertEquals(Color(0xFF1976D2), blue.primaryDark)
        assertEquals(Color(0xFFFF5252), blue.accent)
    }

    @Test
    fun `material 1 with system dynamic preserves quantum paper surfaces while adopting wallpaper colors`() {
        val colors = resolveAppearanceColors(
            AppStyle.MATERIAL_1, ColorPreset.SYSTEM_DYNAMIC, false, null, wallpaper,
        )

        assertEquals(Color(0xFFEEEEEE), colors.background)
        assertEquals(Color(0xFFFFFFFF), colors.surface)
        assertEquals(wallpaper.primary, colors.primary)
        assertEquals(wallpaper.tertiary, colors.accent)
        assertNotEquals(colors.primary, colors.primaryDark)
    }

    @Test
    fun `material 3 with system dynamic adopts wallpaper tonal surfaces and custom accent takes priority`() {
        val dynamic = resolveAppearanceColors(
            AppStyle.MATERIAL_3, ColorPreset.SYSTEM_DYNAMIC, false, null, wallpaper,
        )
        assertEquals(wallpaper.surfaceContainerLow, dynamic.surface)
        assertEquals(wallpaper.onSurface, dynamic.textPrimary)
        assertEquals(wallpaper.primary, dynamic.primary)

        val overridden = resolveAppearanceColors(
            AppStyle.MATERIAL_3, ColorPreset.SYSTEM_DYNAMIC, false, "#445566", wallpaper,
        )
        assertEquals(Color(0xFF445566), overridden.primary)
        assertEquals(Color(0xFF445566), overridden.accent)
    }

    @Test
    fun `legacy styles migrate cleanly to material 4-gen styles`() {
        listOf("CLASSIC", "GLASS", "SOFT", "SKETCH", "LIQUID_GLASS").forEach { old ->
            val settings = AppearancePrefs(style = old).toUiSettings()
            assertEquals("Legacy $old should migrate to MATERIAL_1", AppStyle.MATERIAL_1, settings.style)
        }

        val matYou = AppearancePrefs(style = "MATERIAL_YOU").toUiSettings()
        assertEquals(AppStyle.MATERIAL_3, matYou.style)
        assertEquals(ColorPreset.SYSTEM_DYNAMIC, matYou.palettePreset)
        assertTrue(matYou.usesDynamicColor)
    }

    @Test
    fun `material 4-gen preferences survive ui mapping roundtrip`() {
        val prefs = AppearancePrefs(
            style = "MATERIAL_3_EXPRESSIVE",
            palettePreset = "TEAL_AMBER",
            layoutMode = "FOLDABLE",
            accentHex = "#009688",
        )
        assertEquals(prefs, prefs.toUiSettings().toPrefs())
    }

    @Test
    fun `foldable auto detection distinguishes xiaomi 18 fold cover vs unfolded inner displays`() {
        // Cover display: 1168x1712 @ 440dpi (~425x623 dp)
        val coverAuto = resolveFoldableLayout(425, 623, isFoldableHardware = true, LayoutMode.AUTO)
        assertEquals(false, coverAuto.useFoldableLayout)
        assertEquals(false, coverAuto.supportsSideBySidePanes)

        // Unfolded portrait: 1672x2364 @ 440dpi (~608x860 dp)
        val innerPortraitAuto = resolveFoldableLayout(608, 860, isFoldableHardware = true, LayoutMode.AUTO)
        assertEquals(true, innerPortraitAuto.useFoldableLayout)
        assertEquals(true, innerPortraitAuto.supportsSideBySidePanes)

        // Unfolded landscape: 2364x1672 @ 440dpi (~860x608 dp)
        val innerLandscapeAuto = resolveFoldableLayout(860, 608, isFoldableHardware = true, LayoutMode.AUTO)
        assertEquals(true, innerLandscapeAuto.useFoldableLayout)
        assertEquals(true, innerLandscapeAuto.supportsSideBySidePanes)

        // Manual overrides
        val forcedFoldableOnCover = resolveFoldableLayout(425, 623, isFoldableHardware = true, LayoutMode.FOLDABLE)
        assertEquals(true, forcedFoldableOnCover.useFoldableLayout)
        assertEquals(false, forcedFoldableOnCover.supportsSideBySidePanes)

        val forcedStandardOnInner = resolveFoldableLayout(608, 860, isFoldableHardware = true, LayoutMode.STANDARD)
        assertEquals(false, forcedStandardOnInner.useFoldableLayout)
        assertEquals(false, forcedStandardOnInner.supportsSideBySidePanes)
    }

    @Test
    fun `all 4 generations and 3 presets meet readable contrast ratios in light and dark modes`() {
        val presets = listOf(ColorPreset.INDIGO_PINK, ColorPreset.TEAL_AMBER, ColorPreset.BLUE_CORAL)
        for (style in AppStyle.entries) {
            for (preset in presets) {
                for (dark in listOf(false, true)) {
                    val c = paletteFor(style, preset, dark)
                    val primaryContrast = contrastRatio(c.textPrimary, c.surface)
                    val secondaryContrast = contrastRatio(c.textSecondary, c.surface)
                    assertTrue(
                        "$style/$preset/dark=$dark primary contrast $primaryContrast < 4.5",
                        primaryContrast >= 4.5,
                    )
                    assertTrue(
                        "$style/$preset/dark=$dark secondary contrast $secondaryContrast < 3.0",
                        secondaryContrast >= 3.0,
                    )
                }
            }
        }
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }
}
