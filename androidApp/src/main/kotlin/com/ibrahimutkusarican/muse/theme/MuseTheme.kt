package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.ibrahimutkusarican.muse.core.design.AndroidDimens
import com.ibrahimutkusarican.muse.core.design.Spacing

private val LocalMuseExtraColors = staticCompositionLocalOf<MuseExtraColors> {
    error("No MuseTheme above this composable")
}

/** Turns the tokens in `core:design` into a Material theme. Every screen and preview sits inside it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(darkTheme) { museColorScheme(darkTheme) }
    val extraColors = remember(darkTheme) { museExtraColors(darkTheme) }
    CompositionLocalProvider(LocalMuseExtraColors provides extraColors) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            shapes = MuseShapes,
            typography = MuseTypography,
            content = content,
        )
    }
}

/** What Material has no place for. The rest is in [MaterialTheme]. */
object MuseTheme {
    val extraColors: MuseExtraColors
        @Composable @ReadOnlyComposable
        get() = LocalMuseExtraColors.current
}

@PreviewLightDark
@Composable
private fun MuseThemePreview() {
    MuseTheme {
        Surface {
            Column(
                modifier = Modifier.padding(AndroidDimens.screenMargin.dp),
                verticalArrangement = Arrangement.spacedBy(Spacing.space16.dp),
            ) {
                Text("Discover", style = MaterialTheme.typography.displayLarge)
                Text("The Bedroom", style = MaterialTheme.typography.headlineLarge)
                Text("Vincent van Gogh · 1889", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "On device",
                    modifier = Modifier
                        .background(MuseTheme.extraColors.guideSurface, MaterialTheme.shapes.extraLarge)
                        .padding(Spacing.space24.dp),
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
