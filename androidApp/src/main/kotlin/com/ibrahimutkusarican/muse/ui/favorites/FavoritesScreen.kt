package com.ibrahimutkusarican.muse.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Ready
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesIntent
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesState
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesViewModel
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.ArtworkGrid
import com.ibrahimutkusarican.muse.ui.component.ArtworkTile
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.EmptyState
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.ScreenTitle
import com.ibrahimutkusarican.muse.ui.component.Segment
import com.ibrahimutkusarican.muse.ui.component.SegmentedButtons
import com.ibrahimutkusarican.muse.ui.component.isMirrored
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import com.ibrahimutkusarican.muse.ui.component.skeletonWorks
import com.ibrahimutkusarican.muse.ui.component.wide
import com.ibrahimutkusarican.muse.ui.museViewModel
import com.ibrahimutkusarican.muse.ui.resolve
import kotlinx.coroutines.flow.map
import org.koin.android.ext.android.get

@Composable
fun FavoritesScreen(contentPadding: PaddingValues) {
    val viewModel = museViewModel<FavoritesViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    FavoritesContent(state, viewModel::onIntent, contentPadding)
}

@Composable
internal fun FavoritesContent(
    state: FavoritesState,
    onIntent: (FavoritesIntent) -> Unit,
    contentPadding: PaddingValues,
) {
    ArtworkGrid(contentPadding) {
        wide("title") { ScreenTitle(stringResource(R.string.tab_favorites)) }
        val content = state.content
        when {
            content == Content.Loading -> skeletonWorks()
            content is Content.Error -> wide("error") { LoadFailed(content.error) { onIntent(FavoritesIntent.Retry) } }
            state.items.isEmpty() -> wide("empty") { NoFavorites { onIntent(FavoritesIntent.BrowseDiscover) } }
            else -> favorites(state, onIntent)
        }
    }
}

private fun LazyGridScope.favorites(state: FavoritesState, onIntent: (FavoritesIntent) -> Unit) {
    wide("offline") { WorksOffline() }
    wide("sort") {
        SegmentedButtons(
            segments = FavoriteSort.entries.map { Segment(stringResource(it.label)) },
            selectedIndex = state.sort.ordinal,
            onSelect = { onIntent(FavoritesIntent.ChangeSort(FavoriteSort.entries[it])) },
        )
    }
    itemsIndexed(state.items, key = { _, artwork -> artwork.id }, contentType = { _, _ -> "work" }) { index, artwork ->
        ArtworkTile(
            id = artwork.id,
            title = artwork.title,
            byline = artwork.subtitle.ifEmpty { null },
            imageUrl = artwork.gridImageUrl,
            onClick = { onIntent(FavoritesIntent.OpenArtwork(artwork.id)) },
            modifier = if (MuseTheme.reduceMotion) Modifier else Modifier.animateItem(),
            mirrored = isMirrored(index),
            isFavorite = true,
            onToggleFavorite = { onIntent(FavoritesIntent.Remove(artwork.id)) },
        )
    }
}

@Composable
private fun WorksOffline() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_cloud_done),
            contentDescription = null,
            modifier = Modifier.size(MuseTheme.dimens.iconSmall),
            tint = MuseTheme.colors.textSecondary,
        )
        Text(
            text = stringResource(R.string.favorites_offline),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun NoFavorites(onBrowse: () -> Unit) {
    EmptyState(
        title = stringResource(R.string.favorites_empty_title),
        body = stringResource(R.string.favorites_empty_body),
        icon = R.drawable.ic_favorite,
    ) {
        MuseButton(
            text = stringResource(R.string.favorites_empty_action),
            onClick = onBrowse,
            icon = R.drawable.ic_dashboard_filled,
            large = true,
        )
    }
}

@Composable
private fun LoadFailed(error: UiText, onRetry: () -> Unit) {
    EmptyState(
        title = stringResource(R.string.favorites_error_title),
        body = error.resolve(),
        icon = R.drawable.ic_warning,
    ) {
        MuseButton(stringResource(R.string.try_again), onRetry, icon = R.drawable.ic_refresh, large = true)
    }
}

private val FavoriteSort.label: Int
    get() = when (this) {
        FavoriteSort.Recent -> R.string.sort_recent
        FavoriteSort.Artist -> R.string.sort_artist
        FavoriteSort.Date -> R.string.sort_date
    }

@ComponentPreviews
@Composable
private fun FavoritesPreview() = MuseTheme {
    FavoritesContent(
        state = FavoritesState(
            items = List(4) { previewArtwork.copy(id = it.toLong()) },
            content = Content.Ready,
        ),
        onIntent = {},
        contentPadding = PaddingValues(),
    )
}

@ComponentPreviews
@Composable
private fun FavoritesEmptyPreview() = MuseTheme {
    FavoritesContent(FavoritesState(content = Content.Ready), onIntent = {}, contentPadding = PaddingValues())
}
