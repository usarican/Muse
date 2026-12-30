package com.ibrahimutkusarican.muse.presentation

import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException

fun DataError.toUiText(): UiText = when (this) {
    DataError.Remote.NoInternet -> UiText.NoInternet
    DataError.Remote.Timeout -> UiText.Timeout
    is DataError.Remote.Server, DataError.Remote.Serialization -> UiText.MuseumNotResponding
    DataError.Local.DiskFull -> UiText.DiskFull
    DataError.Local.Unknown -> UiText.StorageFailed
}

fun GuideError.toUiText(): UiText = when (this) {
    GuideError.NotReady -> UiText.GuideNotReady
    GuideError.DownloadFailed -> UiText.GuideDownloadFailed
    GuideError.Blocked -> UiText.GuideBlocked
    GuideError.QuotaExceeded -> UiText.GuideQuotaExceeded
    GuideError.EmptyAnswer, GuideError.Unknown -> UiText.GuideFailed
}

/** Unwraps what Paging carried. */
internal fun Throwable.toDataError(): DataError = (this as? DataErrorException)?.error ?: DataError.Local.Unknown
