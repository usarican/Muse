package com.ibrahimutkusarican.muse.presentation

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.ibrahimutkusarican.muse.core.domain.DataError

/** The end of a paged list. */
sealed interface Footer {
    data object Idle : Footer
    data object LoadingMore : Footer

    /** Comes with "Retry". */
    data class Error(val error: UiText) : Footer
    data object EndReached : Footer

    /** That is everything saved on this device. Comes with "Try again". */
    data class Offline(val savedAgo: UiText) : Footer
}

/** [savedAgo] is null when nothing is saved: then being offline is an error like any other. */
fun CombinedLoadStates.toFooter(savedAgo: UiText?): Footer {
    val appends = listOfNotNull(mediator?.append, source.append)
    // Paging loads no further pages while the refresh is failed, so the end of the list has to offer the retry.
    val failure = (appends + listOfNotNull(mediator?.refresh)).firstNotNullOfOrNull { it as? LoadState.Error }
    return when {
        appends.any { it is LoadState.Loading } -> Footer.LoadingMore
        failure != null -> {
            val error = failure.error.toDataError()
            if (error == DataError.Remote.NoInternet && savedAgo != null) {
                Footer.Offline(savedAgo)
            } else {
                Footer.Error(error.toUiText())
            }
        }
        appends.all { it.endOfPaginationReached } -> Footer.EndReached
        else -> Footer.Idle
    }
}
