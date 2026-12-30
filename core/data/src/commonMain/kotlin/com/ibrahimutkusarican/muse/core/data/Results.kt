package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.toLocalDataError
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** Runs a database call. Anything that is not a database error, such as cancellation, is thrown again. */
@Suppress("TooGenericExceptionCaught") // what is not a database error is thrown again
internal suspend fun <T> localCall(block: suspend () -> T): DomainResult<T, DataError.Local> =
    try {
        DomainResult.Success(block())
    } catch (e: Exception) {
        DomainResult.Failure(e.toLocalDataError() ?: throw e)
    }

/** Turns a database error into a last [DomainResult.Failure]. Anything else is thrown again. */
internal fun <T> Flow<T>.asResults(): Flow<DomainResult<T, DataError.Local>> =
    map<T, DomainResult<T, DataError.Local>> { DomainResult.Success(it) }
        .catch { emit(DomainResult.Failure(it.toLocalDataError() ?: throw it)) }

/** The next step, if this one worked. */
internal inline fun <T, R> DomainResult<T, DataError>.then(
    next: (T) -> DomainResult<R, DataError>,
): DomainResult<R, DataError> = when (this) {
    is DomainResult.Success -> next(value)
    is DomainResult.Failure -> this
}
