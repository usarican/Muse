package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.FavoriteWork
import com.ibrahimutkusarican.muse.core.database.WorkEntity
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkImage
import com.ibrahimutkusarican.muse.core.domain.Favorite
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import kotlin.time.Instant

private const val GRID_WIDTH = 400
private const val DETAIL_WIDTH = 843

internal fun ArtworkPageDto.toEntities(cachedAt: Instant): List<WorkEntity> =
    data.map { it.toEntity(config.iiifUrl, cachedAt) }

/** Descriptions are saved as the museum sends them, in HTML, so a fix to [htmlToText] also reaches saved works. */
internal fun ArtworkDto.toEntity(iiifUrl: String, cachedAt: Instant) = WorkEntity(
    id = id,
    title = title.orNull() ?: "Untitled",
    artistTitle = artistTitle.orNull(),
    artistDisplay = artistDisplay.orNull(),
    dateDisplay = dateDisplay.orNull(),
    dateStart = dateStart,
    mediumDisplay = mediumDisplay.orNull(),
    styleTitle = styleTitle.orNull(),
    description = description.orNull(),
    shortDescription = shortDescription.orNull(),
    galleryTitle = galleryTitle.orNull(),
    isOnView = isOnView ?: false,
    isPublicDomain = isPublicDomain ?: false,
    imageId = imageId.orNull(),
    iiifUrl = iiifUrl,
    imageAltText = thumbnail?.altText.orNull(),
    cachedAt = cachedAt,
)

internal fun WorkEntity.toArtwork() = Artwork(
    id = id,
    title = title,
    artist = artistTitle,
    artistDisplay = artistDisplay,
    date = dateDisplay,
    medium = mediumDisplay,
    style = styleTitle,
    description = description?.htmlToText().orNull(),
    shortDescription = shortDescription?.htmlToText().orNull(),
    gallery = galleryTitle,
    isOnView = isOnView,
    isPublicDomain = isPublicDomain,
    image = imageId?.let { image ->
        ArtworkImage(
            gridUrl = imageUrl(image, GRID_WIDTH),
            detailUrl = imageUrl(image, DETAIL_WIDTH),
            altText = imageAltText,
        )
    },
)

internal fun FavoriteWork.toFavorite() = Favorite(work.toArtwork(), favoritedAt)

private fun WorkEntity.imageUrl(image: String, width: Int) = "$iiifUrl/$image/full/$width,/0/default.jpg"

private fun String?.orNull(): String? = this?.trim()?.ifEmpty { null }
