package com.ibrahimutkusarican.muse.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.ibrahimutkusarican.muse.core.design.AndroidColors
import com.ibrahimutkusarican.muse.core.design.ColorToken

/** Colors that have no Material role. Read them with `MuseTheme.extraColors`. */
@Immutable
data class MuseExtraColors(val guideSurface: Color)

fun ColorToken.toColor(dark: Boolean) = Color(if (dark) this.dark else light)

internal fun museExtraColors(dark: Boolean) = MuseExtraColors(
    guideSurface = AndroidColors.guideSurface.toColor(dark),
)

/** Sets every role that a component may read, so that Material's default purple never shows. */
internal fun museColorScheme(dark: Boolean): ColorScheme = with(AndroidColors) {
    val primary = primary.toColor(dark)
    val onPrimary = onPrimary.toColor(dark)
    val primaryContainer = primaryContainer.toColor(dark)
    val onPrimaryContainer = onPrimaryContainer.toColor(dark)
    val background = background.toColor(dark)
    val text = textPrimary.toColor(dark)
    val surfaceHigh = surfaceContainerHigh.toColor(dark)

    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = this.primary.toColor(!dark),
        // The design has no secondary color. Material uses it for tonal buttons, chips and the nav pill,
        // which the design draws in the primary container.
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        // AI only.
        tertiary = aiText.toColor(dark),
        onTertiary = onTertiary.toColor(dark),
        tertiaryContainer = aiContainer.toColor(dark),
        onTertiaryContainer = onAiContainer.toColor(dark),
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = textSecondary.toColor(dark),
        surfaceTint = primary,
        inverseSurface = text,
        inverseOnSurface = background,
        surfaceBright = background,
        surfaceDim = background,
        surfaceContainerLowest = background,
        surfaceContainerLow = surfaceContainerLow.toColor(dark),
        surfaceContainer = surfaceContainer.toColor(dark),
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHigh,
        error = error.toColor(dark),
        onError = background,
        errorContainer = errorContainer.toColor(dark),
        onErrorContainer = text,
        outline = outline.toColor(dark),
        outlineVariant = outlineVariant.toColor(dark),
    )
}
