package com.ibrahimutkusarican.muse

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PagedArtworksTest {

    private var works = ids(1..200)
    private var source: WorkSource? = null
    private val counts = mutableListOf<Int>()

    private fun ids(range: IntRange) = range.map { it.toLong() }

    private fun listTest(block: TestScope.(PagedArtworks) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val pager = Pager(PagingConfig(pageSize = 20, prefetchDistance = 6, initialLoadSize = 40)) {
            WorkSource(works).also { source = it }
        }
        val list = PagedArtworks(pager.flow, backgroundScope) { _, count -> counts += count }
        runCurrent()
        block(list)
    }

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val PagedArtworks.ids get() = items.value.map { it.id }

    private fun TestScope.scrollTo(list: PagedArtworks, index: Int) {
        list.onItemVisible(index)
        runCurrent()
    }

    @Test
    fun `the last visible item loads the next page and the ViewModel hears of it`() = listTest { list ->
        assertEquals(ids(1..40), list.ids)

        scrollTo(list, 39)

        assertEquals(ids(1..60), list.ids)
        assertEquals(60, counts.last())
    }

    @Test
    fun `reading the list again does not drop the works above`() = listTest { list ->
        for (last in listOf(39, 59, 79, 99)) scrollTo(list, last)
        val before = list.ids

        source!!.invalidate()
        runCurrent()

        assertEquals(before.first(), list.ids.first())
        assertEquals(ids(1..list.ids.size), list.ids)
    }

    @Test
    fun `works above come up to date when they are visible again`() = listTest { list ->
        for (last in listOf(39, 59, 79, 99)) scrollTo(list, last)
        works = listOf(1000L) + works.drop(1)
        source!!.invalidate()
        runCurrent()

        for (index in 99 downTo 0) scrollTo(list, index)

        assertEquals(1000L, list.ids.first())
    }

    @Test
    fun `a new list does not keep works of the old one`() = listTest { list ->
        for (last in listOf(39, 59, 79, 99)) scrollTo(list, last)
        works = works.reversed()
        source!!.invalidate()
        runCurrent()

        assertEquals(list.ids.distinct(), list.ids)
        for (index in list.ids.indices.reversed()) scrollTo(list, 0)
        assertEquals(works.take(20), list.ids.take(20))
    }
}

/** Reads like Room's: by position, with placeholders, and again around the visible item. */
private class WorkSource(private val works: List<Long>) : PagingSource<Int, ArtworkUi>() {
    override fun getRefreshKey(state: PagingState<Int, ArtworkUi>): Int? =
        state.anchorPosition?.let { maxOf(0, it - state.config.initialLoadSize / 2) }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ArtworkUi> {
        val key = params.key ?: 0
        val start = if (params is LoadParams.Prepend) maxOf(0, key - params.loadSize) else key
        val end = if (params is LoadParams.Prepend) key else minOf(works.size, key + params.loadSize)
        return LoadResult.Page(
            data = works.subList(start, end).map(::work),
            prevKey = start.takeIf { it > 0 },
            nextKey = end.takeIf { it < works.size },
            itemsBefore = start,
            itemsAfter = works.size - end,
        )
    }
}

private fun work(id: Long) = ArtworkUi(
    id = id,
    title = "Work $id",
    artist = null,
    date = null,
    subtitle = "",
    medium = null,
    style = null,
    gallery = null,
    isOnView = false,
    description = null,
    gridImageUrl = null,
    detailImageUrl = null,
    imageLabel = "Work $id",
)
