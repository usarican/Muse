package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkDao {

    /** Emits null while the work is not saved. */
    @Query("SELECT * FROM works WHERE id = :id")
    fun observe(id: Long): Flow<WorkEntity?>

    /** Bytes of text in the works that [clearCache] deletes. 0 right after it. */
    @Query(
        """
        SELECT COALESCE(SUM(
            LENGTH(CAST(title AS BLOB))
            + COALESCE(LENGTH(CAST(artistTitle AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(artistDisplay AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(dateDisplay AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(mediumDisplay AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(styleTitle AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(description AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(shortDescription AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(galleryTitle AS BLOB)), 0)
            + COALESCE(LENGTH(CAST(imageId AS BLOB)), 0)
            + LENGTH(CAST(iiifUrl AS BLOB))
            + COALESCE(LENGTH(CAST(imageAltText AS BLOB)), 0)
        ), 0)
        FROM works WHERE id NOT IN (SELECT workId FROM favorites)
        """,
    )
    fun observeCacheSize(): Flow<Long>

    @Upsert
    suspend fun upsert(work: WorkEntity)

    /** Forgets every list and every work that is not a favorite. Recent searches stay. */
    @Transaction
    suspend fun clearCache() {
        deleteAllPages()
        deleteAllButFavorites()
    }

    // page_works goes with it, through its foreign key.
    @Query("DELETE FROM page_meta")
    suspend fun deleteAllPages()

    @Query("DELETE FROM works WHERE id NOT IN (SELECT workId FROM favorites)")
    suspend fun deleteAllButFavorites()
}
