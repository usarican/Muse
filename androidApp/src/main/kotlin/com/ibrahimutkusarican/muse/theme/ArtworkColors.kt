package com.ibrahimutkusarican.muse.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import kotlin.math.abs

/**
 * The primary colors in the hue of [artwork]. The tones are Material's, so text on them is readable
 * whatever the artwork looks like. All other colors stay as they are.
 */
internal fun ThemeColors.withArtwork(artwork: Color, dark: Boolean): ThemeColors {
    val seed = Hct.fromInt(artwork.toArgb())
    val maxChroma = if (abs(seed.hue - AI_HUE) < AI_HUE_RANGE) MUTED_CHROMA else MAX_CHROMA
    val palette = TonalPalette.fromHueAndChroma(seed.hue, seed.chroma.coerceAtMost(maxChroma))
    fun tone(inLight: Int, inDark: Int) = Color(palette.tone(if (dark) inDark else inLight))
    return copy(
        primary = tone(40, 80),
        onPrimary = tone(100, 20),
        primaryContainer = tone(90, 30),
        onPrimaryContainer = tone(10, 90),
    )
}

/** As strong as Muse's own primary. */
private const val MAX_CHROMA = 36.0

/**
 * Amber means AI, and nothing else is amber. Old paintings are often brown or gold, which would give
 * amber buttons, so near the hue of the AI amber the colors fade to a warm gray.
 */
private const val AI_HUE = 78.0
private const val AI_HUE_RANGE = 45.0
private const val MUTED_CHROMA = 10.0
