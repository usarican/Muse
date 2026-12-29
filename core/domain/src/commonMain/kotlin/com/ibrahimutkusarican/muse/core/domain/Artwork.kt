package com.ibrahimutkusarican.muse.core.domain

/** One work of the museum. Every text is plain text, no HTML. A field the museum left out is null. */
data class Artwork(
    val id: Long,
    val title: String,
    /** Only the name, such as "Claude Monet". */
    val artist: String?,
    /** Name, nationality and years. Can have several lines, or name a place when the artist is not known. */
    val artistDisplay: String?,
    /** Free text, such as "c. 1890". */
    val date: String?,
    val medium: String?,
    val style: String?,
    /** © Art Institute of Chicago, CC BY 4.0: show the credit wherever this appears. */
    val description: String?,
    val shortDescription: String?,
    /** Where it hangs. Null when it is not on view. */
    val gallery: String?,
    val isOnView: Boolean,
    val isPublicDomain: Boolean,
    /** Null for works without a photo. */
    val image: ArtworkImage?,
)

data class ArtworkImage(
    /** Small, for grids. */
    val gridUrl: String,
    /** Large, for Detail. */
    val detailUrl: String,
    /** Describes the image for screen readers. */
    val altText: String?,
)

/** What the Guide may know about this work. */
fun Artwork.toRecord(): ArtworkRecord = ArtworkRecord(
    title = title,
    artist = artist ?: artistDisplay,
    date = date,
    medium = medium,
    style = style,
    description = description ?: shortDescription,
)
