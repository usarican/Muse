package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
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

    /** Returns the work as it was saved, for [restore]. */
    @Transaction
    suspend fun remove(workId: Long): WorkEntity? {
        delete(workId)
        return work(workId)
    }

    /** Works also when [work] was deleted in the meantime. If it is still saved, it stays as it is. */
    @Transaction
    suspend fun restore(work: WorkEntity, favorite: FavoriteEntity) {
        insertIfMissing(work)
        add(favorite)
    }

    @Query("DELETE FROM favorites WHERE workId = :workId")
    suspend fun delete(workId: Long)

    @Query("SELECT * FROM works WHERE id = :id")
    suspend fun work(id: Long): WorkEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(work: WorkEntity)
}
