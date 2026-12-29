package com.ibrahimutkusarican.muse.presentation

import com.ibrahimutkusarican.muse.core.domain.Artwork

/** A work as the screens show it. A null field hides its row. */
data class ArtworkUi(
    val id: Long,
    val title: String,
    val artist: String?,
    val date: String?,
    /** Artist and date in one line. Empty when neither is known. */
    val subtitle: String,
    val medium: String?,
    val style: String?,
    val gallery: String?,
    val isOnView: Boolean,
    /** © Art Institute of Chicago, CC BY 4.0: show the credit wherever this appears. */
    val description: String?,
    /** Small, for grids. */
    val gridImageUrl: String?,
    /** Large, for Detail. */
    val detailImageUrl: String?,
    /** For screen readers: title and artist. */
    val imageLabel: String,
)

fun Artwork.toUi(): ArtworkUi {
    // artistDisplay can have several lines: the name, then the nationality and the years.
    val artist = artist ?: artistDisplay?.lineSequence()?.first()
    return ArtworkUi(
        id = id,
        title = title,
        artist = artist,
        date = date,
        subtitle = listOfNotNull(artist, date).joinToString(" · "),
        medium = medium,
        style = style,
        gallery = gallery,
        isOnView = isOnView,
        description = description ?: shortDescription,
        gridImageUrl = image?.gridUrl,
        detailImageUrl = image?.detailUrl,
        imageLabel = listOfNotNull(title, artist).joinToString(", "),
    )
}
