package com.ibrahimutkusarican.muse.core.database

import app.cash.turbine.test
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FavoriteDaoTest {

    @Test
    fun `recent puts the last saved work first`() = databaseTest { db ->
        db.addFavorite(work(1), savedAt = 10)
        db.addFavorite(work(2), savedAt = 30)
        db.addFavorite(work(3), savedAt = 20)

        assertEquals(listOf(2L, 3L, 1L), db.favoriteDao().observeByRecent().ids())
    }

    @Test
    fun `artist goes from A to Z then by title with unknown artists last`() = databaseTest { db ->
        db.addFavorite(work(1, title = "A", artist = null))
        db.addFavorite(work(2, title = "Water Lilies", artist = "Claude Monet"))
        db.addFavorite(work(3, title = "Bathers", artist = "claude monet"))
        db.addFavorite(work(4, title = "Z", artist = "Berthe Morisot"))

        assertEquals(listOf(4L, 3L, 2L, 1L), db.favoriteDao().observeByArtist().ids())
    }

    @Test
    fun `date goes from old to new with unknown years last`() = databaseTest { db ->
        db.addFavorite(work(1, year = null))
        db.addFavorite(work(2, year = 1942))
        db.addFavorite(work(3, year = -500))
        db.addFavorite(work(4, year = 1889))

        assertEquals(listOf(3L, 4L, 2L, 1L), db.favoriteDao().observeByDate().ids())
    }

    @Test
    fun `undo puts a work back in the same place`() = databaseTest { db ->
        val dao = db.favoriteDao()
        db.addFavorite(work(1), savedAt = 10)
        db.addFavorite(work(2), savedAt = 20)
        db.addFavorite(work(3), savedAt = 30)
        val removed = dao.observeByRecent().first().single { it.work.id == 2L }

        dao.remove(2)
        assertEquals(listOf(3L, 1L), dao.observeByRecent().ids())

        dao.add(FavoriteEntity(removed.work.id, removed.favoritedAt))
        assertEquals(listOf(3L, 2L, 1L), dao.observeByRecent().ids())
    }

    @Test
    fun `the heart follows add and remove`() = databaseTest { db ->
        db.workDao().upsert(work(1))

        db.favoriteDao().observeIsFavorite(1).test {
            assertFalse(awaitItem())
            db.favoriteDao().add(FavoriteEntity(1, at(0)))
            assertTrue(awaitItem())
            db.favoriteDao().remove(1)
            assertFalse(awaitItem())
        }
    }

    private suspend fun MuseDatabase.addFavorite(work: WorkEntity, savedAt: Long = 0) {
        workDao().upsert(work)
        favoriteDao().add(FavoriteEntity(work.id, at(savedAt)))
    }

    private suspend fun Flow<List<FavoriteWork>>.ids() = first().map { it.work.id }
}
