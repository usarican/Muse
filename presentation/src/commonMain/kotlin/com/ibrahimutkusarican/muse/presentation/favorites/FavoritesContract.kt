package com.ibrahimutkusarican.muse.presentation.favorites

import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content

data class FavoritesState(
    /** Empty and [Content.Ready]: "Start your own gallery". */
    val items: List<ArtworkUi> = emptyList(),
    val sort: FavoriteSort = FavoriteSort.Recent,
    val content: Content = Content.Loading,
)

sealed interface FavoritesIntent {
    data class ChangeSort(val sort: FavoriteSort) : FavoritesIntent

    /** Undo is offered through the `MessageCenter`, because it has to work on the next screen too. */
    data class Remove(val id: Long) : FavoritesIntent
    data class OpenArtwork(val id: Long) : FavoritesIntent
    data object BrowseDiscover : FavoritesIntent
    data object Retry : FavoritesIntent
}

sealed interface FavoritesEffect {
    data object NavigateToDiscover : FavoritesEffect
    data class NavigateToDetail(val id: Long) : FavoritesEffect
}
