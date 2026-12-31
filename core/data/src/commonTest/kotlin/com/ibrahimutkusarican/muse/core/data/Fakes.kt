package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkResponseDto
import com.ibrahimutkusarican.muse.core.network.dto.ConfigDto
import com.ibrahimutkusarican.muse.core.network.dto.PaginationDto
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal const val IIIF_URL = "https://example.org/iiif/2"

internal class FakeClock(private var time: Instant = Instant.fromEpochSeconds(1_000_000)) : Clock {
    override fun now(): Instant = time

    fun advanceBy(duration: Duration) {
        time += duration
    }
}

/** A museum with [totalWorks] works. Their ids are their places in every list, from 1. */
internal class FakeArtworkApi(var totalWorks: Int = 100) : ArtworkApi {

    /** When set, every call fails with it. */
    var error: DataError.Remote? = null

    /** Runs while a request is on its way. */
    var onRequest: suspend () -> Unit = {}

    /** Every request, such as "search null 1" or "artwork 7". */
    val requests = mutableListOf<String>()

    override suspend fun artworks(page: Int, limit: Int) = error("Discover and Search use search()")

    override suspend fun search(
        query: String?,
        page: Int,
        limit: Int,
    ): DomainResult<ArtworkPageDto, DataError.Remote> = answer("search $query $page") {
        val offset = (page - 1) * limit
        ArtworkPageDto(
            pagination = PaginationDto(
                total = totalWorks,
                limit = limit,
                offset = offset,
                totalPages = (totalWorks + limit - 1) / limit,
                currentPage = page,
            ),
            data = (offset + 1..minOf(offset + limit, totalWorks)).map { dto(it.toLong()) },
            config = ConfigDto(IIIF_URL),
        )
    }

    override suspend fun artwork(id: Long): DomainResult<ArtworkResponseDto, DataError.Remote> =
        answer("artwork $id") { ArtworkResponseDto(dto(id), ConfigDto(IIIF_URL)) }

    private suspend fun <T> answer(request: String, value: () -> T): DomainResult<T, DataError.Remote> {
        requests += request
        onRequest()
        return error?.let { DomainResult.Failure(it) } ?: DomainResult.Success(value())
    }
}

internal fun dto(id: Long) = ArtworkDto(id = id, title = "Work $id", imageId = "image-$id")

internal class FakeImageCache : ImageCache {
    val saved = MutableStateFlow<Set<String>>(emptySet())

    override suspend fun size(keep: Set<String>) = (saved.value - keep).size * IMAGE_SIZE

    override suspend fun clear(keep: Set<String>) = saved.update { it intersect keep }

    override suspend fun save(urls: Set<String>) = saved.update { it + urls }

    companion object {
        const val IMAGE_SIZE = 1_000L
    }
}
