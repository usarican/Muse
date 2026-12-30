package com.ibrahimutkusarican.muse.presentation.discover

import androidx.paging.LoadState
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.FixedClock
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.NOW
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.ViewModelTestScope
import com.ibrahimutkusarican.muse.presentation.artwork
import com.ibrahimutkusarican.muse.presentation.failed
import com.ibrahimutkusarican.muse.presentation.loadStates
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

class DiscoverViewModelTest {

    private fun ViewModelTestScope.open() =
        open(DiscoverViewModel(artworks, todaysPick, favorites, guide, messageCenter, navigator, FixedClock))

    private fun ViewModelTestScope.report(
        viewModel: DiscoverViewModel,
        itemCount: Int,
        refresh: LoadState = LoadState.NotLoading(false),
        append: LoadState = LoadState.NotLoading(false),
    ) {
        viewModel.onIntent(DiscoverIntent.ListChanged(loadStates(refresh, append), itemCount))
        settle()
    }

    private fun ViewModelTestScope.saveList(size: Int = 20) {
        artworks.savedLists.value = mapOf(ArtworkList.Discover to SavedList(NOW - 2.hours, size))
    }

    @Test
    fun `the first launch goes from loading to ready`() = viewModelTest {
        val viewModel = open()
        assertEquals(Content.Loading, viewModel.state.value.content)

        report(viewModel, itemCount = 0, refresh = LoadState.Loading)
        assertEquals(Content.Loading, viewModel.state.value.content)
        assertFalse(viewModel.state.value.isRefreshing)

        saveList()
        report(viewModel, itemCount = 0)
        assertEquals(Content.Loading, viewModel.state.value.content)

        report(viewModel, itemCount = 20)
        assertEquals(Content.Ready, viewModel.state.value.content)
        assertNull(viewModel.state.value.banner)
    }

    @Test
    fun `without saved works a failure fills the screen and Retry asks the list`() = viewModelTest {
        val viewModel = open()
        val effects = collected(viewModel.effects)
        report(viewModel, itemCount = 0, refresh = failed(DataError.Remote.NoInternet))

        assertEquals(Content.Error(UiText.NoInternet), viewModel.state.value.content)
        assertEquals(emptyList(), texts)

        viewModel.onIntent(DiscoverIntent.Retry)
        settle()
        assertEquals(listOf<DiscoverEffect>(DiscoverEffect.RetryList), effects)
    }

    @Test
    fun `saved works stay with the offline banner and no message`() = viewModelTest {
        saveList()
        val viewModel = open()
        report(viewModel, itemCount = 20, refresh = failed(DataError.Remote.NoInternet))

        val state = viewModel.state.value
        assertEquals(Content.Ready, state.content)
        assertEquals(Banner.Offline, state.banner)
        assertEquals(Footer.Offline(UiText.HoursAgo(2)), state.footer)
        assertEquals(emptyList(), texts)
    }

    @Test
    fun `a failed refresh says how old the works are and tells it once`() = viewModelTest {
        saveList()
        val viewModel = open()
        val effects = collected(viewModel.effects)
        val failure = failed(DataError.Remote.Server(503))
        report(viewModel, itemCount = 20, refresh = failure)
        // The same states again, as after a rotation.
        report(viewModel, itemCount = 21, refresh = failure)

        assertEquals(Banner.RefreshFailed(UiText.HoursAgo(2)), viewModel.state.value.banner)
        assertEquals(listOf<UiText>(UiText.MuseumNotResponding), texts)

        messageCenter.perform(messages.single().action!!)
        settle()
        assertEquals(listOf<DiscoverEffect>(DiscoverEffect.RetryList), effects)
    }

    @Test
    fun `pulling to refresh while offline gets an answer`() = viewModelTest {
        saveList()
        val viewModel = open()
        val effects = collected(viewModel.effects)
        viewModel.onIntent(DiscoverIntent.Refresh)
        report(viewModel, itemCount = 20, refresh = LoadState.Loading)
        assertTrue(viewModel.state.value.isRefreshing)

        report(viewModel, itemCount = 20, refresh = failed(DataError.Remote.NoInternet))

        assertFalse(viewModel.state.value.isRefreshing)
        assertEquals(listOf<DiscoverEffect>(DiscoverEffect.RefreshList), effects)
        assertEquals(listOf<UiText>(UiText.NoInternet), texts)
    }

    @Test
    fun `a failed next page is in the footer only`() = viewModelTest {
        saveList()
        val viewModel = open()
        report(viewModel, itemCount = 20, append = failed(DataError.Remote.Timeout))

        assertEquals(Footer.Error(UiText.Timeout), viewModel.state.value.footer)
        assertNull(viewModel.state.value.banner)
        assertEquals(emptyList(), texts)
    }

    @Test
    fun `a database that cannot be read is an error and Retry reads it again`() = viewModelTest {
        artworks.readError.value = DataError.Local.Unknown
        val viewModel = open()
        report(viewModel, itemCount = 0)
        assertEquals(Content.Error(UiText.StorageFailed), viewModel.state.value.content)

        artworks.readError.value = null
        viewModel.onIntent(DiscoverIntent.Retry)
        settle()
        assertEquals(Content.Loading, viewModel.state.value.content)
    }

    @Test
    fun `an empty collection is an error and not a skeleton for ever`() = viewModelTest {
        saveList(size = 0)
        val viewModel = open()
        report(viewModel, itemCount = 0)

        assertEquals(Content.Error(UiText.MuseumNotResponding), viewModel.state.value.content)
    }

    @Test
    fun `the pick can be saved and follows the day`() = viewModelTest {
        todaysPick.pick.value = artwork(1)
        val viewModel = open()
        assertEquals("Work 1", viewModel.state.value.todaysPick?.title)

        viewModel.onIntent(DiscoverIntent.ToggleTodaysPickFavorite)
        settle()
        assertTrue(viewModel.state.value.isTodaysPickFavorite)

        todaysPick.pick.value = artwork(2)
        settle()
        assertEquals("Work 2", viewModel.state.value.todaysPick?.title)
        assertFalse(viewModel.state.value.isTodaysPickFavorite)
    }

    @Test
    fun `the Guide button is there unless the Guide is unsupported or off`() = viewModelTest {
        val viewModel = open()
        assertTrue(viewModel.state.value.isGuideAvailable)

        settings.setGuideEnabled(false)
        settle()
        assertFalse(viewModel.state.value.isGuideAvailable)

        settings.setGuideEnabled(true)
        model.availability.value = GuideAvailability.Unsupported
        settle()
        assertFalse(viewModel.state.value.isGuideAvailable)
    }

    @Test
    fun `the Guide button is there before the model is downloaded and nothing downloads it yet`() = viewModelTest {
        model.afterCheck = GuideAvailability.Downloadable

        assertTrue(open().state.value.isGuideAvailable)
        assertEquals(0, model.prepareCalls)
    }

    @Test
    fun `opening a work says if the Guide was asked for`() = viewModelTest {
        val viewModel = open()

        viewModel.onIntent(DiscoverIntent.OpenArtwork(1))
        viewModel.onIntent(DiscoverIntent.OpenGuide(2))
        settle()

        assertEquals(
            listOf<NavigationCommand>(
                NavigationCommand.Open(Route.Detail(1, openGuide = false)),
                NavigationCommand.Open(Route.Detail(2, openGuide = true)),
            ),
            navigation,
        )
    }
}
