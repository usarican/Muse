package com.ibrahimutkusarican.muse.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One page of works, from the listing or from search. */
@Serializable
data class ArtworkPageDto(
    val pagination: PaginationDto,
    val data: List<ArtworkDto>,
    val config: ConfigDto,
)

/** A single work. */
@Serializable
data class ArtworkResponseDto(
    val data: ArtworkDto,
    val config: ConfigDto,
)

@Serializable
data class PaginationDto(
    val total: Int,
    val limit: Int,
    val offset: Int,
    @SerialName("total_pages") val totalPages: Int,
    @SerialName("current_page") val currentPage: Int,
)

@Serializable
data class ConfigDto(
    /** Base of every image address. */
    @SerialName("iiif_url") val iiifUrl: String,
)
