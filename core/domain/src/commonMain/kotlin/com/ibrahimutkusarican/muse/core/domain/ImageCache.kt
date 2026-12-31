package com.ibrahimutkusarican.muse.core.domain

import kotlinx.coroutines.flow.collectLatest

/**
 * The images on the device. Each platform's image library keeps them. Images are extra, so nothing here fails:
 * what cannot be read or loaded is skipped.
 */
interface ImageCache {

    /** How many bytes [clear] would free. */
    suspend fun size(keep: Set<String>): Long

    /** Deletes every image but those of the URLs in [keep]. */
    suspend fun clear(keep: Set<String>)

    /** Loads the images that are missing, and protects the others from being the next to go. */
    suspend fun save(urls: Set<String>)
}

val Artwork.imageUrls: Set<String>
    get() = image?.let { setOf(it.gridUrl, it.detailUrl) }.orEmpty()

/**
 * Favorites open without a connection, with their images. Each app runs this for as long as it lives. What could not be
 * loaded is tried again when the favorites change and at the next start.
 */
suspend fun keepFavoriteImages(favorites: FavoritesRepository, images: ImageCache) {
    favorites.observeFavorites(FavoriteSort.Recent).collectLatest { result ->
        if (result is DomainResult.Success) {
            images.save(result.value.flatMapTo(mutableSetOf()) { it.artwork.imageUrls })
        }
    }
}
