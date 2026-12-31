package com.ibrahimutkusarican.muse.core.network

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkResponseDto
import com.ibrahimutkusarican.muse.core.network.dto.ConfigDto
import com.ibrahimutkusarican.muse.core.network.dto.PaginationDto

/**
 * A museum without a network, for UI tests and debug builds. It has six works, "Work 1" to "Work 6", and a search finds
 * those whose title contains the query.
 */
class FakeMuseum : ArtworkApi {
    private val works = (1L..6L).map {
        ArtworkDto(
            id = it,
            title = "Work $it",
            artistTitle = "Artist $it",
            imageId = "image-$it",
            isPublicDomain = true,
        )
    }

    override suspend fun artworks(page: Int, limit: Int) = answer { page(works) }

    override suspend fun search(query: String?, page: Int, limit: Int) = answer {
        page(works.filter { query == null || it.title.orEmpty().contains(query, ignoreCase = true) })
    }

    override suspend fun artwork(id: Long): DomainResult<ArtworkResponseDto, DataError.Remote> =
        answer { ArtworkResponseDto(works.first { it.id == id }, config) }

    private fun page(works: List<ArtworkDto>) = ArtworkPageDto(PaginationDto(works.size, 20, 0, 1, 1), works, config)

    private fun <T> answer(value: () -> T): DomainResult<T, DataError.Remote> = DomainResult.Success(value())

    private companion object {
        val config = ConfigDto(iiifUrl = "https://images.test")
    }
}
