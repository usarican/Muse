package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import kotlin.time.Instant

/** Without onDelete, SQLite refuses to delete a work that is still a favorite. */
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
        ),
    ],
)
data class FavoriteEntity(
    @PrimaryKey val workId: Long,
    val favoritedAt: Instant,
)

/** [favoritedAt] comes along so that Undo can put the work back in the same place. */
data class FavoriteWork(
    @Embedded val work: WorkEntity,
    val favoritedAt: Instant,
)
