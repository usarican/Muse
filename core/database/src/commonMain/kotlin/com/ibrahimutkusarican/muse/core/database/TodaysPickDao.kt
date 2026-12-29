package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TodaysPickDao {

    /** Null while nothing is chosen for [day]. */
    @Query(
        """
        SELECT works.* FROM todays_pick
        INNER JOIN works ON works.id = todays_pick.workId
        WHERE todays_pick.day = :day
        """,
    )
    fun observe(day: Long): Flow<WorkEntity?>

    /**
     * Chooses one of the first [candidates] works of the list [query], but not yesterday's. The day decides which
     * one, so clearing the cache does not bring a new pick as long as the list stays the same.
     */
    @Transaction
    suspend fun choose(day: Long, query: String, candidates: Int) {
        val previous = current()
        if (previous?.day == day) return
        val ids = firstIds(query, candidates)
        if (ids.isEmpty()) return
        val index = day.mod(ids.size)
        val workId = ids[index].takeIf { it != previous?.workId } ?: ids[(index + 1) % ids.size]
        upsert(TodaysPickEntity(day, workId))
    }

    // The rest are steps of the transaction above. Room does not allow private ones.

    @Query("SELECT * FROM todays_pick")
    suspend fun current(): TodaysPickEntity?

    @Query("SELECT workId FROM page_works WHERE `query` = :query ORDER BY position LIMIT :count")
    suspend fun firstIds(query: String, count: Int): List<Long>

    @Upsert
    suspend fun upsert(pick: TodaysPickEntity)
}
