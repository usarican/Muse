package com.ibrahimutkusarican.muse.core.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import com.ibrahimutkusarican.muse.core.database.WorkEntity
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalPagingApi::class)
class ArtworkRemoteMediatorTest {

    @Test
    fun `nothing saved means refresh`() = dataTest {
        assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
    }

    @Test
    fun `Discover is refreshed after 24 hours`() = dataTest {
        mediator().load(LoadType.REFRESH)

        clock.advanceBy(24.hours - 1.milliseconds)
        assertEquals(InitializeAction.SKIP_INITIAL_REFRESH, mediator().initialize())

        clock.advanceBy(1.milliseconds)
        assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
    }

    @Test
    fun `a search is refreshed after 1 hour`() = dataTest {
        val search = ArtworkList.Search("water lilies")
        mediator(search).load(LoadType.REFRESH)

        clock.advanceBy(1.hours - 1.milliseconds)
        assertEquals(InitializeAction.SKIP_INITIAL_REFRESH, mediator(search).initialize())

        clock.advanceBy(1.milliseconds)
        assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator(search).initialize())
    }

    @Test
    fun `a later page does not make the list younger`() = dataTest {
        mediator().load(LoadType.REFRESH)
        clock.advanceBy(23.hours)
        mediator().load(LoadType.APPEND)
        clock.advanceBy(1.hours)

        assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
    }

    @Test
    fun `a list saved in the future is refreshed`() = dataTest {
        mediator().load(LoadType.REFRESH)
        clock.advanceBy((-1).hours)

        assertEquals(InitializeAction.LAUNCH_INITIAL_REFRESH, mediator().initialize())
    }

    @Test
    fun `pages are loaded in order until the last one`() = dataTest {
        api.totalWorks = 45

        assertEquals(false, mediator().load(LoadType.REFRESH).isEnd())
        assertEquals(false, mediator().load(LoadType.APPEND).isEnd())
        assertEquals(true, mediator().load(LoadType.APPEND).isEnd())
        assertEquals(true, mediator().load(LoadType.APPEND).isEnd())

        assertEquals(listOf("search null 1", "search null 2", "search null 3"), api.requests)
        assertEquals((1L..45L).toList(), savedIds(ArtworkList.Discover))
    }

    @Test
    fun `the list ends at 1000 works even if the museum has more`() = dataTest {
        api.totalWorks = 59_293
        mediator().load(LoadType.REFRESH)
        repeat(48) { assertEquals(false, mediator().load(LoadType.APPEND).isEnd()) }

        assertEquals(true, mediator().load(LoadType.APPEND).isEnd())
        assertEquals("search null 50", api.requests.last())
        assertEquals(true, mediator().load(LoadType.APPEND).isEnd())
        assertEquals(50, api.requests.size)
        assertEquals(1_000, savedIds(ArtworkList.Discover).size)
    }

    @Test
    fun `a search without results ends at once`() = dataTest {
        api.totalWorks = 0

        assertEquals(true, mediator(ArtworkList.Search("xyz")).load(LoadType.REFRESH).isEnd())
    }

    @Test
    fun `nothing comes before the first page`() = dataTest {
        assertEquals(true, mediator().load(LoadType.PREPEND).isEnd())
        assertEquals(emptyList(), api.requests)
    }

    @Test
    fun `a failed refresh keeps the saved works and their age`() = dataTest {
        mediator().load(LoadType.REFRESH)
        val savedAt = clock.now()
        clock.advanceBy(48.hours)
        api.error = DataError.Remote.NoInternet

        val result = mediator().load(LoadType.REFRESH)

        assertEquals(DataError.Remote.NoInternet, result.error())
        assertEquals((1L..20L).toList(), savedIds(ArtworkList.Discover))
        assertEquals(savedAt, database.pageDao().meta("")?.cachedAt)
    }

    @Test
    fun `a failed next page is asked for again`() = dataTest {
        mediator().load(LoadType.REFRESH)
        api.error = DataError.Remote.Timeout
        assertEquals(DataError.Remote.Timeout, mediator().load(LoadType.APPEND).error())

        api.error = null
        assertEquals(false, mediator().load(LoadType.APPEND).isEnd())

        assertEquals(listOf("search null 1", "search null 2", "search null 2"), api.requests)
    }

    @Test
    fun `the list starts again when the cache was cleared`() = dataTest {
        mediator().load(LoadType.REFRESH)
        mediator().load(LoadType.APPEND)
        artworks.clearCache()

        assertEquals(false, mediator().load(LoadType.APPEND).isEnd())

        assertEquals((1L..20L).toList(), savedIds(ArtworkList.Discover))
    }

    @Test
    fun `the list starts again when the cache is cleared while a page loads`() = dataTest {
        mediator().load(LoadType.REFRESH)
        api.onRequest = {
            api.onRequest = {}
            artworks.clearCache()
        }

        assertEquals(false, mediator().load(LoadType.APPEND).isEnd())

        assertEquals(listOf("search null 1", "search null 2", "search null 1"), api.requests)
        assertEquals((1L..20L).toList(), savedIds(ArtworkList.Discover))
    }

    @Test
    fun `each search has its own list`() = dataTest {
        mediator().load(LoadType.REFRESH)
        api.totalWorks = 3
        mediator(ArtworkList.Search("monet")).load(LoadType.REFRESH)

        assertEquals(20, savedIds(ArtworkList.Discover).size)
        assertEquals(3, savedIds(ArtworkList.Search("monet")).size)
    }

    @Test
    fun `upper case and extra spaces are the same search`() = dataTest {
        mediator(ArtworkList.Search("  Water   Lilies ")).load(LoadType.REFRESH)

        val same = mediator(ArtworkList.Search("water lilies"))

        assertEquals(InitializeAction.SKIP_INITIAL_REFRESH, same.initialize())
        assertEquals(listOf("search water lilies 1"), api.requests)
    }

    private fun DataTestScope.mediator(list: ArtworkList = ArtworkList.Discover) =
        ArtworkRemoteMediator(list, api, database.pageDao(), clock)

    // The mediator reads its place from page_meta, not from the state.
    private suspend fun ArtworkRemoteMediator.load(type: LoadType): MediatorResult = load(
        type,
        PagingState(emptyList(), anchorPosition = null, PagingConfig(PAGE_SIZE), leadingPlaceholderCount = 0),
    )

    private fun MediatorResult.isEnd() = assertIs<MediatorResult.Success>(this).endOfPaginationReached

    private fun MediatorResult.error() =
        assertIs<DataErrorException>(assertIs<MediatorResult.Error>(this).throwable).error

    private suspend fun DataTestScope.savedIds(list: ArtworkList): List<Long> {
        val params = PagingSource.LoadParams.Refresh<Int>(null, loadSize = 2_000, placeholdersEnabled = false)
        val page = database.pageDao().pagingSource(list.key).load(params)
        return assertIs<PagingSource.LoadResult.Page<Int, WorkEntity>>(page).data.map { it.id }
    }
}
