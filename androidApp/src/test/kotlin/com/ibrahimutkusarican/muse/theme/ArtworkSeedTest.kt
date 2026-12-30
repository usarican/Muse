package com.ibrahimutkusarican.muse.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ArtworkSeedTest {

    @Test
    fun `the main color is the strong one and not the gray around it`() {
        val blue = Color(0xFF2B5FA8).toArgb()
        val pixels = IntArray(1000) { if (it % 3 == 0) blue else Color.LightGray.toArgb() }
        val main = assertNotNull(mainColor(pixels))
        assertTrue(abs(Hct.fromInt(main.toArgb()).hue - Hct.fromInt(blue).hue) < 10)
    }

    @Test
    fun `a gray drawing has no main color`() {
        val grays = listOf(Color.White, Color.LightGray, Color.DarkGray, Color.Black).map { it.toArgb() }
        assertNull(mainColor(IntArray(1000) { grays[it % grays.size] }))
    }
}
