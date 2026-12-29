package com.ibrahimutkusarican.muse.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.ibrahimutkusarican.muse.core.design.AndroidColors
import com.ibrahimutkusarican.muse.core.design.ColorToken

/** [AndroidColors] in one theme, as Compose colors. What each one is for is written there. */
@Immutable
data class ThemeColors(
    val background: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val aiText: Color,
    val aiFill: Color,
    val onAi: Color,
    val aiContainer: Color,
    val onAiContainer: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val outline: Color,
    val outlineVariant: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val onTertiary: Color,
    val guideSurface: Color,
    val error: Color,
    val errorContainer: Color,
)

internal fun themeColors(dark: Boolean): ThemeColors {
    fun ColorToken.pick() = Color(if (dark) this.dark else light)
    return ThemeColors(
        background = AndroidColors.background.pick(),
        textPrimary = AndroidColors.textPrimary.pick(),
        textSecondary = AndroidColors.textSecondary.pick(),
        aiText = AndroidColors.aiText.pick(),
        aiFill = AndroidColors.aiFill.pick(),
        onAi = AndroidColors.onAi.pick(),
        aiContainer = AndroidColors.aiContainer.pick(),
        onAiContainer = AndroidColors.onAiContainer.pick(),
        surfaceContainerLow = AndroidColors.surfaceContainerLow.pick(),
        surfaceContainer = AndroidColors.surfaceContainer.pick(),
        surfaceContainerHigh = AndroidColors.surfaceContainerHigh.pick(),
        outline = AndroidColors.outline.pick(),
        outlineVariant = AndroidColors.outlineVariant.pick(),
        primary = AndroidColors.primary.pick(),
        onPrimary = AndroidColors.onPrimary.pick(),
        primaryContainer = AndroidColors.primaryContainer.pick(),
        onPrimaryContainer = AndroidColors.onPrimaryContainer.pick(),
        onTertiary = AndroidColors.onTertiary.pick(),
        guideSurface = AndroidColors.guideSurface.pick(),
        error = AndroidColors.error.pick(),
        errorContainer = AndroidColors.errorContainer.pick(),
    )
}

/**
 * The same colors for Material's own components, which read `MaterialTheme.colorScheme`.
 * It sets every role they may read, so that Material's default purple never shows.
 */
internal fun ThemeColors.toColorScheme(dark: Boolean): ColorScheme =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = primaryContainer,
        // The design has no secondary color. Material uses it for tonal buttons, chips and the nav pill,
        // which the design draws in the primary container.
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = primaryContainer,
        onSecondaryContainer = onPrimaryContainer,
        // AI only.
        tertiary = aiText,
        onTertiary = onTertiary,
        tertiaryContainer = aiContainer,
        onTertiaryContainer = onAiContainer,
        background = background,
        onBackground = textPrimary,
        surface = background,
        onSurface = textPrimary,
        surfaceVariant = surfaceContainerHigh,
        onSurfaceVariant = textSecondary,
        surfaceTint = primary,
        inverseSurface = textPrimary,
        inverseOnSurface = background,
        surfaceBright = background,
        surfaceDim = background,
        surfaceContainerLowest = background,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHigh,
        error = error,
        onError = background,
        errorContainer = errorContainer,
        onErrorContainer = textPrimary,
        outline = outline,
        outlineVariant = outlineVariant,
    )
