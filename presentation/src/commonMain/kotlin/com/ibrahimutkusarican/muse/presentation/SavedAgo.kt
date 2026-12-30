package com.ibrahimutkusarican.muse.presentation

import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/** A time in the future is "just now": the clock of the device was changed. */
internal fun savedAgo(savedAt: Instant, now: Instant): UiText {
    val age = now - savedAt
    return when {
        age < 1.minutes -> UiText.JustNow
        age < 1.hours -> UiText.MinutesAgo(age.inWholeMinutes.toInt())
        age < 1.days -> UiText.HoursAgo(age.inWholeHours.toInt())
        else -> UiText.DaysAgo(age.inWholeDays.toInt())
    }
}
