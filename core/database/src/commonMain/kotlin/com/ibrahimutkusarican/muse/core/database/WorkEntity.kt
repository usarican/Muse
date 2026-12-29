package com.ibrahimutkusarican.muse.core.database

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.time.Instant

/** One work, stored once however many lists it is in. Writing it again replaces every column. */
@Entity(tableName = "works")
data class WorkEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artistTitle: String?,
    val artistDisplay: String?,
    /** Free text for people, such as "c. 1890". Sort by [dateStart]. */
    val dateDisplay: String?,
    val dateStart: Int?,
    val mediumDisplay: String?,
    val styleTitle: String?,
    val description: String?,
    val shortDescription: String?,
    val galleryTitle: String?,
    val isOnView: Boolean,
    val isPublicDomain: Boolean,
    val imageId: String?,
    /** `config.iiif_url` of the response this work came from. Needed to build image URLs offline. */
    val iiifUrl: String,
    val imageAltText: String?,
    val cachedAt: Instant,
)
