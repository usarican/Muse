package com.ibrahimutkusarican.muse.core.domain

/** Carries a [DataError] through Paging, whose `LoadState.Error` only takes a `Throwable`. Not for anything else. */
class DataErrorException(val error: DataError) : Exception(error.toString())
