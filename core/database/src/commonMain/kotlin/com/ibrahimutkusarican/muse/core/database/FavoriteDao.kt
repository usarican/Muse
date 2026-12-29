package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/** Every order ends with the id, so that works that tie do not swap places. */
@Dao
interface FavoriteDao {

    /** Last saved first. */
    @Query(
        """
        SELECT works.*, favorites.favoritedAt FROM favorites
        INNER JOIN works ON works.id = favorites.workId
        ORDER BY favorites.favoritedAt DESC, works.id
        """,
    )
    fun observeByRecent(): Flow<List<FavoriteWork>>

    /** A to Z. Works without an artist come last. */
    @Query(
        """
        SELECT works.*, favorites.favoritedAt FROM favorites
        INNER JOIN works ON works.id = favorites.workId
        ORDER BY works.artistTitle IS NULL, works.artistTitle COLLATE NOCASE,
            works.title COLLATE NOCASE, works.id
        """,
    )
    fun observeByArtist(): Flow<List<FavoriteWork>>

    /** Oldest work first. Works without a year come last. */
    @Query(
        """
        SELECT works.*, favorites.favoritedAt FROM favorites
        INNER JOIN works ON works.id = favorites.workId
        ORDER BY works.dateStart IS NULL, works.dateStart, works.title COLLATE NOCASE, works.id
        """,
    )
    fun observeByDate(): Flow<List<FavoriteWork>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE workId = :workId)")
    fun observeIsFavorite(workId: Long): Flow<Boolean>

    /** The work has to be saved already. */
    @Upsert
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE workId = :workId")
    suspend fun remove(workId: Long)
}
