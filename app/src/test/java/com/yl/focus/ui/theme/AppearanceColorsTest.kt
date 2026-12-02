package com.yl.focus.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.yl.focus.data.settings.AppearancePrefs
import com.yl.focus.ui.toPrefs
import com.yl.focus.ui.toUiSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceColorsTest {
    private val wallpaper = lightColorScheme(
        primary = Color(0xFF123456),
        onPrimary = Color.White,
        surface = Color(0xFFABCDEF),
        onSurface = Color.Black,
    )

    @Test
    fun `material you uses wallpaper surfaces and custom accent takes priority`() {
        val colors = resolveAppearanceColors(
            AppStyle.MATERIAL_YOU, false, "#445566", wallpaper, wallpaper,
        )

        assertEquals(wallpaper.surface, colors.surface)
        assertEquals(wallpaper.onSurface, colors.textPrimary)
        assertEquals(Color(0xFF445566), colors.accent)
    }

    @Test
    fun `other styles use wallpaper accent without replacing their surfaces`() {
        val colors = resolveAppearanceColors(AppStyle.GLASS, false, null, wallpaper, null)

        assertEquals(GlassLightColors.surface, colors.surface)
        assertEquals(wallpaper.primary, colors.accent)
        assertEquals(wallpaper.onPrimary, colors.onAccent)
    }

    @Test
    fun `material you preference survives ui mapping`() {
        val prefs = AppearancePrefs(style = "MATERIAL_YOU", accentHex = "#123456")

        assertEquals(prefs, prefs.toUiSettings().toPrefs())
    }
}
