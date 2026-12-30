package com.ibrahimutkusarican.muse

import androidx.lifecycle.viewModelScope
import androidx.paging.CombinedLoadStates
import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverIntent
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverViewModel
import com.ibrahimutkusarican.muse.presentation.search.SearchAction
import com.ibrahimutkusarican.muse.presentation.search.SearchViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** A paged list for SwiftUI, which has no adapter from Paging itself. It lives as long as its ViewModel. */
class PagedArtworks internal constructor(
    paging: Flow<PagingData<ArtworkUi>>,
    scope: CoroutineScope,
    onListChanged: (CombinedLoadStates, itemCount: Int) -> Unit,
) {
    private val _items = MutableStateFlow<List<ArtworkUi>>(emptyList())
    val items: StateFlow<List<ArtworkUi>> = _items.asStateFlow()

    private val presenter = object : PagingDataPresenter<ArtworkUi>() {
        override suspend fun presentPagingDataEvent(event: PagingDataEvent<ArtworkUi>) = showItems()
    }

    init {
        scope.launch { paging.collectLatest { presenter.collectFrom(it) } }
        scope.launch {
            combine(presenter.loadStateFlow.filterNotNull(), items) { states, items -> states to items.size }
                .collect { (states, count) -> onListChanged(states, count) }
        }
    }

    /** Where [items] starts in the whole list. */
    private var offset = 0

    /**
     * After every new page Paging reads the list again, around the last visible item, and forgets the works far
     * above it. SwiftUI would jump if they went away, so they stay as they were until they are visible again.
     */
    private fun showItems() {
        val snapshot = presenter.snapshot()
        val loaded = snapshot.items
        val missing = snapshot.placeholdersBefore
        val above = if (offset == 0 && missing <= items.value.size) items.value.take(missing) else null
        val ids = loaded.mapTo(mutableSetOf()) { it.id }
        // A work that is in both means that this is a new list, so the old works do not belong to it.
        val isSameList = above != null && above.none { it.id in ids }
        offset = if (isSameList) 0 else missing
        _items.value = if (isSameList) above.orEmpty() + loaded else loaded
    }

    /** Call it when an item comes on screen. Reading the item is what makes Paging load the next page. */
    fun onItemVisible(index: Int) {
        val position = index + offset
        if (position in 0 until presenter.size) presenter[position]
    }

    fun retry() = presenter.retry()

    fun refresh() = presenter.refresh()
}

fun pagedArtworks(viewModel: DiscoverViewModel) = PagedArtworks(
    viewModel.artworks,
    viewModel.viewModelScope,
) { states, count ->
    viewModel.onIntent(DiscoverIntent.ListChanged(states, count))
}

fun pagedArtworks(viewModel: SearchViewModel) = PagedArtworks(
    viewModel.results,
    viewModel.viewModelScope,
) { states, count ->
    viewModel.onAction(SearchAction.ListChanged(states, count))
}
