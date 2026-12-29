package com.ibrahimutkusarican.muse.core.data

import app.cash.turbine.test
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds

class OfflineFirstArtworkRepositoryTest {

    @Test
    fun `a work appears once it is loaded`() = dataTest {
        artworks.observeArtwork(7).test {
            assertNull(awaitItem())
            assertSuccess(artworks.refreshArtwork(7))
            assertEquals("Work 7", awaitItem()?.title)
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
        assertEquals("Work 7", artworks.observeArtwork(7).first()?.title)
    }

    @Test
    fun `a list that was never loaded has no saved time`() = dataTest {
        assertNull(artworks.observeSavedAt(ArtworkList.Discover).first())
        assertNull(artworks.observeSavedAt(ArtworkList.Search(" ")).first())
    }

    @Test
    fun `clearing the cache keeps favorites and recent searches`() = dataTest {
        artworks.refreshArtwork(1)
        artworks.refreshArtwork(2)
        favorites.add(2)
        recentSearches.add("monet")

        assertSuccess(artworks.clearCache())

        assertNull(artworks.observeArtwork(1).first())
        assertEquals("Work 2", artworks.observeArtwork(2).first()?.title)
        assertEquals(true, favorites.observeIsFavorite(2).first())
        assertEquals(listOf("monet"), recentSearches.observeRecentSearches().first())
    }
}
