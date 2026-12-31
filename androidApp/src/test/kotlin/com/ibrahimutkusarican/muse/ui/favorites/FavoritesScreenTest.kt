package com.ibrahimutkusarican.muse.ui.favorites

import androidx.compose.foundation.layout.PaddingValues
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesIntent
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesState
import com.ibrahimutkusarican.muse.ui.ScreenTest
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import kotlin.test.Test
import kotlin.test.assertEquals

class FavoritesScreenTest : ScreenTest<FavoritesIntent>() {
    private fun show(state: FavoritesState) = show { FavoritesContent(state, { intents += it }, PaddingValues()) }

    @Test
    fun `loading does not look empty`() {
        show(FavoritesState())
        assertShown("Favorites")
        assertMissing("Start your own gallery", "Saved works open without a connection")
    }

    @Test
    fun `without favorites the way to Discover is offered`() {
        show(FavoritesState(content = Content.Ready))
        assertShown("Start your own gallery")
        click("Explore Discover")
        assertEquals(listOf<FavoritesIntent>(FavoritesIntent.BrowseDiscover), intents)
    }

    @Test
    fun `an error offers another try`() {
        show(FavoritesState(content = Content.Error(UiText.StorageFailed)))
        assertShown("Your favorites didn’t load", "Couldn’t read or save on this phone")
        click("Try again")
        assertEquals(listOf<FavoritesIntent>(FavoritesIntent.Retry), intents)
    }

    @Test
    fun `favorites open, sort and can be removed`() {
        show(FavoritesState(items = listOf(previewArtwork), content = Content.Ready))
        assertShown("Saved works open without a connection")
        click("The Bedroom")
        click("Artist")
        click("Favorite, The Bedroom")
        assertEquals(
            listOf(
                FavoritesIntent.OpenArtwork(previewArtwork.id),
                FavoritesIntent.ChangeSort(FavoriteSort.Artist),
                FavoritesIntent.Remove(previewArtwork.id),
            ),
            intents,
        )
    }
}
