package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kotlin.time.Instant

/** How far a list has been loaded. There is one row per query. */
@Entity(tableName = "page_meta")
data class PageMetaEntity(
    /** What was searched for. Empty for Discover. */
    @PrimaryKey val query: String,
    /** Null when the end is reached. */
    val nextPage: Int?,
    val totalPages: Int,
    /** When the first page was loaded. Later pages do not change it. */
    val cachedAt: Instant,
)

/** The place of a work in a list. The key allows a work once per list. */
@Entity(
    tableName = "page_works",
    primaryKeys = ["query", "workId"],
    foreignKeys = [
        ForeignKey(
            entity = PageMetaEntity::class,
            parentColumns = ["query"],
            childColumns = ["query"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("query", "position"), Index("workId")],
)
data class PageWorkEntity(
    val query: String,
    val workId: Long,
    val position: Int,
)

/** What is saved of a list. */
data class SavedPages(val cachedAt: Instant, val size: Int)
