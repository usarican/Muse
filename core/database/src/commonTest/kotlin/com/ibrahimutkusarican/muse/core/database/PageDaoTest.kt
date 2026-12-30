package com.ibrahimutkusarican.muse.core.database

import androidx.paging.PagingSource
import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PageDaoTest {

    @Test
    fun `works come back in the order of the pages and not of their ids`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(30), work(10)))
        db.pageDao().appendPage("", nextPage = 3, totalPages = 5, listOf(work(20), work(5)))

        assertEquals(listOf(30L, 10L, 20L, 5L), db.pageDao().ids())
    }

    @Test
    fun `the paging source reads in steps`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(3), work(2), work(1)))
        val source = db.pageDao().pagingSource("")

        val first = source.page(PagingSource.LoadParams.Refresh(null, 2, false))
        val second = source.page(PagingSource.LoadParams.Append(first.nextKey!!, 2, false))

        assertEquals(listOf(3L, 2L), first.data.map { it.id })
        assertEquals(listOf(1L), second.data.map { it.id })
        assertNull(second.nextKey)
    }

    @Test
    fun `lists with different queries do not mix`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(1), work(2)))
        db.pageDao().replaceWithFirstPage(meta("monet"), listOf(work(2), work(3)))
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(4)))

        assertEquals(listOf(4L), db.pageDao().ids())
        assertEquals(listOf(2L, 3L), db.pageDao().ids("monet"))
    }

    @Test
    fun `a work that comes back on the next page keeps its first place`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(1), work(2)))
        db.pageDao().appendPage("", nextPage = 3, totalPages = 5, listOf(work(2), work(3)))

        assertEquals(listOf(1L, 2L, 3L), db.pageDao().ids())
    }

    @Test
    fun `a later page moves nextPage but not the age of the list`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(cachedAt = at(100)), listOf(work(1)))
        db.pageDao().appendPage("", nextPage = null, totalPages = 2, listOf(work(2)))

        assertEquals(PageMetaEntity("", null, totalPages = 2, at(100)), db.pageDao().meta(""))
    }

    @Test
    fun `a page that arrives after the cache was cleared is dropped`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(), listOf(work(1)))
        db.workDao().clearCache()

        assertFalse(db.pageDao().appendPage("", nextPage = 3, totalPages = 5, listOf(work(2))))

        assertTrue(db.pageDao().ids().isEmpty())
        db.workDao().observe(2).test { assertNull(awaitItem()) }
    }

    @Test
    fun `a first page that fails halfway leaves the old list and its meta`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(cachedAt = at(100)), listOf(work(1)))
        db.breakLastStepOfSavingAPage()

        assertFailsWith<SQLiteException> {
            db.pageDao().replaceWithFirstPage(meta(cachedAt = at(200)), listOf(work(2)))
        }

        assertEquals(listOf(1L), db.pageDao().ids())
        assertEquals(meta(cachedAt = at(100)), db.pageDao().meta(""))
        db.workDao().observe(2).test { assertNull(awaitItem()) }
    }

    @Test
    fun `a later page that fails halfway can be asked for again`() = databaseTest { db ->
        db.pageDao().replaceWithFirstPage(meta(nextPage = 2), listOf(work(1)))
        db.breakLastStepOfSavingAPage()

        assertFailsWith<SQLiteException> {
            db.pageDao().appendPage("", nextPage = 3, totalPages = 5, listOf(work(2)))
        }

        assertEquals(2, db.pageDao().meta("")?.nextPage)
        db.workDao().observe(2).test { assertNull(awaitItem()) }
    }

    @Test
    fun `the age and the size reach whoever observes the list`() = databaseTest { db ->
        db.pageDao().observeSavedPages("").test {
            assertNull(awaitItem())
            db.pageDao().replaceWithFirstPage(meta(), listOf(work(1)))
            assertEquals(SavedPages(at(0), size = 1), awaitItem())
        }
    }

    private suspend fun PageDao.ids(query: String = ""): List<Long> =
        pagingSource(query).page(PagingSource.LoadParams.Refresh(null, 100, false))
            .data.map { it.id }

    private suspend fun PagingSource<Int, WorkEntity>.page(params: PagingSource.LoadParams<Int>) =
        load(params) as PagingSource.LoadResult.Page
}
