package com.ibrahimutkusarican.muse.core.network

import co.touchlab.kermit.Logger
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

/** Runs a request together with reading its body, and turns what goes wrong into a [DataError.Remote]. */
@Suppress("TooGenericExceptionCaught") // every failure of a request becomes a DataError
internal suspend fun <T> remoteCall(block: suspend () -> T): DomainResult<T, DataError.Remote> =
    try {
        DomainResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val error = e.toRemoteError()
        // Only the type: Ktor's messages contain the URL, and with it what the user searched for.
        Logger.w { "Request failed with $error, from ${e::class.simpleName}" }
        DomainResult.Failure(error)
    }

private fun Exception.toRemoteError(): DataError.Remote = when {
    this is ResponseException -> DataError.Remote.Server(response.status.value)
    // Before IOException, because timeouts are IOExceptions too. When the connection stalls in the middle of the body,
    // Ktor wraps the timeout in a ClosedByteChannelException, so the causes count as well.
    generateSequence<Throwable>(this) { it.cause }.any { it.isTimeout() } -> DataError.Remote.Timeout
    this is IOException -> DataError.Remote.NoInternet
    // What is left is a body that is not the JSON we expect, or not JSON at all, such as a Wi-Fi login page.
    else -> DataError.Remote.Serialization
}

private fun Throwable.isTimeout(): Boolean =
    this is HttpRequestTimeoutException || this is ConnectTimeoutException || this is SocketTimeoutException
