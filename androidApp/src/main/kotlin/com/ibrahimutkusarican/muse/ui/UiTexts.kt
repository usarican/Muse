package com.ibrahimutkusarican.muse.ui

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.presentation.UiText

/** The words for a [UiText], for screens. */
@Composable
fun UiText.resolve(): String = resolve(LocalResources.current)

fun UiText.resolve(resources: Resources): String = when (this) {
    UiText.NoInternet -> resources.getString(R.string.error_no_internet)
    UiText.Timeout -> resources.getString(R.string.error_timeout)
    UiText.MuseumNotResponding -> resources.getString(R.string.error_museum_not_responding)
    UiText.DiskFull -> resources.getString(R.string.error_disk_full)
    UiText.StorageFailed -> resources.getString(R.string.error_storage_failed)

    UiText.GuideNotReady -> resources.getString(R.string.error_guide_not_ready)
    UiText.GuideDownloadFailed -> resources.getString(R.string.error_guide_download_failed)
    UiText.GuideBlocked -> resources.getString(R.string.error_guide_blocked)
    UiText.GuideQuotaExceeded -> resources.getString(R.string.error_guide_quota_exceeded)
    UiText.GuideFailed -> resources.getString(R.string.error_guide_failed)

    UiText.JustNow -> resources.getString(R.string.age_just_now)
    is UiText.MinutesAgo -> resources.getString(R.string.age_minutes, minutes)
    is UiText.HoursAgo -> resources.getString(R.string.age_hours, hours)
    is UiText.DaysAgo -> resources.getQuantityString(R.plurals.age_days, days, days)

    is UiText.FavoriteRemoved -> resources.getString(R.string.message_favorite_removed, title)
    UiText.CacheCleared -> resources.getString(R.string.message_cache_cleared)
    UiText.Undo -> resources.getString(R.string.undo)
    UiText.Retry -> resources.getString(R.string.retry)
}
