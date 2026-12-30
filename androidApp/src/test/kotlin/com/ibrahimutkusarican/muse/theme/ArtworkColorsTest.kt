package com.ibrahimutkusarican.muse.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArtworkColorsTest {
    private val artworks = (0 until 360 step 15).map { Color.hsl(it.toFloat(), 0.8f, 0.5f) } +
        listOf(Color.Black, Color.White, Color.Gray)

    @Test
    fun `labels stay readable whatever the artwork`() = forEachArtwork { colors, name ->
        assertTrue(contrast(colors.onPrimary, colors.primary) >= 4.5, "onPrimary, $name")
        assertTrue(contrast(colors.onPrimaryContainer, colors.primaryContainer) >= 4.5, "onPrimaryContainer, $name")
        // Text buttons, and section titles in Settings.
        for (ground in listOf(colors.background, colors.surfaceContainer)) {
            assertTrue(contrast(colors.primary, ground) >= 4.5, "primary on a surface, $name")
        }
    }

    @Test
    fun `only the primary colors change`() {
        for (dark in listOf(false, true)) {
            val base = themeColors(dark)
            val colors = base.withArtwork(Color.Green, dark)
            assertTrue(colors.primary != base.primary)
            val primariesPutBack = colors.copy(
                primary = base.primary,
                onPrimary = base.onPrimary,
                primaryContainer = base.primaryContainer,
                onPrimaryContainer = base.onPrimaryContainer,
            )
            assertEquals(base, primariesPutBack)
        }
    }

    @Test
    fun `no artwork makes the primary colors look like AI amber`() = forEachArtwork { colors, name ->
        val amber = hct(colors.aiFill)
        for (color in listOf(colors.primary, colors.primaryContainer).map(::hct)) {
            val isAmber = color.chroma > amber.chroma / 2 && color.hue in amber.hue - 20..amber.hue + 20
            assertTrue(!isAmber, "$name gives hue ${color.hue}, chroma ${color.chroma}")
        }
    }

    @Test
    fun `a reddish artwork gives a warm gray and not peach`() {
        for (dark in listOf(false, true)) {
            for (hue in listOf(35.0, 40.0, 45.0)) {
                val artwork = Color(TonalPalette.fromHueAndChroma(hue, 60.0).tone(50))
                val colors = themeColors(dark).withArtwork(artwork, dark)
                for (color in listOf(colors.primary, colors.primaryContainer).map(::hct)) {
                    // The muted chroma is 10. The rest is rounding.
                    assertTrue(color.chroma < 13, "hue $hue gives chroma ${color.chroma}, dark: $dark")
                }
            }
        }
    }

    private fun forEachArtwork(check: (ThemeColors, String) -> Unit) {
        for (dark in listOf(false, true)) {
            for (artwork in artworks) {
                val name = "${artwork.toArgb().toHexString()} in ${if (dark) "dark" else "light"}"
                check(themeColors(dark).withArtwork(artwork, dark), name)
            }
        }
    }

    private fun hct(color: Color) = Hct.fromInt(color.toArgb())

    private fun contrast(first: Color, second: Color): Double {
        val (dark, light) = listOf(first.luminance(), second.luminance()).sorted()
        return (light + 0.05) / (dark + 0.05)
    }
}
