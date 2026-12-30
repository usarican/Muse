package com.ibrahimutkusarican.muse.core.network

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

class ArtworkApiTest {

    // Success

    @Test
    fun `a page of the listing is parsed`() = runTest {
        val page = api { json(LIST_JSON) }.artworks(page = 1, limit = 2).value()

        assertEquals(listOf(2848L, 2895L), page.data.map { it.id })
        assertEquals(1, page.pagination.currentPage)
        assertEquals(66834, page.pagination.totalPages)
        assertEquals("https://www.artic.edu/iiif/2", page.config.iiifUrl)
    }

    @Test
    fun `a page of search results is parsed`() = runTest {
        val page = api { json(SEARCH_JSON) }.search("water lilies", page = 1, limit = 2).value()

        assertEquals(2, page.data.size)
        assertTrue(page.data.all { it.imageId != null && it.isPublicDomain == true })
    }

    @Test
    fun `one work is parsed`() = runTest {
        val work = api { json(ARTWORK_JSON) }.artwork(16568).value().data

        assertEquals(16568, work.id)
        assertEquals("Water Lilies", work.title)
        assertEquals("Claude Monet", work.artistTitle)
        assertEquals(1906, work.dateStart)
    }

    @Test
    fun `a work without an image is parsed`() = runTest {
        val work = api { json(NO_IMAGE_JSON) }.artwork(70207).value().data

        assertNull(work.imageId)
        assertNull(work.thumbnail)
        assertNull(work.color)
        assertEquals(-1500, work.dateStart)
    }

    // Requests

    @Test
    fun `search asks for public domain works with an image`() = runTest {
        val request = requestOf { it.search("cats & dogs", page = 3, limit = 20) }

        assertEquals("/api/v1/artworks/search", request.url.encodedPath)
        val parameters = request.url.parameters
        assertEquals("3", parameters["page"])
        assertEquals("20", parameters["limit"])
        assertEquals("true", parameters["query[bool][must][0][term][is_public_domain]"])
        assertEquals("image_id", parameters["query[bool][must][1][exists][field]"])
    }

    @Test
    fun `search asks for works with all the words and the best matches first`() = runTest {
        val parameters = requestOf { it.search("cats & dogs", page = 1, limit = 20) }.url.parameters

        assertEquals("cats & dogs", parameters["q"])
        assertEquals("cats & dogs", parameters["query[bool][must][2][simple_query_string][query]"])
        assertEquals("and", parameters["query[bool][must][2][simple_query_string][default_operator]"])
        assertEquals("NONE", parameters["query[bool][must][2][simple_query_string][flags]"])
    }

    @Test
    fun `search without words only filters`() = runTest {
        for (query in listOf(null, "", " ")) {
            val parameters = requestOf { it.search(query, page = 1, limit = 20) }.url.parameters

            assertFalse("q" in parameters)
            assertFalse(parameters.names().any { "simple_query_string" in it })
        }
    }

    @Test
    fun `every call asks for the same fields`() = runTest {
        // The database keeps one row per work. A call with fewer fields would erase what another one saved.
        val expected = "id,title,artist_title,artist_display,date_display,date_start,medium_display,style_title," +
            "description,short_description,image_id,thumbnail,is_public_domain,is_on_view,gallery_title,color"

        assertEquals(expected, requestOf { it.artworks(1, 20) }.url.parameters["fields"])
        assertEquals(expected, requestOf { it.search("cat", 1, 20) }.url.parameters["fields"])
        assertEquals(expected, requestOf { it.artwork(16568) }.url.parameters["fields"])
    }

    @Test
    fun `every request says who is asking`() = runTest {
        val request = requestOf { it.artwork(16568) }

        assertEquals("Muse ($API_CONTACT)", request.headers["AIC-User-Agent"])
        assertEquals("https://api.artic.edu/api/v1/artworks/16568", request.url.toString().substringBefore('?'))
    }

    // Errors

    @Test
    fun `no connection becomes NoInternet`() = runTest {
        assertEquals(DataError.Remote.NoInternet, errorOf { throw IOException("Unable to resolve host") })
    }

    @Test
    fun `an answer that never comes becomes Timeout`() = runTest {
        assertEquals(DataError.Remote.Timeout, errorOf { awaitCancellation() })
    }

    @Test
    fun `a body that stalls halfway becomes Timeout`() = runTest {
        val body = ByteChannel().apply { cancel(SocketTimeoutException("slow")) }

        assertEquals(DataError.Remote.Timeout, errorOf { respond(body, headers = JSON_HEADERS) })
    }

    @Test
    fun `connect and socket timeouts become Timeout`() = runTest {
        assertEquals(DataError.Remote.Timeout, errorOf { throw ConnectTimeoutException("slow") })
        assertEquals(DataError.Remote.Timeout, errorOf { throw SocketTimeoutException("slow") })
    }

    @Test
    fun `4xx and 5xx become Server with the code`() = runTest {
        val answers = mapOf(
            HttpStatusCode.NotFound to NOT_FOUND_JSON,
            HttpStatusCode.Forbidden to TOO_MANY_RESULTS_JSON,
            HttpStatusCode.TooManyRequests to "",
            HttpStatusCode.BadGateway to "<html></html>",
        )
        for ((status, body) in answers) {
            assertEquals(DataError.Remote.Server(status.value), errorOf { respond(body, status, JSON_HEADERS) })
        }
    }

    @Test
    fun `broken JSON becomes Serialization`() = runTest {
        assertEquals(DataError.Remote.Serialization, errorOf { json(ARTWORK_JSON.dropLast(20)) })
    }

    @Test
    fun `JSON without a required field becomes Serialization`() = runTest {
        assertEquals(DataError.Remote.Serialization, errorOf { json("""{"data": {}}""") })
    }

    @Test
    fun `an HTML page instead of JSON becomes Serialization`() = runTest {
        // What a hotel Wi-Fi answers before you log in.
        val html = headersOf(HttpHeaders.ContentType, ContentType.Text.Html.toString())

        assertEquals(DataError.Remote.Serialization, errorOf { respond("<html></html>", headers = html) })
    }

    @Test
    fun `cancelling the caller is not an error`() = runTest {
        val requested = CompletableDeferred<Unit>()
        val api = api {
            requested.complete(Unit)
            awaitCancellation()
        }
        var result: DomainResult<*, *>? = null

        val job = launch { result = api.artwork(16568) }
        requested.await()
        job.cancel()
        job.join()

        assertTrue(job.isCancelled)
        assertNull(result)
    }
}

private val JSON_HEADERS = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

private fun MockRequestHandleScope.json(body: String) =
    respond(body, headers = JSON_HEADERS)

/** The real client on a fake engine, on the test's clock: timeouts pass without waiting. */
private fun TestScope.api(handler: MockRequestHandler): ArtworkApi {
    val config = MockEngineConfig().apply {
        dispatcher = StandardTestDispatcher(testScheduler)
        addHandler(handler)
    }
    return KtorArtworkApi(museHttpClient(MockEngine(config)))
}

private suspend fun TestScope.errorOf(handler: MockRequestHandler): DataError.Remote =
    when (val result = api(handler).artwork(16568)) {
        is DomainResult.Failure -> result.error
        is DomainResult.Success -> error("Expected a failure, got $result")
    }

private suspend fun TestScope.requestOf(call: suspend (ArtworkApi) -> Unit): HttpRequestData {
    lateinit var request: HttpRequestData
    call(api { request = it; respondError(HttpStatusCode.NotFound) })
    return request
}

private fun <T> DomainResult<T, DataError.Remote>.value(): T = when (this) {
    is DomainResult.Success -> value
    is DomainResult.Failure -> error("Expected a success, got $error")
}
