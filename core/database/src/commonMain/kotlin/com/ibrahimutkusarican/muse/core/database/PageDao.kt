package com.ibrahimutkusarican.muse.core.database

import androidx.paging.PagingSource
import androidx.room3.Dao
import androidx.room3.DaoReturnTypeConverters
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import kotlinx.coroutines.flow.Flow

/** Paged lists. Works and their [PageMetaEntity] are only ever written together. */
@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface PageDao {

    @Query(
        """
        SELECT works.* FROM page_works
        INNER JOIN works ON works.id = page_works.workId
        WHERE page_works.`query` = :query
        ORDER BY page_works.position
        """,
    )
    fun pagingSource(query: String): PagingSource<Int, WorkEntity>

    @Query("SELECT * FROM page_meta WHERE `query` = :query")
    suspend fun meta(query: String): PageMetaEntity?

    /** Null if the list was never loaded. Its age and size come from the same moment. */
    @Query(
        """
        SELECT cachedAt, (SELECT COUNT(*) FROM page_works WHERE page_works.`query` = page_meta.`query`) AS size
        FROM page_meta WHERE `query` = :query
        """,
    )
    fun observeSavedPages(query: String): Flow<SavedPages?>

    /** Saves the first page and drops what the list held before. */
    @Transaction
    suspend fun replaceWithFirstPage(meta: PageMetaEntity, works: List<WorkEntity>) {
        deleteMeta(meta.query)
        insertMeta(meta)
        addWorks(meta.query, firstPosition = 0, works)
    }

    /**
     * Saves a later page. Returns false, and saves nothing, if the list is no longer there:
     * the cache was cleared while the page was loading.
     */
    @Transaction
    suspend fun appendPage(
        query: String,
        nextPage: Int?,
        totalPages: Int,
        works: List<WorkEntity>,
    ): Boolean {
        if (updateMeta(query, nextPage, totalPages) == 0) return false
        addWorks(query, firstPosition = nextPosition(query), works)
        return true
    }

    // The rest are steps of the two transactions above. Room does not allow private ones.

    private suspend fun addWorks(query: String, firstPosition: Int, works: List<WorkEntity>) {
        upsertWorks(works)
        insertPageWorks(
            works.mapIndexed { index, work ->
                PageWorkEntity(query, workId = work.id, position = firstPosition + index)
            },
        )
    }

    // page_works goes with it, through its foreign key.
    @Query("DELETE FROM page_meta WHERE `query` = :query")
    suspend fun deleteMeta(query: String)

    @Insert
    suspend fun insertMeta(meta: PageMetaEntity)

    @Query(
        "UPDATE page_meta SET nextPage = :nextPage, totalPages = :totalPages WHERE `query` = :query",
    )
    suspend fun updateMeta(query: String, nextPage: Int?, totalPages: Int): Int

    @Query("SELECT COALESCE(MAX(position) + 1, 0) FROM page_works WHERE `query` = :query")
    suspend fun nextPosition(query: String): Int

    @Upsert
    suspend fun upsertWorks(works: List<WorkEntity>)

    // IGNORE: the museum's list can shift between two requests, so a work can come back on the
    // next page. It keeps its first place, because a list must not hold the same id twice.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPageWorks(works: List<PageWorkEntity>)
}
