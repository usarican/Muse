package com.ibrahimutkusarican.muse.theme

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.scale
import com.materialkolor.quantize.QuantizerCelebi
import com.materialkolor.score.Score
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The main color of an image, for [ArtworkTheme]. Null when it has none, such as a pencil drawing. */
suspend fun Bitmap.mainColor(): Color? = withContext(Dispatchers.Default) {
    // The pixels of a hardware bitmap cannot be read, so it is copied first.
    val readable = if (config == Bitmap.Config.HARDWARE) copy(Bitmap.Config.ARGB_8888, false) else this@mainColor
    readable?.scale(SAMPLE_SIZE, SAMPLE_SIZE)?.let { sample ->
        val pixels = IntArray(SAMPLE_SIZE * SAMPLE_SIZE)
        sample.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE)
        mainColor(pixels)
    }
}

internal fun mainColor(pixels: IntArray): Color? {
    val colors = QuantizerCelebi.quantize(pixels, MAX_COLORS)
    val best = Score.score(colors, 1, NO_COLOR, true).first()
    return if (best == NO_COLOR) null else Color(best)
}

private const val SAMPLE_SIZE = 64
private const val MAX_COLORS = 64

/** What [Score] answers when no color is strong enough. */
private const val NO_COLOR = 0
