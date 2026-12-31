package com.ibrahimutkusarican.muse.ui.detail

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.performScrollTo
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.detail.DetailIntent
import com.ibrahimutkusarican.muse.presentation.detail.DetailState
import com.ibrahimutkusarican.muse.presentation.detail.DetailTab
import com.ibrahimutkusarican.muse.presentation.detail.GuideSource
import com.ibrahimutkusarican.muse.presentation.detail.GuideState
import com.ibrahimutkusarican.muse.ui.ScreenTest
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import kotlin.test.Test
import kotlin.test.assertEquals

class DetailScreenTest : ScreenTest<DetailIntent>() {
    private val ready = DetailState(artwork = previewArtwork, content = Content.Ready)

    private fun show(state: DetailState) = show {
        DetailContent(previewArtwork.id, state, { intents += it }, onMainColor = {}, PaddingValues())
    }

    private fun showGuide(guide: GuideState) = show(ready.copy(tab = DetailTab.Guide, guide = guide))

    private fun assertSent(vararg expected: DetailIntent) = assertEquals(expected.toList(), intents.toList())

    @Test
    fun `loading can be left`() {
        show(DetailState())
        assertShown("Loading the work")
        assertMissing("Share")
        click("Back")
        assertSent(DetailIntent.GoBack)
    }

    @Test
    fun `an error offers another try and the way back`() {
        show(DetailState(content = Content.Error(UiText.MuseumNotResponding)))
        assertShown("This work didn’t load", "The museum isn’t responding")
        click("Try again")
        click("Back")
        assertSent(DetailIntent.Retry, DetailIntent.GoBack)
    }

    @Test
    fun `a work shows its record, and no tabs without a Guide`() {
        show(ready.copy(isGuideNoteVisible = true))
        for (text in listOf("The Bedroom", "Oil on canvas", "Post-Impressionism", "On view · Gallery 241")) {
            find(text).performScrollTo()
            assertShown(text)
        }
        assertMissing("Guide")
        find("Read the museum’s description").performScrollTo()
        click("Read the museum’s description")
        find("The on-device Guide isn’t available on this phone. Everything else works the same.").performScrollTo()
        assertSent(DetailIntent.OpenDescription)
    }

    @Test
    fun `a work can be shared and kept`() {
        show(ready)
        click("Share")
        click("Favorite, The Bedroom")
        assertSent(DetailIntent.Share, DetailIntent.ToggleFavorite)
    }

    @Test
    fun `the Guide tab opens`() {
        show(ready.copy(guide = GuideState.Idle))
        click("Guide")
        assertSent(DetailIntent.SelectTab(DetailTab.Guide))
    }

    @Test
    fun `an idle Guide waits to be asked`() {
        showGuide(GuideState.Idle)
        assertShown("On device · Gemini Nano", "The Guide can tell you about this work.")
        click("Ask the Guide")
        assertSent(DetailIntent.RetryGuide)
    }

    @Test
    fun `the Guide tells that it is getting ready`() {
        showGuide(GuideState.Preparing(progress = 0.4f))
        assertShown("Getting the Guide ready. This happens once.")
    }

    @Test
    fun `an answer can be stopped while it is written`() {
        showGuide(GuideState.Streaming("Van Gogh painted"))
        assertShown("Van Gogh painted")
        click("Stop the Guide")
        assertSent(DetailIntent.StopGuide)
    }

    @Test
    fun `a finished answer names its sources and offers other styles`() {
        val done = GuideState.Done("Van Gogh painted his bedroom.")
        val sources = listOf(GuideSource.Title, GuideSource.Date)
        show(ready.copy(tab = DetailTab.Guide, guide = done, guideSources = sources))
        assertShown("Van Gogh painted his bedroom.", "Based on the museum’s record: title, date.")
        assertMissing("Stop the Guide")
        click("For kids")
        assertSent(DetailIntent.ChangeStyle(GuideStyle.Kids))
    }

    @Test
    fun `the demo is labeled as one`() {
        show(ready.copy(tab = DetailTab.Guide, guide = GuideState.Idle, isDemoGuide = true))
        assertShown("Demo · saved answers")
        assertMissing("On device · Gemini Nano")
    }

    @Test
    fun `a failed Guide offers another try and the museum's own words`() {
        showGuide(GuideState.Failed(UiText.GuideFailed))
        assertShown("The Guide lost its thread")
        click("Try again")
        find("Read the museum’s description").performScrollTo()
        click("Read the museum’s description")
        assertSent(DetailIntent.RetryGuide, DetailIntent.OpenDescription)
    }
}
