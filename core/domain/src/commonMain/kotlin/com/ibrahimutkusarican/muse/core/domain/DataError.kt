package com.ibrahimutkusarican.muse.core.domain

sealed interface DataError {
    sealed interface Remote : DataError {
        data object NoInternet : Remote
        data object Timeout : Remote
        data class Server(val code: Int) : Remote
        data object Serialization : Remote
    }
    sealed interface Local : DataError {
        data object DiskFull : Local
        data object Unknown : Local
    }
}
