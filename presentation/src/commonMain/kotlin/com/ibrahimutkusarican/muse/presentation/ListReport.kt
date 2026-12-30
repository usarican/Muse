package com.ibrahimutkusarican.muse.presentation

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState

/** What a paged list on screen says about itself. Only the list knows it, so the views pass it on. */
internal data class ListReport(val loadStates: CombinedLoadStates, val itemCount: Int) {

    private val refreshes = listOfNotNull(loadStates.mediator?.refresh, loadStates.source.refresh)

    val isLoading: Boolean = refreshes.any { it is LoadState.Loading }

    /** The museum is being asked for a new first page. */
    val isRefreshing: Boolean = loadStates.mediator?.refresh is LoadState.Loading

    /** A new object for every failure, so two failures in a row can be told apart. */
    val refreshFailure: Throwable? = refreshes.firstNotNullOfOrNull { (it as? LoadState.Error)?.error }

    val appendFailure: Throwable? = (loadStates.mediator?.append as? LoadState.Error)?.error
}
