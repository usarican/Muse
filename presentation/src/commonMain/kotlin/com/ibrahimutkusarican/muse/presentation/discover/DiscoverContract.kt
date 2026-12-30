package com.ibrahimutkusarican.muse.presentation.discover

import androidx.paging.CombinedLoadStates
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText

data class DiscoverState(
    val todaysPick: ArtworkUi? = null,
    val isTodaysPickFavorite: Boolean = false,
    /** Hides the Guide button on today's pick. */
    val isGuideAvailable: Boolean = false,
    val content: Content = Content.Loading,
    val banner: Banner? = null,
    val footer: Footer = Footer.Idle,
    /** Saved works are on screen while new ones load. */
    val isRefreshing: Boolean = false,
)

sealed interface Banner {
    data object Offline : Banner
    data class RefreshFailed(val savedAgo: UiText) : Banner
}

sealed interface DiscoverIntent {
    /** Send it whenever the load states or the item count of the list change. */
    data class ListChanged(val loadStates: CombinedLoadStates, val itemCount: Int) : DiscoverIntent
    data object Refresh : DiscoverIntent

    /** For the full-screen error, the banner and the footer. */
    data object Retry : DiscoverIntent
    data object ToggleTodaysPickFavorite : DiscoverIntent
    data class OpenArtwork(val id: Long) : DiscoverIntent
    data class OpenGuide(val id: Long) : DiscoverIntent
}

sealed interface DiscoverEffect {
    data class NavigateToDetail(val id: Long, val openGuide: Boolean) : DiscoverEffect

    /** Call refresh() on the list. */
    data object RefreshList : DiscoverEffect

    /** Call retry() on the list. */
    data object RetryList : DiscoverEffect
}
