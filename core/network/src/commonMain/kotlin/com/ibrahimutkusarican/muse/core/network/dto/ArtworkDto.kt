package com.ibrahimutkusarican.muse.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One work, with the fields listed in [ARTWORK_FIELDS]. The museum leaves many of them empty, so only [id] is certain.
 */
@Serializable
data class ArtworkDto(
    val id: Long,
    val title: String? = null,
    @SerialName("artist_title") val artistTitle: String? = null,
    @SerialName("artist_display") val artistDisplay: String? = null,
    @SerialName("date_display") val dateDisplay: String? = null,
    /** First year of the work. Negative for BC. Sortable, unlike [dateDisplay]. */
    @SerialName("date_start") val dateStart: Int? = null,
    @SerialName("medium_display") val mediumDisplay: String? = null,
    @SerialName("style_title") val styleTitle: String? = null,
    /** HTML, CC BY 4.0. */
    val description: String? = null,
    @SerialName("short_description") val shortDescription: String? = null,
    /** Null for works without a photo. */
    @SerialName("image_id") val imageId: String? = null,
    val thumbnail: ThumbnailDto? = null,
    @SerialName("is_public_domain") val isPublicDomain: Boolean? = null,
    @SerialName("is_on_view") val isOnView: Boolean? = null,
    @SerialName("gallery_title") val galleryTitle: String? = null,
    val color: ColorDto? = null,
)

/** Size of the original image and a text alternative for it. */
@Serializable
data class ThumbnailDto(
    val width: Int? = null,
    val height: Int? = null,
    @SerialName("alt_text") val altText: String? = null,
)

/** The dominant color of the image, in HSL. */
@Serializable
data class ColorDto(
    val h: Int,
    val s: Int,
    val l: Int,
)

/** The value of the `fields` parameter: every property of [ArtworkDto], and nothing else. */
internal val ARTWORK_FIELDS: String = ArtworkDto.serializer().descriptor.let { descriptor ->
    (0 until descriptor.elementsCount).joinToString(",") { descriptor.getElementName(it) }
}
