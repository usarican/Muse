package com.ibrahimutkusarican.muse.core.network

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkResponseDto

/** The museum's API. Never throws, except for cancellation. Pages start at 1. */
interface ArtworkApi {

    /** Every work, last updated first. Cannot be filtered, so it includes works without an image. */
    suspend fun artworks(page: Int, limit: Int): DomainResult<ArtworkPageDto, DataError.Remote>

    /**
     * Public domain works that have an image. With a [query], only works that contain all of its words, best matches
     * first. Without one, the best-known works come first.
     *
     * The museum refuses anything past the first 1,000 results, whatever `totalPages` says.
     */
    suspend fun search(query: String?, page: Int, limit: Int): DomainResult<ArtworkPageDto, DataError.Remote>

    suspend fun artwork(id: Long): DomainResult<ArtworkResponseDto, DataError.Remote>
}
