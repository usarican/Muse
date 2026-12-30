package com.ibrahimutkusarican.muse.presentation.search

import androidx.paging.CombinedLoadStates
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText

data class SearchState(
    val query: String = "",
    /** Empty unless [isSmart]. */
    val chips: List<FilterChip> = emptyList(),
    /** The model understood the query. */
    val isSmart: Boolean = false,
    /** The model can be used, so the start may say "Understood on device". */
    val isSmartSearchAvailable: Boolean = false,
    /** Shows the "Demo" label. */
    val isDemoGuide: Boolean = false,
    /** Newest first. */
    val recent: List<String> = emptyList(),
    val content: SearchContent = SearchContent.Start,
    val footer: Footer = Footer.Idle,
)

data class FilterChip(val kind: ChipKind, val label: String)

enum class ChipKind { Color, Mood, Subject, Period, Keyword }

sealed interface SearchContent {
    data object Start : SearchContent
    data object Loading : SearchContent
    data object Results : SearchContent

    /** [removable] is the chip that most likely rules out the works. Null if removing one would not help. */
    data class Empty(val removable: FilterChip?) : SearchContent
    data class Error(val error: UiText) : SearchContent
}

/** This screen's MVI intent. `SearchIntent` is already the domain's word for an interpreted query. */
sealed interface SearchAction {
    /** Send it whenever the load states or the item count of the list change. */
    data class ListChanged(val loadStates: CombinedLoadStates, val itemCount: Int) : SearchAction
    data class ChangeQuery(val text: String) : SearchAction
    data object Submit : SearchAction
    data class RemoveChip(val chip: FilterChip) : SearchAction
    data object UseKeywords : SearchAction
    data object Clear : SearchAction
    data object ClearRecent : SearchAction
    data object Retry : SearchAction
    data class OpenArtwork(val id: Long) : SearchAction

    /** Offered with an error: favorites open without a connection. */
    data object BrowseFavorites : SearchAction
}

sealed interface SearchEffect {
    /** Call retry() on the list. */
    data object RetryList : SearchEffect
}
