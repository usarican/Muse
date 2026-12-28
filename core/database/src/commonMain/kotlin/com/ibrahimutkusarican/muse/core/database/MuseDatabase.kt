package com.ibrahimutkusarican.muse.core.database

import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlin.time.Instant

internal const val DATABASE_NAME = "muse.db"

@Database(
    entities = [
        WorkEntity::class,
        PageMetaEntity::class,
        PageWorkEntity::class,
        FavoriteEntity::class,
        RecentSearchEntity::class,
    ],
    version = 1,
)
@ColumnTypeConverters(InstantConverter::class)
@ConstructedBy(MuseDatabaseConstructor::class)
internal abstract class MuseDatabase : RoomDatabase() {
    abstract fun workDao(): WorkDao
    abstract fun pageDao(): PageDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentSearchDao(): RecentSearchDao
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
internal fun RoomDatabase.Builder<MuseDatabase>.buildMuseDatabase(): MuseDatabase =
    setDriver(BundledSQLiteDriver()).build()
