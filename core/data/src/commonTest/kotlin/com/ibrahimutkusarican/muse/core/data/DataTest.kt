package com.ibrahimutkusarican.muse.core.data

import androidx.room3.Room
import com.ibrahimutkusarican.muse.core.database.MuseDatabase
import com.ibrahimutkusarican.muse.core.database.buildMuseDatabase
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

/** The real database, in memory, with a fake museum and a fake clock. */
internal class DataTestScope(val database: MuseDatabase, val test: TestScope) {
    val api = FakeArtworkApi()
    val clock = FakeClock()
    val artworks = OfflineFirstArtworkRepository(api, database.pageDao(), database.workDao(), clock)
    val favorites = RoomFavoritesRepository(database.favoriteDao(), clock)
    val recentSearches = RoomRecentSearchRepository(database.recentSearchDao(), clock)
}

internal fun dataTest(block: suspend DataTestScope.() -> Unit) = runTest(timeout = 15.seconds) {
    val database = Room.inMemoryDatabaseBuilder<MuseDatabase>().buildMuseDatabase()
    try {
        DataTestScope(database, this).block()
    } finally {
        database.close()
    }
}

internal fun assertSuccess(result: DomainResult<Unit, DataError>) = assertEquals(DomainResult.Success(Unit), result)
