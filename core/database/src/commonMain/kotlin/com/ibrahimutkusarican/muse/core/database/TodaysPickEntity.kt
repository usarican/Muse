package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** The work on top of Discover. There is at most one row. It goes away with its work when the cache is cleared. */
@Entity(
    tableName = "todays_pick",
    foreignKeys = [
        ForeignKey(
            entity = WorkEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workId")],
)
data class TodaysPickEntity(
    /** The local day it was chosen for, in days since 1970. */
    val day: Long,
    val workId: Long,
    @PrimaryKey val id: Int = 0,
)
