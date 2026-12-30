package com.ibrahimutkusarican.muse.core.database

import androidx.sqlite.SQLiteException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first

class WorkDaoTest {

    @Test
    fun `clearing the cache keeps favorites and recent searches`() = databaseTest { db ->
        val favorite = work(1, description = "Kept in full")
        db.pageDao().replaceWithFirstPage(meta(), listOf(favorite, work(2)))
        db.workDao().upsert(work(3))
        db.favoriteDao().add(FavoriteEntity(1, at(10)))
        db.recentSearchDao().add(RecentSearchEntity("monet", at(0)), keep = 10)

        db.workDao().clearCache()

        assertEquals(
            listOf(FavoriteWork(favorite, at(10))),
            db.favoriteDao().observeByRecent().first(),
        )
        assertNull(db.workDao().observe(2).first())
        assertNull(db.workDao().observe(3).first())
        assertNull(db.pageDao().meta(""))
        assertEquals(listOf("monet"), db.recentSearchDao().observe().first())
    }

    @Test
    fun `a refresh updates a favorite without losing it`() = databaseTest { db ->
        db.workDao().upsert(work(1, title = "Old title"))
        db.favoriteDao().add(FavoriteEntity(1, at(10)))

        db.pageDao().replaceWithFirstPage(meta(), listOf(work(1, title = "New title")))

        val favorite = db.favoriteDao().observeByRecent().first().single()
        assertEquals("New title", favorite.work.title)
        assertEquals(at(10), favorite.favoritedAt)
    }

    @Test
    fun `the database refuses to delete a work that is a favorite`() = databaseTest { db ->
        db.workDao().upsert(work(1))
        db.favoriteDao().add(FavoriteEntity(1, at(0)))

        assertFailsWith<SQLiteException> { db.execute("DELETE FROM works") }
    }
}
