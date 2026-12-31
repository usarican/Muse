package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import com.ibrahimutkusarican.muse.navigation.ZoomSource
import com.ibrahimutkusarican.muse.navigation.artworkZoom
import com.ibrahimutkusarican.muse.navigation.openFrom
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * One work in a grid. [mirrored] is for the right column, so that the round corners of a row face
 * each other. The heart shows only when [onToggleFavorite] is set.
 *
 * @param byline artist and date, such as "Edward Hopper · 1942". Null when both are unknown.
 */
@Composable
fun ArtworkTile(
    id: Long,
    title: String,
    byline: String?,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false,
    isFavorite: Boolean = false,
    onToggleFavorite: (() -> Unit)? = null,
) {
    val shape = tileShape(mirrored)
    Box(modifier) {
        Column(
            modifier = Modifier
                .clip(MuseTheme.shapes.medium) // the tile's large corner would cut the text
                .clickable(onClick = openFrom(ZoomSource.Tile, onClick), role = Role.Button),
        ) {
            // No label of its own: the title and the artist right below are read with it.
            ArtworkImage(
                url = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .artworkZoom(id, shape, ZoomSource.Tile)
                    .clip(shape),
                canRetry = true,
            )
            Column(
                Modifier.padding(horizontal = MuseTheme.dimens.space4, vertical = MuseTheme.dimens.space8),
            ) {
                Text(
                    text = title,
                    color = MuseTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MuseTheme.typography.titleMedium,
                )
                if (byline != null) {
                    Text(
                        text = byline,
                        color = MuseTheme.colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MuseTheme.typography.bodySmall,
                    )
                }
            }
        }
        if (onToggleFavorite != null) {
            FavoriteButton(
                title = title,
                isFavorite = isFavorite,
                onToggle = onToggleFavorite,
                modifier = Modifier.align(Alignment.TopEnd).padding(MuseTheme.dimens.space4),
            )
        }
    }
}

/** Stands in for an [ArtworkTile] while the first page loads. Screen readers skip it. */
@Composable
fun ArtworkTileSkeleton(modifier: Modifier = Modifier, mirrored: Boolean = false) {
    val dimens = MuseTheme.dimens
    Column(
        modifier = modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(dimens.space8),
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1f).skeleton(tileShape(mirrored)))
        Box(Modifier.fillMaxWidth(TITLE_WIDTH).height(dimens.skeletonLine).skeleton(MuseTheme.shapes.full))
        Box(Modifier.fillMaxWidth(BYLINE_WIDTH).height(dimens.skeletonLine).skeleton(MuseTheme.shapes.full))
    }
}

/** A gray shape that shimmers while something loads, and stands still under reduced motion. */
@Composable
fun Modifier.skeleton(shape: Shape): Modifier {
    val from = MuseTheme.colors.surfaceContainer
    val to = MuseTheme.colors.surfaceContainerHigh
    if (MuseTheme.reduceMotion) return background(from, shape)
    val progress = rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SHIMMER_MILLIS), RepeatMode.Reverse),
        label = "skeleton",
    )
    // Read while drawing, so that a frame does not recompose the grid.
    return clip(shape).drawBehind { drawRect(lerp(from, to, progress.value)) }
}

@Composable
private fun tileShape(mirrored: Boolean) =
    if (mirrored) MuseTheme.shapes.artworkTileMirrored else MuseTheme.shapes.artworkTile

private const val TITLE_WIDTH = 0.7f
private const val BYLINE_WIDTH = 0.55f
private const val SHIMMER_MILLIS = 900

@ComponentPreviews
@Composable
private fun ArtworkTilePreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space12)) {
        ArtworkTile(1, "Nighthawks", "Edward Hopper · 1942", "", onClick = {}, modifier = Modifier.weight(1f))
        ArtworkTile(
            id = 2,
            title = "Paris Street; Rainy Day",
            byline = "Gustave Caillebotte · 1877",
            imageUrl = "",
            onClick = {},
            modifier = Modifier.weight(1f),
            mirrored = true,
            isFavorite = true,
            onToggleFavorite = {},
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space12)) {
        ArtworkTileSkeleton(Modifier.weight(1f))
        ArtworkTileSkeleton(Modifier.weight(1f), mirrored = true)
    }
}
