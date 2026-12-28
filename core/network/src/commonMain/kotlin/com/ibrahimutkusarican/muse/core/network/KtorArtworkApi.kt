package com.ibrahimutkusarican.muse.core.network

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.network.dto.ARTWORK_FIELDS
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class KtorArtworkApi(private val client: HttpClient) : ArtworkApi {

    override suspend fun artworks(page: Int, limit: Int): DomainResult<ArtworkPageDto, DataError.Remote> =
        remoteCall {
            client.get("artworks") { page(page, limit) }.body()
        }

    override suspend fun search(
        query: String?,
        page: Int,
        limit: Int,
    ): DomainResult<ArtworkPageDto, DataError.Remote> =
        remoteCall {
            client.get("artworks/search") {
                page(page, limit)
                if (!query.isNullOrBlank()) parameter("q", query)
                parameter("query[bool][must][0][term][is_public_domain]", true)
                parameter("query[bool][must][1][exists][field]", "image_id")
            }.body()
        }

    override suspend fun artwork(id: Long): DomainResult<ArtworkResponseDto, DataError.Remote> =
        remoteCall {
            client.get("artworks/$id") { parameter("fields", ARTWORK_FIELDS) }.body()
        }

    private fun HttpRequestBuilder.page(page: Int, limit: Int) {
        parameter("page", page)
        parameter("limit", limit)
        parameter("fields", ARTWORK_FIELDS)
    }
}
