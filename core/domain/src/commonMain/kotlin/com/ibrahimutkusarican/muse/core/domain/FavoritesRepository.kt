package com.ibrahimutkusarican.muse.core.domain

import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/** Works the user saved. Only on the device, never cleared with the cache. */
interface FavoritesRepository {

    fun observeFavorites(sort: FavoriteSort): Flow<DomainResult<List<Favorite>, DataError.Local>>

    fun observeIsFavorite(id: Long): Flow<DomainResult<Boolean, DataError.Local>>

    /** The work has to be saved on the device already, which it is once it was on screen. */
    suspend fun add(id: Long): DomainResult<Unit, DataError.Local>

    suspend fun remove(id: Long): DomainResult<Unit, DataError.Local>

    /** Undoes [remove]: the work goes back to the place it had. */
    suspend fun restore(favorite: Favorite): DomainResult<Unit, DataError.Local>
}

data class Favorite(
    val artwork: Artwork,
    val favoritedAt: Instant,
)

enum class FavoriteSort {
    /** Last saved first. */
    Recent,

    /** A to Z. Works without an artist come last. */
    Artist,

    /** Oldest work first. Works without a year come last. */
    Date,
}
