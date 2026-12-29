package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.toRecord
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkDto
import com.ibrahimutkusarican.muse.core.network.dto.ThumbnailDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class ArtworkMappersTest {

    @Test
    fun `every field reaches the domain`() {
        val artwork = ArtworkDto(
            id = 16568,
            title = "Water Lilies",
            artistTitle = "Claude Monet",
            artistDisplay = "Claude Monet (French, 1840–1926)",
            dateDisplay = "1906",
            dateStart = 1906,
            mediumDisplay = "Oil on canvas",
            styleTitle = "Impressionism",
            description = "<p>A <em>pond</em>.</p>\n",
            shortDescription = "Lilies &amp; water",
            imageId = "abc",
            thumbnail = ThumbnailDto(altText = "Painting of a pond"),
            isPublicDomain = true,
            isOnView = true,
            galleryTitle = "Gallery 243",
        ).toArtwork()

        assertEquals("Claude Monet", artwork.artist)
        assertEquals("Claude Monet (French, 1840–1926)", artwork.artistDisplay)
        assertEquals("Lilies & water", artwork.shortDescription)
        assertEquals("Gallery 243", artwork.gallery)
        assertEquals(true, artwork.isPublicDomain)
        assertEquals(true, artwork.isOnView)
        assertEquals("$IIIF_URL/abc/full/400,/0/default.jpg", artwork.image?.gridUrl)
        assertEquals("$IIIF_URL/abc/full/843,/0/default.jpg", artwork.image?.detailUrl)
        assertEquals("Painting of a pond", artwork.image?.altText)
        assertEquals(
            ArtworkRecord("Water Lilies", "Claude Monet", "1906", "Oil on canvas", "Impressionism", "A pond."),
            artwork.toRecord(),
        )
    }

    @Test
    fun `missing and empty fields are null`() {
        val artwork = ArtworkDto(id = 1, artistTitle = "", description = "<p> </p>").toArtwork()

        assertEquals("Untitled", artwork.title)
        assertNull(artwork.artist)
        assertNull(artwork.description)
        assertNull(artwork.image)
        assertEquals(ArtworkRecord("Untitled"), artwork.toRecord())
    }

    private fun ArtworkDto.toArtwork() = toEntity(IIIF_URL, Instant.fromEpochSeconds(0)).toArtwork()
}
