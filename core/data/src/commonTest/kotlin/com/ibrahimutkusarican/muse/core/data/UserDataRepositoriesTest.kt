package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

/** Favorites and recent searches. The sort orders are tested in `core:database`. */
class UserDataRepositoriesTest {

    @Test
    fun `undo puts a favorite back in its old place`() = dataTest {
        for (id in 1L..3L) {
            artworks.refreshArtwork(id)
            assertSuccess(favorites.add(id))
            clock.advanceBy(1.seconds)
        }
        val removed = favorites.observeFavorites(FavoriteSort.Recent).firstValue()[1]

        assertSuccess(favorites.remove(removed.artwork.id))
        assertEquals(listOf(3L, 1L), favoriteIds())

        assertSuccess(favorites.restore(removed))
        assertEquals(listOf(3L, 2L, 1L), favoriteIds())
    }

    @Test
    fun `a removed favorite comes back even if the cache was cleared in between`() = dataTest {
        artworks.refreshArtwork(1)
        assertSuccess(favorites.add(1))
        val before = favorites.observeFavorites(FavoriteSort.Recent).firstValue()

        assertSuccess(favorites.remove(1))
        assertSuccess(artworks.clearCache())
        assertSuccess(favorites.restore(before.single()))

        assertEquals(before, favorites.observeFavorites(FavoriteSort.Recent).firstValue())
    }

    @Test
    fun `a work that is not saved cannot be a favorite`() = dataTest {
        assertEquals(DomainResult.Failure(DataError.Local.Unknown), favorites.add(404))
        assertEquals(false, favorites.observeIsFavorite(404).firstValue())
    }

    @Test
    fun `the last ten searches are kept without blanks or repeats`() = dataTest {
        for (text in (1..11).map { "search $it" } + listOf(" search 5 ", "  ")) {
            assertSuccess(recentSearches.add(text))
            clock.advanceBy(1.seconds)
        }

        val expected = listOf(5, 11, 10, 9, 8, 7, 6, 4, 3, 2).map { "search $it" }
        assertEquals(expected, recentSearches.observeRecentSearches().firstValue())

        assertSuccess(recentSearches.clear())
        assertEquals(emptyList(), recentSearches.observeRecentSearches().firstValue())
    }

    private suspend fun DataTestScope.favoriteIds() =
        favorites.observeFavorites(FavoriteSort.Recent).firstValue().map { it.artwork.id }
}
