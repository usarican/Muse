package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark

private val LocalThemeColors = staticCompositionLocalOf<ThemeColors> {
    error("No MuseTheme above this composable")
}

/** The one place to read design values from. iOS has the same names. */
object MuseTheme {
    /** Composable, because the colors depend on light, dark and, on Detail, the artwork. */
    val colors: ThemeColors
        @Composable @ReadOnlyComposable
        get() = LocalThemeColors.current
    val typography = ThemeTypography
    val dimens = ThemeDimens
    val shapes: Shapes = ThemeShapes
}

/**
 * Every screen and preview sits inside this. It also hands the same values to `MaterialTheme`,
 * so that Material's own components match.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = remember(darkTheme) { themeColors(darkTheme) }
    val colorScheme = remember(colors, darkTheme) { colors.toColorScheme(darkTheme) }
    CompositionLocalProvider(LocalThemeColors provides colors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            shapes = ThemeShapes,
            typography = MaterialTypography,
            content = content,
        )
    }
}

@PreviewLightDark
@Composable
private fun MuseThemePreview() {
    MuseTheme {
        Surface {
            Column(
                modifier = Modifier.padding(MuseTheme.dimens.screenMargin),
                verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space16),
            ) {
                Text("Discover", style = MuseTheme.typography.titleLarge)
                Text("The Bedroom", style = MuseTheme.typography.titleArtwork)
                Text("Vincent van Gogh · 1889", color = MuseTheme.colors.textSecondary)
                Text(
                    text = "On device",
                    modifier = Modifier
                        .background(MuseTheme.colors.guideSurface, MuseTheme.shapes.extraLarge)
                        .padding(MuseTheme.dimens.space24),
                    color = MuseTheme.colors.aiText,
                    style = MuseTheme.typography.labelMedium,
                )
            }
        }
    }
}
