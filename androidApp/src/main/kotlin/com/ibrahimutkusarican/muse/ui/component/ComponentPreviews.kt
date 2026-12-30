package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Every component is previewed in light, in dark, and with the largest text size of the system. */
@PreviewLightDark
@Preview(name = "Large text", fontScale = 2f)
annotation class ComponentPreviews

/** Puts a preview on the screen background, with the screen margins. Images become plain color. */
@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) {
    MuseTheme {
        val artwork = MuseTheme.colors.outline.toArgb()
        CompositionLocalProvider(
            LocalAsyncImagePreviewHandler provides AsyncImagePreviewHandler { ColorImage(artwork) },
        ) {
            Surface {
                Column(
                    modifier = Modifier.padding(MuseTheme.dimens.screenMargin),
                    verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space16),
                    content = content,
                )
            }
        }
    }
}

internal val previewArtwork = ArtworkUi(
    id = 1,
    title = "The Bedroom",
    artist = "Vincent van Gogh",
    date = "1889",
    subtitle = "Vincent van Gogh · 1889",
    medium = "Oil on canvas",
    style = "Post-Impressionism",
    gallery = "Gallery 241",
    isOnView = true,
    description = "Van Gogh painted his bedroom in Arles three times.",
    gridImageUrl = "",
    detailImageUrl = "",
    imageLabel = "The Bedroom, Vincent van Gogh",
)
