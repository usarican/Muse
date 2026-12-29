package com.ibrahimutkusarican.muse.core.domain

/**
 * What the museum says about one work, and all the Guide may use.
 * Plain text, no HTML. A field the museum left out is null.
 */
data class ArtworkRecord(
    val title: String,
    val artist: String? = null,
    val date: String? = null,
    val medium: String? = null,
    val style: String? = null,
    val description: String? = null,
)
