package com.ibrahimutkusarican.muse.presentation

import androidx.paging.LoadState
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.domain.DataError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class TextsTest {

    private val ago = UiText.HoursAgo(2)

    @Test
    fun `the footer shows all five states`() {
        assertEquals(Footer.Idle, loadStates().toFooter(ago))
        assertEquals(Footer.LoadingMore, loadStates(append = LoadState.Loading).toFooter(ago))
        assertEquals(
            Footer.Error(UiText.Timeout),
            loadStates(append = failed(DataError.Remote.Timeout)).toFooter(ago),
        )
        assertEquals(Footer.EndReached, loadStates(append = end, sourceAppend = end).toFooter(ago))
        assertEquals(
            Footer.Offline(ago),
            loadStates(append = failed(DataError.Remote.NoInternet)).toFooter(ago),
        )
    }

    @Test
    fun `the end is reached only when the saved works are shown too`() {
        assertEquals(Footer.Idle, loadStates(append = end, sourceAppend = idle).toFooter(ago))
    }

    @Test
    fun `a failed refresh stops the list so the footer offers the retry`() {
        assertEquals(Footer.Offline(ago), loadStates(refresh = failed(DataError.Remote.NoInternet)).toFooter(ago))
        assertEquals(
            Footer.Error(UiText.MuseumNotResponding),
            loadStates(refresh = failed(DataError.Remote.Server(500))).toFooter(ago),
        )
    }

    @Test
    fun `no network without a saved list is an error`() {
        assertEquals(
            Footer.Error(UiText.NoInternet),
            loadStates(append = failed(DataError.Remote.NoInternet)).toFooter(null),
        )
    }

    @Test
    fun `an error that is not ours still has a text`() {
        assertEquals(
            Footer.Error(UiText.StorageFailed),
            loadStates(sourceAppend = LoadState.Error(IllegalStateException())).toFooter(ago),
        )
    }

    @Test
    fun `a used up quota has its own text`() {
        val others = (GuideError.entries - GuideError.QuotaExceeded).map { it.toUiText() }

        assertEquals(UiText.GuideQuotaExceeded, GuideError.QuotaExceeded.toUiText())
        assertTrue(UiText.GuideQuotaExceeded !in others)
    }

    @Test
    fun `ages are rounded down to the largest unit`() {
        listOf(
            (-5).minutes to UiText.JustNow,
            59.seconds to UiText.JustNow,
            1.minutes to UiText.MinutesAgo(1),
            119.minutes to UiText.HoursAgo(1),
            47.hours to UiText.DaysAgo(1),
        ).forEach { (age, text) -> assertEquals(text, savedAgo(NOW - age, NOW)) }
    }

    @Test
    fun `a work without an artist uses the first line of the long text`() {
        val work = artwork(1).copy(artist = null, artistDisplay = "Yoruba\nNigeria", date = null)

        assertEquals("Yoruba", work.toUi().subtitle)
        assertEquals("Work 1, Yoruba", work.toUi().imageLabel)
        assertEquals("", work.copy(artistDisplay = null).toUi().subtitle)
    }
}
