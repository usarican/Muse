package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.toLocalDataError
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult

/** Runs a database call. Anything that is not a database error, such as cancellation, is thrown again. */
internal suspend fun <T> localCall(block: suspend () -> T): DomainResult<T, DataError.Local> =
    try {
        DomainResult.Success(block())
    } catch (e: Exception) {
        DomainResult.Failure(e.toLocalDataError() ?: throw e)
    }

/** The next step, if this one worked. */
internal inline fun <T, R> DomainResult<T, DataError>.then(
    next: (T) -> DomainResult<R, DataError>,
): DomainResult<R, DataError> = when (this) {
    is DomainResult.Success -> next(value)
    is DomainResult.Failure -> this
}
