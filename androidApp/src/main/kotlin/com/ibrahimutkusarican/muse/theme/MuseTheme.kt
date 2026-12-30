package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.ibrahimutkusarican.muse.ui.component.FavoriteButton
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.MuseButtonStyle

private val LocalThemeColors = staticCompositionLocalOf<ThemeColors> {
    error("No MuseTheme above this composable")
}
private val LocalDarkTheme = staticCompositionLocalOf { false }
private val LocalReduceMotion = staticCompositionLocalOf { false }

/** The one place to read design values from. iOS has the same names. */
object MuseTheme {
    /** Composable, because the colors depend on light, dark and, on Detail, the artwork. */
    val colors: ThemeColors
        @Composable @ReadOnlyComposable
        get() = LocalThemeColors.current
    val typography = ThemeTypography
    val dimens = ThemeDimens
    val shapes = ThemeShapes

    /** Springs for `animate…AsState`: spatial ones for place and shape, effects ones for color and alpha. */
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    val motion: MotionScheme
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.motionScheme

    /** True when the person turned animations off. Then nothing shimmers, blinks or zooms. */
    val reduceMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReduceMotion.current
}

/**
 * Every screen and preview sits inside this. It also hands the same values to `MaterialTheme`,
 * so that Material's own components match.
 */
@Composable
fun MuseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceMotion: Boolean = animationsAreOff(),
    content: @Composable () -> Unit,
) {
    val colors = remember(darkTheme) { themeColors(darkTheme) }
    ProvideTheme(colors, darkTheme, reduceMotion, content)
}

/**
 * Detail: the primary colors follow [artwork], the main color of the image. Everything else stays,
 * the AI colors above all. Null, or an image that is still loading, keeps Muse's own colors.
 *
 * It goes inside [MuseTheme] and keeps its light or dark.
 */
@Composable
fun ArtworkTheme(artwork: Color?, content: @Composable () -> Unit) {
    val base = MuseTheme.colors
    val darkTheme = LocalDarkTheme.current
    val colors = remember(base, artwork, darkTheme) {
        if (artwork == null) base else base.withArtwork(artwork, darkTheme)
    }
    ProvideTheme(colors, darkTheme, MuseTheme.reduceMotion, content)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ProvideTheme(
    colors: ThemeColors,
    darkTheme: Boolean,
    reduceMotion: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(colors, darkTheme) { colors.toColorScheme(darkTheme) }
    CompositionLocalProvider(
        LocalThemeColors provides colors,
        LocalDarkTheme provides darkTheme,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = if (reduceMotion) MotionScheme.standard() else MotionScheme.expressive(),
            shapes = MaterialShapeScale,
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

/** An invented green work. The heart and the button follow it, the Guide stays amber. */
@PreviewLightDark
@Composable
private fun ArtworkThemePreview() {
    MuseTheme {
        ArtworkTheme(artwork = Color.Green) {
            Surface {
                Column(
                    modifier = Modifier.padding(MuseTheme.dimens.screenMargin),
                    verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space16),
                ) {
                    FavoriteButton("Water Lilies", isFavorite = true, onToggle = {}, large = true)
                    MuseButton("Read the museum’s description", onClick = {})
                    MuseButton("Guide", onClick = {}, style = MuseButtonStyle.Guide)
                }
            }
        }
    }
}
