package com.ibrahimutkusarican.muse.core.data

import app.cash.turbine.test
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.imageUrls
import com.ibrahimutkusarican.muse.core.domain.keepFavoriteImages
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

class OfflineFirstArtworkRepositoryTest {

    @Test
    fun `a work appears once it is loaded`() = dataTest {
        artworks.observeArtwork(7).test {
            assertNull(awaitItem().value())
            assertSuccess(artworks.refreshArtwork(7))
            assertEquals("Work 7", awaitItem().value()?.title)
        }
    }

    @Test
    fun `a saved work is loaded again only after 24 hours`() = dataTest {
        artworks.refreshArtwork(7)

        clock.advanceBy(24.hours - 1.milliseconds)
        assertSuccess(artworks.refreshArtwork(7))
        assertEquals(1, api.requests.size)

        clock.advanceBy(1.milliseconds)
        assertSuccess(artworks.refreshArtwork(7))
        assertEquals(2, api.requests.size)
    }

    @Test
    fun `an old work stays when it cannot be refreshed`() = dataTest {
        artworks.refreshArtwork(7)
        clock.advanceBy(25.hours)
        api.error = DataError.Remote.NoInternet

        assertEquals(DomainResult.Failure(DataError.Remote.NoInternet), artworks.refreshArtwork(7))
        assertEquals("Work 7", artworks.observeArtwork(7).firstValue()?.title)
    }

    @Test
    fun `a list that was never loaded has no saved time`() = dataTest {
        assertNull(artworks.observeSavedList(ArtworkList.Discover).firstValue())
        assertNull(artworks.observeSavedList(ArtworkList.Search(" ")).firstValue())
    }

    @Test
    fun `clearing the cache keeps favorites and recent searches`() = dataTest {
        artworks.refreshArtwork(1)
        artworks.refreshArtwork(2)
        favorites.add(2)
        recentSearches.add("monet")

        assertSuccess(artworks.clearCache())

        assertNull(artworks.observeArtwork(1).firstValue())
        assertEquals("Work 2", artworks.observeArtwork(2).firstValue()?.title)
        assertEquals(true, favorites.observeIsFavorite(2).firstValue())
        assertEquals(listOf("monet"), recentSearches.observeRecentSearches().firstValue())
    }

    @Test
    fun `the cache size leaves favorites out and is zero after clearing`() = dataTest {
        assertEquals(0, artworks.observeCacheSize().firstValue())
        artworks.refreshArtwork(1)
        artworks.refreshArtwork(2)
        val both = artworks.observeCacheSize().firstValue()

        favorites.add(2)
        val one = artworks.observeCacheSize().firstValue()
        artworks.clearCache()

        assertTrue(one in 1..<both, "one: $one, both: $both")
        assertEquals(0, artworks.observeCacheSize().firstValue())
    }

    @Test
    fun `clearing the cache deletes images, but not those of favorites`() = dataTest {
        artworks.refreshArtwork(1)
        artworks.refreshArtwork(2)
        favorites.add(2)
        val kept = artworks.observeArtwork(2).firstValue()!!.imageUrls
        images.saved.value = artworks.observeArtwork(1).firstValue()!!.imageUrls + kept
        val before = artworks.observeCacheSize().firstValue()

        artworks.clearCache()

        assertEquals(kept, images.saved.value)
        assertTrue(before > 2 * FakeImageCache.IMAGE_SIZE, "$before")
        assertEquals(0, artworks.observeCacheSize().firstValue())
    }

    @Test
    fun `the images of a new favorite are saved`() = dataTest {
        artworks.refreshArtwork(2)
        test.backgroundScope.launch { keepFavoriteImages(favorites, images) }

        favorites.add(2)

        assertEquals(artworks.observeArtwork(2).firstValue()!!.imageUrls, images.saved.first { it.isNotEmpty() })
    }

    @Test
    fun `a database that cannot be read is a failure and not an exception`() = dataTest {
        breakWorks()
        val failure = DomainResult.Failure(DataError.Local.Unknown)

        assertEquals(listOf(failure), artworks.observeArtwork(1).toList())
        assertEquals(listOf(failure), artworks.observeCacheSize().toList())
        assertEquals(listOf(failure), favorites.observeFavorites(FavoriteSort.Recent).toList())
    }
}
