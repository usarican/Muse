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
