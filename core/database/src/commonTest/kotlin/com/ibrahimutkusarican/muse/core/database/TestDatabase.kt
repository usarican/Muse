package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Room
import androidx.room3.executeSQL
import androidx.room3.useWriterConnection
import kotlin.time.Instant
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

/** Runs [block] on a new, empty in-memory database with the app's own settings. */
internal fun databaseTest(block: suspend TestScope.(MuseDatabase) -> Unit) = runTest {
    val database = Room.inMemoryDatabaseBuilder<MuseDatabase>().buildMuseDatabase()
    try {
        block(database)
    } finally {
        database.close()
    }
}

/** Makes every insert into page_works fail, which is the last step of saving a page. */
internal suspend fun MuseDatabase.breakLastStepOfSavingAPage() = execute(
    """
    CREATE TEMP TRIGGER fail_page_works BEFORE INSERT ON page_works
    BEGIN SELECT RAISE(ABORT, 'broken by the test'); END
    """,
)

internal suspend fun MuseDatabase.execute(sql: String) =
    useWriterConnection { it.executeSQL(sql) }

internal fun at(seconds: Long): Instant = Instant.fromEpochSeconds(seconds)

internal fun meta(query: String = "", nextPage: Int? = 2, cachedAt: Instant = at(0)) =
    PageMetaEntity(query, nextPage, totalPages = 5, cachedAt)

internal fun work(
    id: Long,
    title: String = "Work $id",
    artist: String? = null,
    year: Int? = null,
    description: String? = null,
) = WorkEntity(
    id = id,
    title = title,
    artistTitle = artist,
    artistDisplay = artist,
    dateDisplay = year?.let { "c. $it" },
    dateStart = year,
    mediumDisplay = null,
    styleTitle = null,
    description = description,
    shortDescription = null,
    galleryTitle = null,
    isOnView = false,
    isPublicDomain = true,
    imageId = "image-$id",
    iiifUrl = "https://example.org/iiif/2",
    imageAltText = null,
    cachedAt = at(0),
)
