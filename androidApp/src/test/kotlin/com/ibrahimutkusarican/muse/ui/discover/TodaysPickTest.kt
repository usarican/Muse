package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.ibrahimutkusarican.muse.theme.themeColors
import kotlin.test.Test
import kotlin.test.assertTrue

class TodaysPickTest {
    @Test
    fun `texts are readable on a white artwork`() {
        val colors = themeColors(dark = true)
        val ground = colors.background.copy(alpha = PICK_GROUND_ALPHA).compositeOver(Color.White)
        val contrast = (colors.textPrimary.luminance() + 0.05) / (ground.luminance() + 0.05)
        assertTrue(contrast >= 4.5, "contrast is $contrast")
    }
}
