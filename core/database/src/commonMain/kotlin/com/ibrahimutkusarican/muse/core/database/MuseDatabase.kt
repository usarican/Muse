package com.ibrahimutkusarican.muse.core.database

import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.time.Instant

internal const val DATABASE_NAME = "muse.db"

/** Public so that the tests of `core:data` can open it in memory. The app gets the DAOs from Koin. */
@Database(
    entities = [
        WorkEntity::class,
        PageMetaEntity::class,
        PageWorkEntity::class,
        FavoriteEntity::class,
        RecentSearchEntity::class,
        TodaysPickEntity::class,
    ],
    version = 1,
)
@ColumnTypeConverters(InstantConverter::class)
@ConstructedBy(MuseDatabaseConstructor::class)
abstract class MuseDatabase : RoomDatabase() {
    abstract fun workDao(): WorkDao
    abstract fun pageDao(): PageDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun todaysPickDao(): TodaysPickDao
}

// Room generates the actual objects.
@Suppress("KotlinNoActualForExpect")
internal expect object MuseDatabaseConstructor : RoomDatabaseConstructor<MuseDatabase> {
    override fun initialize(): MuseDatabase
}

internal class InstantConverter {
    @ColumnTypeConverter
    fun toMillis(instant: Instant): Long = instant.toEpochMilliseconds()

    @ColumnTypeConverter
    fun toInstant(millis: Long): Instant = Instant.fromEpochMilliseconds(millis)
}

/**
 * The settings that the app and the tests share. There is no destructive migration on purpose:
 * it would delete the favorites. A new version needs a real migration.
 */
fun RoomDatabase.Builder<MuseDatabase>.buildMuseDatabase(): MuseDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO + databaseErrorHandler)
        .build()

/**
 * Room's `PagingSource` watches its tables in a coroutine of its own. If the file cannot be read, that one throws where
 * nobody can catch it, and the app would crash. Whoever reads the data gets the same error and reports it.
 */
private val databaseErrorHandler = CoroutineExceptionHandler { _, error ->
    if (error.toLocalDataError() == null) throw error
}
