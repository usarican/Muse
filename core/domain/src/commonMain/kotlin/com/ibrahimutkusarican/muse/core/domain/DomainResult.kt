package com.ibrahimutkusarican.muse.core.domain

/** A value or a [DataError]. Used instead of exceptions between modules. */
sealed interface DomainResult<out T, out E : DataError> {
    data class Success<out T>(val value: T) : DomainResult<T, Nothing>
    data class Failure<out E : DataError>(val error: E) : DomainResult<Nothing, E>
}
