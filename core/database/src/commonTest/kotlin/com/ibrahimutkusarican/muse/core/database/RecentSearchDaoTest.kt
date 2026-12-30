package com.ibrahimutkusarican.muse.core.database

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first

class RecentSearchDaoTest {

    @Test
    fun `only the newest searches are kept with the last one first`() = databaseTest { db ->
        val dao = db.recentSearchDao()
        listOf("cats", "monet", "blue").forEachIndexed { index, query ->
            dao.add(RecentSearchEntity(query, at(index.toLong())), keep = 2)
        }

        assertEquals(listOf("blue", "monet"), dao.observe().first())
    }

    @Test
    fun `searching again moves a search to the top`() = databaseTest { db ->
        val dao = db.recentSearchDao()
        dao.add(RecentSearchEntity("monet", at(1)), keep = 10)
        dao.add(RecentSearchEntity("cats", at(2)), keep = 10)
        dao.add(RecentSearchEntity("monet", at(3)), keep = 10)

        assertEquals(listOf("monet", "cats"), dao.observe().first())
    }

    @Test
    fun `clear removes them all`() = databaseTest { db ->
        db.recentSearchDao().add(RecentSearchEntity("monet", at(1)), keep = 10)

        db.recentSearchDao().clear()

        assertEquals(emptyList(), db.recentSearchDao().observe().first())
    }
}
