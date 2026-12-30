package com.ibrahimutkusarican.muse.presentation

/**
 * What to tell the user. Each platform turns it into words, so that translations and plurals stay native. The
 * wording lives there too: the names here only say what is meant.
 */
sealed interface UiText {

    // Errors: DataError
    data object NoInternet : UiText
    data object Timeout : UiText

    /** The museum answered with an error, or with something that is not an answer. */
    data object MuseumNotResponding : UiText
    data object DiskFull : UiText
    data object StorageFailed : UiText

    // Errors: GuideError
    data object GuideNotReady : UiText
    data object GuideDownloadFailed : UiText
    data object GuideBlocked : UiText

    /** "Try again later", not "try again": the device allows no more answers for now. */
    data object GuideQuotaExceeded : UiText
    data object GuideFailed : UiText

    // Ages, for "saved 2 h ago"
    data object JustNow : UiText
    data class MinutesAgo(val minutes: Int) : UiText
    data class HoursAgo(val hours: Int) : UiText
    data class DaysAgo(val days: Int) : UiText

    // Messages and their buttons
    data class FavoriteRemoved(val title: String) : UiText
    data object CacheCleared : UiText
    data object Undo : UiText
    data object Retry : UiText
}
