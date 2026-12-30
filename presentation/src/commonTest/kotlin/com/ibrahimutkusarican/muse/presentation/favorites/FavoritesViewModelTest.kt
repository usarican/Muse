package com.ibrahimutkusarican.muse.presentation.favorites

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.Favorite
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.NOW
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.ViewModelTestScope
import com.ibrahimutkusarican.muse.presentation.artwork
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.navigation.Tab
import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

class FavoritesViewModelTest {

    private val works = listOf(
        Favorite(artwork(1, "Bedroom"), NOW - 3.hours),
        Favorite(artwork(2, "Nighthawks"), NOW - 2.hours),
        Favorite(artwork(3, "American Gothic"), NOW - 1.hours),
    )

    private fun ViewModelTestScope.open() = open(FavoritesViewModel(favorites, settings, messageCenter, navigator))

    private val FavoritesViewModel.ids get() = state.value.items.map { it.id }

    @Test
    fun `no favorites is ready and empty`() = viewModelTest {
        val viewModel = open()

        assertEquals(FavoritesState(content = Content.Ready), viewModel.state.value)
    }

    @Test
    fun `the last saved is first and a new sort is remembered`() = viewModelTest {
        favorites.favorites.value = works
        val viewModel = open()
        assertEquals(listOf(3L, 2L, 1L), viewModel.ids)

        viewModel.onIntent(FavoritesIntent.ChangeSort(FavoriteSort.Artist))
        settle()

        assertEquals(FavoriteSort.Artist, viewModel.state.value.sort)
        assertEquals(listOf(3L, 1L, 2L), viewModel.ids)
        assertEquals(FavoriteSort.Artist, open().state.value.sort)
    }

    @Test
    fun `Undo works after the screen is gone and keeps the place`() = viewModelTest {
        favorites.favorites.value = works
        val viewModel = open()
        viewModel.onIntent(FavoritesIntent.Remove(2))
        settle()
        assertEquals(listOf(3L, 1L), viewModel.ids)
        assertEquals(listOf<UiText>(UiText.FavoriteRemoved("Nighthawks")), texts)

        close(viewModel)
        messageCenter.perform(messages.single().action!!)
        settle()

        assertEquals(listOf(3L, 2L, 1L), open().ids)
    }

    @Test
    fun `a removal that fails says so and offers no Undo`() = viewModelTest {
        favorites.favorites.value = works
        favorites.writeError = DataError.Local.DiskFull
        val viewModel = open()

        viewModel.onIntent(FavoritesIntent.Remove(2))
        settle()

        assertEquals(3, viewModel.ids.size)
        assertEquals(UiText.DiskFull, messages.single().text)
        assertEquals(null, messages.single().action)
    }

    @Test
    fun `a database that cannot be read is an error and Retry reads it again`() = viewModelTest {
        favorites.favorites.value = works
        favorites.readError.value = DataError.Local.Unknown
        val viewModel = open()
        assertEquals(Content.Error(UiText.StorageFailed), viewModel.state.value.content)

        favorites.readError.value = null
        viewModel.onIntent(FavoritesIntent.Retry)
        settle()

        assertEquals(Content.Ready, viewModel.state.value.content)
        assertEquals(3, viewModel.ids.size)
    }

    @Test
    fun `opening a work and browsing go through the Navigator`() = viewModelTest {
        val viewModel = open()

        viewModel.onIntent(FavoritesIntent.OpenArtwork(2))
        viewModel.onIntent(FavoritesIntent.BrowseDiscover)
        settle()

        assertEquals(
            listOf(NavigationCommand.Open(Route.Detail(2)), NavigationCommand.Select(Tab.Discover)),
            navigation,
        )
    }
}
