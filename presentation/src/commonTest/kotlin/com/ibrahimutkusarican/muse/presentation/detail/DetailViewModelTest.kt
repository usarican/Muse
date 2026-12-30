package com.ibrahimutkusarican.muse.presentation.detail

import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.ViewModelTestScope
import com.ibrahimutkusarican.muse.presentation.artwork
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DetailViewModelTest {

    private fun ViewModelTestScope.open(openGuide: Boolean = false) =
        open(DetailViewModel(7, openGuide, artworks, favorites, guide, messageCenter, navigator))

    private fun ViewModelTestScope.send(viewModel: DetailViewModel, vararg intents: DetailIntent) {
        intents.forEach(viewModel::onIntent)
        settle()
    }

    private val DetailViewModel.guide get() = state.value.guide

    // The work

    @Test
    fun `a work that is not saved is loaded`() = viewModelTest {
        val viewModel = open()

        assertEquals(Content.Ready, viewModel.state.value.content)
        assertEquals("Work 7", viewModel.state.value.artwork?.title)
    }

    @Test
    fun `a work that cannot be loaded is an error and Retry repairs it`() = viewModelTest {
        artworks.refreshError = DataError.Remote.NoInternet
        val viewModel = open()
        assertEquals(Content.Error(UiText.NoInternet), viewModel.state.value.content)

        artworks.refreshError = null
        send(viewModel, DetailIntent.Retry)
        assertEquals(Content.Ready, viewModel.state.value.content)
    }

    @Test
    fun `a saved work opens offline without a message`() = viewModelTest {
        artworks.works.value = mapOf(7L to artwork(7))
        artworks.refreshError = DataError.Remote.NoInternet
        val viewModel = open()

        assertEquals(Content.Ready, viewModel.state.value.content)
        assertEquals(emptyList(), texts)
    }

    @Test
    fun `a saved work stays when the museum fails`() = viewModelTest {
        artworks.works.value = mapOf(7L to artwork(7))
        artworks.refreshError = DataError.Remote.Timeout
        val viewModel = open()

        assertEquals(Content.Ready, viewModel.state.value.content)
        assertEquals(listOf<UiText>(UiText.Timeout), texts)
    }

    @Test
    fun `a database that cannot be read is an error and Retry reads it again`() = viewModelTest {
        artworks.readError.value = DataError.Local.Unknown
        val viewModel = open()
        assertEquals(Content.Error(UiText.StorageFailed), viewModel.state.value.content)

        artworks.readError.value = null
        send(viewModel, DetailIntent.Retry)
        assertEquals(Content.Ready, viewModel.state.value.content)
    }

    @Test
    fun `clearing the cache does not empty an open work`() = viewModelTest {
        val viewModel = open()

        artworks.works.value = emptyMap()
        settle()

        assertEquals("Work 7", viewModel.state.value.artwork?.title)
        assertEquals(Content.Ready, viewModel.state.value.content)
    }

    @Test
    fun `the heart follows the database`() = viewModelTest {
        val viewModel = open()

        send(viewModel, DetailIntent.ToggleFavorite)
        assertTrue(viewModel.state.value.isFavorite)
        send(viewModel, DetailIntent.ToggleFavorite)
        assertFalse(viewModel.state.value.isFavorite)

        favorites.writeError = DataError.Local.DiskFull
        send(viewModel, DetailIntent.ToggleFavorite)
        assertFalse(viewModel.state.value.isFavorite)
        assertEquals(listOf<UiText>(UiText.DiskFull), texts)
    }

    @Test
    fun `share and description are effects`() = viewModelTest {
        val viewModel = open()
        val effects = collected(viewModel.effects)

        send(viewModel, DetailIntent.Share, DetailIntent.OpenDescription)

        assertEquals(
            listOf(
                DetailEffect.ShareArtwork("Work 7", "https://www.artic.edu/artworks/7"),
                DetailEffect.ShowDescription,
            ),
            effects,
        )
    }

    @Test
    fun `without a description the Guide uses the other fields`() = viewModelTest {
        artworks.works.value = mapOf(7L to artwork(7, description = null))
        artworks.refreshError = DataError.Remote.NoInternet
        val viewModel = open(openGuide = true)
        val effects = collected(viewModel.effects)

        send(viewModel, DetailIntent.OpenDescription)

        assertNull(viewModel.state.value.artwork?.description)
        assertEquals(emptyList(), effects)
        assertNull(model.answers.single().record.description)
        assertEquals(
            listOf(GuideSource.Title, GuideSource.Artist, GuideSource.Date, GuideSource.Medium),
            viewModel.state.value.guideSources,
        )
    }

    @Test
    fun `the back button goes back`() = viewModelTest {
        send(open(), DetailIntent.GoBack)

        assertEquals(listOf<NavigationCommand>(NavigationCommand.Back), navigation)
    }

    // The Guide

    @Test
    fun `the Guide starts only when its tab is opened`() = viewModelTest {
        val viewModel = open()
        assertEquals(DetailTab.Details, viewModel.state.value.tab)
        assertEquals(GuideState.Idle, viewModel.guide)
        assertEquals(0, model.answers.size)

        send(viewModel, DetailIntent.SelectTab(DetailTab.Guide))
        assertEquals(GuideState.Streaming(""), viewModel.guide)

        val answer = model.answers.single()
        answer.say("A pond")
        settle()
        assertEquals(GuideState.Streaming("A pond"), viewModel.guide)

        answer.channel.close()
        settle()
        assertEquals(GuideState.Done("A pond"), viewModel.guide)
    }

    @Test
    fun `coming back to the tab does not ask again`() = viewModelTest {
        val viewModel = open(openGuide = true)
        model.answers.single().run { say("A pond"); channel.close() }

        send(viewModel, DetailIntent.SelectTab(DetailTab.Details), DetailIntent.SelectTab(DetailTab.Guide))

        assertEquals(GuideState.Done("A pond"), viewModel.guide)
        assertEquals(1, model.answers.size)
    }

    @Test
    fun `Stop cancels the model and keeps the text`() = viewModelTest {
        val viewModel = open(openGuide = true)
        model.answers.single().say("A pond")
        settle()

        send(viewModel, DetailIntent.StopGuide)

        assertEquals(GuideState.Done("A pond"), viewModel.guide)
        assertFalse(model.answers.single().isCollected)
    }

    @Test
    fun `Stop before the first word goes back to idle and can start again`() = viewModelTest {
        val viewModel = open(openGuide = true)

        send(viewModel, DetailIntent.StopGuide)
        assertEquals(GuideState.Idle, viewModel.guide)

        send(viewModel, DetailIntent.RetryGuide)
        assertEquals(GuideState.Streaming(""), viewModel.guide)
    }

    @Test
    fun `leaving the screen cancels the model`() = viewModelTest {
        val viewModel = open(openGuide = true)
        assertTrue(model.answers.single().isCollected)

        close(viewModel)

        assertFalse(model.answers.single().isCollected)
    }

    @Test
    fun `a new style cancels the old answer and starts a new one`() = viewModelTest {
        val viewModel = open(openGuide = true)
        model.answers.single().say("Old")
        settle()

        // The second tap on the same style must not cost another answer.
        send(viewModel, DetailIntent.ChangeStyle(GuideStyle.Kids), DetailIntent.ChangeStyle(GuideStyle.Kids))
        model.answers.first().say("Old and late")
        settle()

        assertEquals(listOf(GuideStyle.Standard, GuideStyle.Kids), model.answers.map { it.style })
        assertFalse(model.answers.first().isCollected)
        assertEquals(GuideState.Streaming(""), viewModel.guide)
    }

    @Test
    fun `a used up quota says so and is not retried by itself`() = viewModelTest {
        val viewModel = open(openGuide = true)
        model.answers.single().run {
            say("A pond")
            channel.trySend(GuideAnswer.Failed(GuideError.QuotaExceeded))
            channel.close()
        }
        settle()

        assertEquals(GuideState.Failed(UiText.GuideQuotaExceeded), viewModel.guide)
        assertEquals(1, model.answers.size)

        send(viewModel, DetailIntent.RetryGuide)
        assertEquals(2, model.answers.size)
    }

    @Test
    fun `an unsupported device has no tabs and says so`() = viewModelTest {
        model.afterPrepare = GuideAvailability.Unsupported
        val viewModel = open(openGuide = true)
        send(viewModel, DetailIntent.SelectTab(DetailTab.Guide))

        val state = viewModel.state.value
        assertEquals(GuideState.Hidden, state.guide)
        assertEquals(DetailTab.Details, state.tab)
        assertTrue(state.isGuideNoteVisible)
    }

    @Test
    fun `a download shows its progress and then starts the open Guide`() = viewModelTest {
        model.afterPrepare = GuideAvailability.Downloading(0.5f)
        val viewModel = open(openGuide = true)
        assertEquals(GuideState.Preparing(0.5f), viewModel.guide)
        assertEquals(DetailTab.Guide, viewModel.state.value.tab)

        model.availability.value = GuideAvailability.Ready
        settle()

        assertEquals(GuideState.Streaming(""), viewModel.guide)
    }

    @Test
    fun `the model is downloaded only when the Guide tab is opened`() = viewModelTest {
        model.afterCheck = GuideAvailability.Downloadable
        val viewModel = open()
        assertEquals(GuideState.Preparing(0f), viewModel.guide)
        assertEquals(0, model.prepareCalls)

        send(viewModel, DetailIntent.SelectTab(DetailTab.Guide))

        assertEquals(1, model.prepareCalls)
        assertEquals(GuideState.Streaming(""), viewModel.guide)
    }

    @Test
    fun `a Guide button downloads the model and a failure is not tried again by itself`() = viewModelTest {
        model.afterCheck = GuideAvailability.Downloadable
        model.afterPrepare = GuideAvailability.Failed(GuideError.DownloadFailed)
        val viewModel = open(openGuide = true)
        send(viewModel, DetailIntent.SelectTab(DetailTab.Details), DetailIntent.SelectTab(DetailTab.Guide))

        assertEquals(1, model.prepareCalls)
        assertEquals(GuideState.Failed(UiText.GuideDownloadFailed), viewModel.guide)
    }

    @Test
    fun `a failed download can be tried again`() = viewModelTest {
        model.afterPrepare = GuideAvailability.Failed(GuideError.DownloadFailed)
        val viewModel = open(openGuide = true)
        assertEquals(GuideState.Failed(UiText.GuideDownloadFailed), viewModel.guide)

        model.afterPrepare = GuideAvailability.Ready
        send(viewModel, DetailIntent.RetryGuide)

        assertEquals(GuideState.Streaming(""), viewModel.guide)
    }

    @Test
    fun `the demo is labelled`() = viewModelTest {
        settings.setDemoGuideOn(true)

        assertTrue(open().state.value.isDemoGuide)
    }
}
