package com.ibrahimutkusarican.muse.core.design

import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Design rule 4: text contrast is at least 4.5:1, in both themes. */
class ContrastTest {
    @Test
    fun `shared roles are readable on both platforms`() {
        for (colors in listOf(IosColors, AndroidColors)) {
            val name = colors::class.simpleName
            assertReadable("$name.textPrimary", colors.textPrimary, colors.background)
            assertReadable("$name.textSecondary", colors.textSecondary, colors.background)
            assertReadable("$name.aiText", colors.aiText, colors.background)
            assertReadable("$name.onAi", colors.onAi, colors.aiFill, colors.background)
            assertReadable("$name.onAiContainer", colors.onAiContainer, colors.aiContainer, colors.background)
        }
    }

    @Test
    fun `iOS text is readable on filled rows`() = with(IosColors) {
        assertReadable("textPrimary", textPrimary, fill, background)
        assertReadable("textSecondary", textSecondary, fill, background)
        assertReadable("textTertiary", textTertiary, fill, background)
    }

    @Test
    fun `Android text is readable on every surface it is used on`() = with(AndroidColors) {
        for (surface in listOf(surfaceContainerLow, surfaceContainer, surfaceContainerHigh, guideSurface)) {
            assertReadable("textPrimary", textPrimary, surface)
            assertReadable("textSecondary", textSecondary, surface)
            assertReadable("aiText", aiText, surface)
        }
        assertReadable("onPrimary", onPrimary, primary)
        assertReadable("primary", primary, background)
        assertReadable("primary", primary, surfaceContainer)
        assertReadable("onPrimaryContainer", onPrimaryContainer, primaryContainer)
        assertReadable("onTertiary", onTertiary, aiText)
        assertReadable("error", error, errorContainer)
        assertReadable("textPrimary on error", textPrimary, errorContainer)
    }

    @Test
    fun `both platforms share one AI amber`() {
        assertEquals(IosColors.aiText, AndroidColors.aiText)
    }

    @Test
    fun `black on white is 21 to 1`() {
        assertEquals(21.0, contrast(0xFF000000, 0xFFFFFFFF), absoluteTolerance = 0.01)
    }

    /** [grounds] go from the top layer down. The last one is opaque. */
    private fun assertReadable(name: String, text: ColorToken, vararg grounds: ColorToken) {
        for ((theme, pick) in listOf<
            Pair<
                String,
                (
                    ColorToken,
                ) -> Long,
                >,
            >("light" to { it.light }, "dark" to { it.dark })) {
            val ground = grounds.map(pick).reduceRight { top, below -> over(top, below) }
            val ratio = contrast(pick(text), ground)
            assertTrue(ratio >= 4.5, "$name is $ratio:1 in $theme")
        }
    }

    private fun channel(argb: Long, shift: Int) = ((argb shr shift) and 0xFF) / 255.0

    private fun over(top: Long, below: Long): Long {
        val alpha = channel(top, 24)
        return listOf(16, 8, 0).fold(0xFFL) { color, shift ->
            val mixed = channel(top, shift) * alpha + channel(below, shift) * (1 - alpha)
            (color shl 8) or (mixed * 255).toLong()
        }
    }

    private fun contrast(first: Long, second: Long): Double {
        val (dark, light) = listOf(luminance(first), luminance(second)).sorted()
        return (light + 0.05) / (dark + 0.05)
    }

    private fun luminance(argb: Long): Double {
        fun linear(shift: Int): Double {
            val value = channel(argb, shift)
            return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(16) + 0.7152 * linear(8) + 0.0722 * linear(0)
    }
}
