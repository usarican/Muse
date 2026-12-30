package com.ibrahimutkusarican.muse.presentation.search

import androidx.paging.LoadState
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import com.ibrahimutkusarican.muse.presentation.FixedClock
import com.ibrahimutkusarican.muse.presentation.NOW
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.ViewModelTestScope
import com.ibrahimutkusarican.muse.presentation.failed
import com.ibrahimutkusarican.muse.presentation.loadStates
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.navigation.Tab
import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val query = "calm blue paintings of water"
    private val blue = FilterChip(ChipKind.Color, "Blue")
    private val calm = FilterChip(ChipKind.Mood, "Calm")
    private val water = FilterChip(ChipKind.Subject, "Water")

    private class Screen(val viewModel: SearchViewModel, private val scope: ViewModelTestScope) {
        val state get() = viewModel.state.value

        init {
            scope.collected(viewModel.results)
            scope.artworks.openedLists.clear()
        }

        /** What the list searched for since the screen was opened. */
        val searches get() = scope.artworks.openedLists.map { (it as ArtworkList.Search).words }

        fun send(vararg actions: SearchAction) {
            actions.forEach(viewModel::onAction)
            scope.settle()
        }

        fun report(itemCount: Int, refresh: LoadState = LoadState.NotLoading(false)) =
            send(SearchAction.ListChanged(loadStates(refresh), itemCount))

        fun wait(milliseconds: Int) {
            scope.test.advanceTimeBy(milliseconds.milliseconds)
            scope.settle()
        }
    }

    private fun ViewModelTestScope.openSearch() =
        Screen(open(SearchViewModel(artworks, recentSearches, guide, messageCenter, FixedClock, navigator)), this)

    private fun ViewModelTestScope.answer(query: String, intent: SearchIntent?) {
        model.interpretations.getValue(query).complete(intent)
        settle()
    }

    /** A screen that shows the chips blue, calm and water. */
    private fun ViewModelTestScope.openWithChips(): Screen {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery(query), SearchAction.Submit)
        answer(query, SearchIntent(color = "blue", mood = "calm", subject = "water"))
        return screen
    }

    @Test
    fun `typing searches by keywords after a pause`() = viewModelTest {
        val screen = openSearch()
        assertEquals(SearchContent.Start, screen.state.content)

        screen.send(SearchAction.ChangeQuery("mon"))
        screen.wait(299)
        screen.send(SearchAction.ChangeQuery("monet"))
        screen.wait(299)
        assertEquals(emptyList(), screen.searches)

        screen.wait(1)
        assertEquals(listOf("monet"), screen.searches)
        assertEquals(SearchContent.Loading, screen.state.content)
        assertEquals(emptyList(), recentSearches.searches.value)
        assertTrue(model.interpretations.isEmpty())
    }

    @Test
    fun `a submitted sentence becomes chips`() = viewModelTest {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery(query), SearchAction.Submit)
        assertEquals(SearchContent.Loading, screen.state.content)

        answer(query, SearchIntent(color = "blue", mood = "calm", subject = "water", keywords = listOf("oil")))
        screen.report(itemCount = 12)

        assertEquals(listOf(blue, calm, water, FilterChip(ChipKind.Keyword, "Oil")), screen.state.chips)
        assertTrue(screen.state.isSmart)
        assertEquals(listOf("Blue Calm Water Oil"), screen.searches)
        assertEquals(SearchContent.Results, screen.state.content)
        assertEquals(listOf(query), screen.state.recent)
    }

    @Test
    fun `without an interpretation the query is used as keywords`() = viewModelTest {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery(query), SearchAction.Submit)
        answer(query, null)

        assertEquals(emptyList(), screen.state.chips)
        assertFalse(screen.state.isSmart)
        assertEquals(listOf(query), screen.searches)
    }

    @Test
    fun `with the Guide off submit searches at once and leaves the model alone`() = viewModelTest {
        settings.setGuideEnabled(false)
        val screen = openSearch()
        assertFalse(screen.state.isSmartSearchAvailable)

        screen.send(SearchAction.ChangeQuery("monet"), SearchAction.Submit)

        assertEquals(listOf("monet"), screen.searches)
        assertTrue(model.interpretations.isEmpty())
    }

    @Test
    fun `an old answer never replaces a newer query`() = viewModelTest {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery(query), SearchAction.Submit)
        screen.send(SearchAction.ChangeQuery("monet"), SearchAction.Submit)

        answer("monet", null)
        answer(query, SearchIntent(color = "blue"))

        assertEquals(listOf("monet"), screen.searches)
        assertEquals("monet", screen.state.query)
        assertEquals(emptyList(), screen.state.chips)
    }

    @Test
    fun `typing on drops an answer that is on its way`() = viewModelTest {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery(query), SearchAction.Submit)
        screen.send(SearchAction.ChangeQuery("monet"))
        answer(query, SearchIntent(color = "blue"))
        screen.wait(300)

        assertEquals(listOf("monet"), screen.searches)
        assertFalse(screen.state.isSmart)
        // The user did submit it.
        assertEquals(listOf(query), screen.state.recent)
    }

    @Test
    fun `removing a chip searches again and removing the last goes back to the start`() = viewModelTest {
        val screen = openWithChips()

        screen.send(SearchAction.RemoveChip(calm))
        assertEquals(listOf(blue, water), screen.state.chips)
        assertEquals("Blue Water", screen.searches.last())

        screen.send(SearchAction.RemoveChip(blue), SearchAction.RemoveChip(water))
        assertEquals(SearchContent.Start, screen.state.content)
        assertEquals("", screen.state.query)
        assertFalse(screen.state.isSmart)
    }

    @Test
    fun `no results names the narrowest chip and offers keywords`() = viewModelTest {
        val screen = openWithChips()
        artworks.savedLists.value = mapOf(ArtworkList.Search("Blue Calm Water") to SavedList(NOW, 0))
        screen.report(itemCount = 0)
        assertEquals(SearchContent.Empty(calm), screen.state.content)

        screen.send(SearchAction.UseKeywords)
        assertEquals(query, screen.searches.last())
        assertEquals(emptyList(), screen.state.chips)
        assertFalse(screen.state.isSmart)
    }

    @Test
    fun `an empty list is not No results before the museum has answered`() = viewModelTest {
        val screen = openWithChips()

        screen.report(itemCount = 0)
        assertEquals(SearchContent.Loading, screen.state.content)

        // Saved, but the list has not read them yet.
        artworks.savedLists.value = mapOf(ArtworkList.Search("Blue Calm Water") to SavedList(NOW, 3))
        settle()
        assertEquals(SearchContent.Loading, screen.state.content)
    }

    @Test
    fun `an error keeps the query and the chips and Retry asks the list`() = viewModelTest {
        val screen = openWithChips()
        val effects = collected(screen.viewModel.effects)
        screen.report(itemCount = 0, refresh = failed(DataError.Remote.Timeout))

        assertEquals(SearchContent.Error(UiText.Timeout), screen.state.content)
        assertEquals(query, screen.state.query)
        assertEquals(listOf(blue, calm, water), screen.state.chips)

        screen.send(SearchAction.Retry)
        assertEquals(listOf<SearchEffect>(SearchEffect.RetryList), effects)
    }

    @Test
    fun `clearing the field goes back to the start at once`() = viewModelTest {
        val screen = openWithChips()
        screen.report(itemCount = 12)

        screen.send(SearchAction.ChangeQuery(""))

        assertEquals(SearchContent.Start, screen.state.content)
        assertEquals(emptyList(), screen.state.chips)
    }

    @Test
    fun `recent searches can be cleared`() = viewModelTest {
        val screen = openSearch()
        screen.send(SearchAction.ChangeQuery("monet"), SearchAction.Submit)
        assertEquals(listOf("monet"), screen.state.recent)

        screen.send(SearchAction.ClearRecent)
        assertEquals(emptyList(), screen.state.recent)
    }

    @Test
    fun `smart search is offered only when the model is ready`() = viewModelTest {
        val screen = openSearch()
        assertTrue(screen.state.isSmartSearchAvailable)

        model.availability.value = GuideAvailability.Downloading(0.5f)
        settle()
        assertFalse(screen.state.isSmartSearchAvailable)
    }

    @Test
    fun `a result opens its work`() = viewModelTest {
        openSearch().send(SearchAction.OpenArtwork(1))

        assertEquals(listOf<NavigationCommand>(NavigationCommand.Open(Route.Detail(1))), navigation)
    }

    @Test
    fun `browsing favorites selects their tab`() = viewModelTest {
        openSearch().send(SearchAction.BrowseFavorites)

        assertEquals(listOf<NavigationCommand>(NavigationCommand.Select(Tab.Favorites)), navigation)
    }

    @Test
    fun `search does not download the model`() = viewModelTest {
        model.afterCheck = GuideAvailability.Downloadable

        assertFalse(openSearch().state.isSmartSearchAvailable)
        assertEquals(0, model.prepareCalls)
    }
}
