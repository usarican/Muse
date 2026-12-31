package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.discover.Banner
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverIntent
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverState
import com.ibrahimutkusarican.muse.ui.ScreenTest
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.flowOf

class DiscoverScreenTest : ScreenTest<DiscoverIntent>() {
    private val pick = previewArtwork.copy(id = 7, title = "Nighthawks")
    private val ready = DiscoverState(todaysPick = pick, content = Content.Ready)
    private val pages = flowOf(PagingData.from(listOf(previewArtwork)))

    private fun show(state: DiscoverState) = show {
        DiscoverContent(state, pages.collectAsLazyPagingItems(), { intents += it }, PaddingValues())
    }

    @Test
    fun `loading says so`() {
        show(DiscoverState())
        assertShown("Discover", "Opening the collection")
    }

    @Test
    fun `offline with nothing saved offers another try`() {
        show(DiscoverState(content = Content.Error(UiText.NoInternet)))
        assertShown(
            "Nothing on the walls yet",
            "You’re offline. Connect once to fill the gallery; after that, saved works open anywhere.",
        )
        click("Try again")
        assertEquals(listOf<DiscoverIntent>(DiscoverIntent.Retry), intents)
    }

    @Test
    fun `another error with nothing saved offers another try`() {
        show(DiscoverState(content = Content.Error(UiText.Timeout)))
        assertShown("Nothing on the walls yet", "The museum took too long to answer")
        click("Try again")
        assertEquals(listOf<DiscoverIntent>(DiscoverIntent.Retry), intents)
    }

    @Test
    fun `today's pick opens, becomes a favorite and has no Guide without a model`() {
        show(ready)
        assertShown("Today’s pick", "Nighthawks", "Keep exploring", "The Bedroom")
        assertMissing("Guide")
        click("Nighthawks")
        click("Favorite, Nighthawks")
        click("The Bedroom")
        assertEquals(
            listOf(
                DiscoverIntent.OpenArtwork(7),
                DiscoverIntent.ToggleTodaysPickFavorite,
                DiscoverIntent.OpenArtwork(previewArtwork.id),
            ),
            intents,
        )
    }

    @Test
    fun `with a model today's pick opens the Guide`() {
        show(ready.copy(isGuideAvailable = true))
        click("Guide")
        assertEquals(listOf<DiscoverIntent>(DiscoverIntent.OpenGuide(7)), intents)
    }

    @Test
    fun `a pull asks for a refresh`() {
        show(ready)
        compose.onRoot().performTouchInput { swipeDown() }
        compose.runOnIdle { assertEquals(listOf<DiscoverIntent>(DiscoverIntent.Refresh), intents) }
    }

    @Test
    fun `a refresh shows its progress above the works`() {
        show(ready.copy(isRefreshing = true))
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        assertShown("Nighthawks")
    }

    @Test
    fun `offline with saved works shows them below a banner`() {
        show(ready.copy(banner = Banner.Offline))
        assertShown("Offline · showing saved works", "Nighthawks")
    }

    @Test
    fun `a failed refresh tells how old the works are`() {
        show(ready.copy(banner = Banner.RefreshFailed(UiText.HoursAgo(2))))
        assertShown("Showing works saved 2 h ago", "Nighthawks")
    }

    @Test
    fun `the end of the list offers a retry after an error`() {
        show(DiscoverState(content = Content.Ready, footer = Footer.Error(UiText.Timeout)))
        assertShown("The museum took too long to answer", "Your place in the list is kept.")
        click("Retry")
        assertEquals(listOf<DiscoverIntent>(DiscoverIntent.Retry), intents)
    }

    @Test
    fun `the end of the saved works offers another try`() {
        show(DiscoverState(content = Content.Ready, footer = Footer.Offline(UiText.JustNow)))
        assertShown("Connect to load more", "That’s everything saved on this phone.")
        click("Try again")
        assertEquals(listOf<DiscoverIntent>(DiscoverIntent.Retry), intents)
    }

    @Test
    fun `more works are loading`() {
        show(DiscoverState(content = Content.Ready, footer = Footer.LoadingMore))
        assertShown("Loading more works")
    }

    @Test
    fun `the list has an end`() {
        show(DiscoverState(content = Content.Ready, footer = Footer.EndReached))
        assertShown("You’ve seen it all")
    }
}
