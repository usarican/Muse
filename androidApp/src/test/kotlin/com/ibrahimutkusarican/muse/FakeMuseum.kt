package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkResponseDto
import com.ibrahimutkusarican.muse.core.network.dto.ConfigDto
import com.ibrahimutkusarican.muse.core.network.dto.PaginationDto

/** A museum with six works, "Work 1" to "Work 6". A search finds the works whose title contains the query. */
class FakeMuseum : ArtworkApi {
    @Volatile
    var isOffline = false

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

    private fun <T> answer(value: () -> T): DomainResult<T, DataError.Remote> =
        if (isOffline) DomainResult.Failure(DataError.Remote.NoInternet) else DomainResult.Success(value())

    private companion object {
        val config = ConfigDto(iiifUrl = "https://images.test")
    }
}
