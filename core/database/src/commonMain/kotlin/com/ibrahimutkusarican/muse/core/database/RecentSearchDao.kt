package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {

    /** Newest first. */
    @Query("SELECT `query` FROM recent_searches ORDER BY searchedAt DESC, `query`")
    fun observe(): Flow<List<String>>

    /** Saves a search, or moves it to the top, and keeps only the newest [keep]. */
    @Transaction
    suspend fun add(search: RecentSearchEntity, keep: Int) {
        upsert(search)
        deleteAllButNewest(keep)
    }

    @Upsert
    suspend fun upsert(search: RecentSearchEntity)

    @Query(
        """
        DELETE FROM recent_searches WHERE `query` NOT IN (
            SELECT `query` FROM recent_searches ORDER BY searchedAt DESC, `query` LIMIT :keep
        )
        """,
    )
    suspend fun deleteAllButNewest(keep: Int)

    @Query("DELETE FROM recent_searches")
    suspend fun clear()
}
