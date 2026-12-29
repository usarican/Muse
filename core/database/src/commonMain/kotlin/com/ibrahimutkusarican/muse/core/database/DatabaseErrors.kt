package com.ibrahimutkusarican.muse.core.database

import androidx.sqlite.SQLiteException
import com.ibrahimutkusarican.muse.core.domain.DataError

/**
 * What a failed DAO call means for the app. Null if this is not a database error, such as a
 * `CancellationException`: rethrow it then.
 */
fun Throwable.toLocalDataError(): DataError.Local? = when {
    this !is SQLiteException -> null
    // The driver has no code property. It only starts the message with the code.
    message.orEmpty().startsWith("Error code: $SQLITE_FULL,") -> DataError.Local.DiskFull
    else -> DataError.Local.Unknown
}

private const val SQLITE_FULL = 13
