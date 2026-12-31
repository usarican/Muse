package com.ibrahimutkusarican.muse.ui.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.search.ChipKind
import com.ibrahimutkusarican.muse.presentation.search.FilterChip
import com.ibrahimutkusarican.muse.presentation.search.SearchAction
import com.ibrahimutkusarican.muse.presentation.search.SearchContent
import com.ibrahimutkusarican.muse.presentation.search.SearchState
import com.ibrahimutkusarican.muse.ui.ScreenTest
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.flowOf

class SearchScreenTest : ScreenTest<SearchAction>() {
    private val blue = FilterChip(ChipKind.Color, "Blue")
    private val smart = SearchState("blue water", listOf(blue), isSmart = true, isSmartSearchAvailable = true)
    private val pages = flowOf(PagingData.from(listOf(previewArtwork)))

    private fun show(state: SearchState) = show {
        val field = rememberTextFieldState(state.query)
        SearchBody(state, pages.collectAsLazyPagingItems(), field, { intents += it }, PaddingValues())
    }

    @Test
    fun `the start without a model offers words to try and says nothing about AI`() {
        show(SearchState())
        assertShown("What would you like to see?", "Search by artist, title or subject.")
        assertMissing("Understood on device · Gemini Nano", "Recent")
        click("water lilies")
        assertEquals(listOf(SearchAction.ChangeQuery("water lilies"), SearchAction.Submit), intents)
    }

    @Test
    fun `the start with a model says where the words are understood`() {
        show(SearchState(isSmartSearchAvailable = true))
        assertShown("Understood on device · Gemini Nano")
    }

    @Test
    fun `the demo is labeled as one`() {
        show(SearchState(isSmartSearchAvailable = true, isDemoGuide = true))
        assertShown("Demo · saved answers")
        assertMissing("Understood on device · Gemini Nano")
    }

    @Test
    fun `recent searches can be repeated and cleared`() {
        show(SearchState(recent = listOf("sunlight on snow")))
        click("sunlight on snow")
        click("Clear")
        assertEquals(
            listOf(SearchAction.ChangeQuery("sunlight on snow"), SearchAction.Submit, SearchAction.ClearRecent),
            intents,
        )
    }

    @Test
    fun `loading says so`() {
        show(SearchState("snow", content = SearchContent.Loading))
        assertShown("Searching the collection")
    }

    @Test
    fun `results open and their filters can be removed`() {
        show(smart.copy(content = SearchContent.Results))
        assertShown("Understood as", "Results")
        click("The Bedroom")
        click("Color Blue. Remove Blue")
        assertEquals(listOf(SearchAction.OpenArtwork(previewArtwork.id), SearchAction.RemoveChip(blue)), intents)
    }

    @Test
    fun `an error below the results offers a retry`() {
        show(SearchState("snow", content = SearchContent.Results, footer = Footer.Error(UiText.Timeout)))
        click("Retry")
        assertEquals(listOf<SearchAction>(SearchAction.Retry), intents)
    }

    @Test
    fun `nothing found for plain words`() {
        show(SearchState("asdf", content = SearchContent.Empty(removable = null)))
        assertShown("Nothing found", "Try other words, or fewer of them.")
        assertMissing("Search by keywords instead")
    }

    @Test
    fun `nothing found for filters offers to remove one or to use keywords`() {
        show(smart.copy(content = SearchContent.Empty(removable = blue)))
        assertShown("Nothing matches them all")
        click("Remove “Blue”")
        click("Search by keywords instead")
        assertEquals(listOf(SearchAction.RemoveChip(blue), SearchAction.UseKeywords), intents)
    }

    @Test
    fun `an error keeps the words and offers another try or the favorites`() {
        show(SearchState("snow", content = SearchContent.Error(UiText.NoInternet)))
        assertShown("Your search is safe", "You’re offline. Your words and filters are kept for the next try.", "snow")
        click("Try again")
        click("Browse favorites instead")
        assertEquals(listOf(SearchAction.Retry, SearchAction.BrowseFavorites), intents)
    }
}
