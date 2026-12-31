package com.ibrahimutkusarican.muse.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal const val BASE_URL = "https://api.artic.edu/api/v1/"
internal const val REQUEST_TIMEOUT_MS = 30_000L
private const val CONNECT_TIMEOUT_MS = 10_000L
private const val SOCKET_TIMEOUT_MS = 15_000L

/**
 * The value of the `AIC-User-Agent` header. The museum asks every app to say who it is and how to reach its maker.
 * Its image server turns away iOS without it.
 */
const val MUSEUM_USER_AGENT = "Muse ($API_CONTACT)"

/** OkHttp on Android, Darwin on iOS. */
internal expect fun platformEngine(): HttpClientEngine

internal fun museHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    // 4xx and 5xx throw, so remoteCall sees them.
    expectSuccess = true
    defaultRequest {
        url(BASE_URL)
        header("AIC-User-Agent", MUSEUM_USER_AGENT)
    }
    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
        connectTimeoutMillis = CONNECT_TIMEOUT_MS
        socketTimeoutMillis = SOCKET_TIMEOUT_MS
    }
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}
