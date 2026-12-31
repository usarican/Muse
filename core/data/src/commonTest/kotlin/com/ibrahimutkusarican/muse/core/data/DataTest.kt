package com.ibrahimutkusarican.muse.core.data

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import com.ibrahimutkusarican.muse.core.database.MuseDatabase
import com.ibrahimutkusarican.muse.core.database.buildMuseDatabase
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone

/** The real database, in memory, with a fake museum and a fake clock. */
internal class DataTestScope(val database: MuseDatabase, val test: TestScope) {
    val api = FakeArtworkApi()
    val clock = FakeClock()
    val images = FakeImageCache()
    val artworks = OfflineFirstArtworkRepository(
        api,
        database.pageDao(),
        database.workDao(),
        database.favoriteDao(),
        images,
        clock,
    )
    val favorites = RoomFavoritesRepository(database.favoriteDao(), clock)
    val todaysPick =
        RoomTodaysPickRepository(database.todaysPickDao(), database.pageDao(), clock, timeZone = { TimeZone.UTC })
    val recentSearches = RoomRecentSearchRepository(database.recentSearchDao(), clock)
}

internal fun dataTest(
    builder: RoomDatabase.Builder<MuseDatabase> = Room.inMemoryDatabaseBuilder<MuseDatabase>(),
    block: suspend DataTestScope.() -> Unit,
) = runTest(timeout = 15.seconds) {
    val database = builder.buildMuseDatabase()
    try {
        DataTestScope(database, this).block()
    } finally {
        // Closing the database under a query that is still running crashes SQLite, and the whole test run with it.
        backgroundScope.coroutineContext.job.children.toList().forEach { it.cancelAndJoin() }
        database.close()
    }
}

internal fun assertSuccess(result: DomainResult<Unit, DataError>) = assertEquals(DomainResult.Success(Unit), result)

/** The first value of a flow that can be read. */
internal suspend fun <T> Flow<DomainResult<T, DataError.Local>>.firstValue(): T = first().value()

internal fun <T> DomainResult<T, DataError.Local>.value(): T = assertIs<DomainResult.Success<T>>(this).value

/** Every query that joins or looks up works fails from now on. The table stays, because Room watches it. */
internal suspend fun DataTestScope.breakWorks() {
    database.useWriterConnection { it.executeSQL("ALTER TABLE works RENAME COLUMN id TO broken") }
}
