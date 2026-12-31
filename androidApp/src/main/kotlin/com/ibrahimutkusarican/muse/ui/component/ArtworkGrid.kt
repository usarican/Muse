package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** The two columns of works that Discover, Search and Favorites have. */
@Composable
fun ArtworkGrid(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyGridState = rememberLazyGridState(),
    content: LazyGridScope.() -> Unit,
) {
    val dimens = MuseTheme.dimens
    Box(modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMNS),
            modifier = Modifier.fillMaxSize(),
            state = state,
            contentPadding = contentPadding.withScreenMargins(),
            horizontalArrangement = Arrangement.spacedBy(dimens.space12),
            verticalArrangement = Arrangement.spacedBy(dimens.space16),
            content = content,
        )
        StatusBarGround(contentPadding)
    }
}

/** The room of the bars, and the margins of a screen inside it. */
@Composable
fun PaddingValues.withScreenMargins(): PaddingValues {
    val dimens = MuseTheme.dimens
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction) + dimens.screenMargin,
        top = calculateTopPadding() + dimens.space16,
        end = calculateEndPadding(direction) + dimens.screenMargin,
        bottom = calculateBottomPadding() + dimens.space16,
    )
}

/** Keeps the status bar readable while a screen scrolls below it. */
@Composable
fun StatusBarGround(contentPadding: PaddingValues) {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(contentPadding.calculateTopPadding())
            .background(MuseTheme.colors.background),
    )
}

/** One item over the full width. */
fun LazyGridScope.wide(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }

fun LazyGridScope.pagedWorks(artworks: LazyPagingItems<ArtworkUi>, onOpen: (Long) -> Unit) {
    items(
        count = artworks.itemCount,
        key = artworks.itemKey { it.id },
        contentType = artworks.itemContentType { "work" },
    ) { index ->
        val artwork = artworks[index]
        if (artwork == null) {
            ArtworkTileSkeleton(mirrored = isMirrored(index))
        } else {
            ArtworkTile(
                id = artwork.id,
                title = artwork.title,
                byline = artwork.subtitle.ifEmpty { null },
                imageUrl = artwork.gridImageUrl,
                onClick = { onOpen(artwork.id) },
                mirrored = isMirrored(index),
            )
        }
    }
}

fun LazyGridScope.skeletonWorks() {
    items(SKELETON_TILES, contentType = { "skeleton" }) { index -> ArtworkTileSkeleton(mirrored = isMirrored(index)) }
}

/** The round corners of a row face each other. */
fun isMirrored(index: Int) = index % COLUMNS == 1

/** The large title of a tab. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        color = MuseTheme.colors.textPrimary,
        style = MuseTheme.typography.titleLarge,
    )
}

private const val COLUMNS = 2
private const val SKELETON_TILES = 4
