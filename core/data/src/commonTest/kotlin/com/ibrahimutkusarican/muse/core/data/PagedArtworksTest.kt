package com.ibrahimutkusarican.muse.core.data

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.hours

/** The whole way, from the museum through the database to what a screen reads. */
class PagedArtworksTest {

    @Test
    fun `the first launch loads works from the museum`() = dataTest {
        val screen = open()

        screen.awaitItems { it.isNotEmpty() }

        assertEquals("Work 1", screen.items.first().title)
        assertEquals("search null 1", api.requests.first())
    }

    @Test
    fun `scrolling loads the next pages until the end`() = dataTest {
        api.totalWorks = 90
        val screen = open()
        val seen = mutableSetOf<Long>()

        screen.awaitItems { items ->
            seen += items.map { it.id }
            if (items.isNotEmpty()) screen.show(items.lastIndex)
            seen.size == 90
        }

        assertEquals((1L..90L).toList(), seen.toList())
        assertEquals((1..5).map { "search null $it" }, api.requests)
    }

    @Test
    fun `a screen that is not scrolled loads three pages and stops`() = dataTest {
        val screen = open()

        screen.awaitItems { it.size == 40 }
        screen.awaitStates { it.mediator?.append is LoadState.NotLoading && api.requests.size == 3 }

        assertEquals((1..3).map { "search null $it" }, api.requests)
    }

    @Test
    fun `fresh saved works are shown without a request`() = dataTest {
        open().awaitStates { it.mediator?.append is LoadState.NotLoading && api.requests.size == 3 }
        api.requests.clear()

        val screen = open()
        screen.awaitItems { it.isNotEmpty() }

        assertEquals("Work 1", screen.items.first().title)
        assertEquals(emptyList(), api.requests)
    }

    @Test
    fun `old saved works stay on screen when the refresh fails`() = dataTest {
        open().awaitItems { it.size >= PAGE_SIZE }
        clock.advanceBy(25.hours)
        api.error = DataError.Remote.NoInternet

        val screen = open()
        val states = screen.awaitStates { it.mediator?.refresh is LoadState.Error }
        screen.awaitItems { it.isNotEmpty() }

        assertEquals(DataError.Remote.NoInternet, states.mediator?.refresh?.error())
        assertEquals("Work 1", screen.items.first().title)
    }

    @Test
    fun `a first launch without a connection is an error and Retry repairs it`() = dataTest {
        api.error = DataError.Remote.NoInternet
        val screen = open()
        val states = screen.awaitStates { it.refresh is LoadState.Error }
        assertEquals(DataError.Remote.NoInternet, states.refresh.error())

        api.error = null
        screen.retry()
        screen.awaitItems { it.isNotEmpty() }

        assertEquals("Work 1", screen.items.first().title)
    }

    @Test
    fun `an open list fills again after the cache is cleared`() = dataTest {
        api.totalWorks = 5
        val screen = open()
        screen.awaitItems { it.size == 5 }

        api.totalWorks = 7
        artworks.clearCache()

        screen.awaitItems { it.size == 7 }
    }

    @Test
    fun `blank words find nothing and ask nothing`() = dataTest {
        val screen = open(ArtworkList.Search("  "))

        screen.awaitStates { it.refresh is LoadState.NotLoading }

        assertEquals(emptyList(), screen.items)
        assertEquals(emptyList(), api.requests)
    }

    private fun DataTestScope.open(list: ArtworkList = ArtworkList.Discover) =
        Screen(artworks.pagedArtworks(list), test)

    private fun LoadState.error() = assertIs<DataErrorException>(assertIs<LoadState.Error>(this).error).error
}

/** Reads a paged list the way a screen does. */
@OptIn(ExperimentalCoroutinesApi::class)
private class Screen(paging: Flow<PagingData<Artwork>>, scope: TestScope) {

    private val presenter =
        object : PagingDataPresenter<Artwork>(StandardTestDispatcher(scope.testScheduler)) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Artwork>) = Unit
        }

    val items: List<Artwork> get() = presenter.snapshot().items

    init {
        scope.backgroundScope.launch { paging.collectLatest(presenter::collectFrom) }
    }

    fun show(index: Int) {
        presenter[index]
    }

    fun retry() = presenter.retry()

    suspend fun awaitStates(isReached: (CombinedLoadStates) -> Boolean): CombinedLoadStates =
        presenter.loadStateFlow.filterNotNull().first(isReached)

    suspend fun awaitItems(isReached: (List<Artwork>) -> Boolean) {
        presenter.onPagesUpdatedFlow.onStart { emit(Unit) }.first { isReached(items) }
    }
}
