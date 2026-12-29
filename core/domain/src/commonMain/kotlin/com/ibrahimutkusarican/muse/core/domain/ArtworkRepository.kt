package com.ibrahimutkusarican.muse.core.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

/** The museum's works. Everything that is observed comes from the device, so it works offline. */
interface ArtworkRepository {

    /**
     * An endless list. Saved works show at once, and a refresh starts if they are too old. A load that fails is a
     * `LoadState.Error` with a [DataErrorException].
     */
    fun pagedArtworks(list: ArtworkList): Flow<PagingData<Artwork>>

    /** When [list] was last loaded from the museum, for "saved 2 hours ago". Null if nothing is saved. */
    fun observeSavedAt(list: ArtworkList): Flow<Instant?>

    /** Null while the work is not saved. */
    fun observeArtwork(id: Long): Flow<Artwork?>

    /** Loads the work if it is not saved or too old. After a failure, a saved work is still there. */
    suspend fun refreshArtwork(id: Long): DomainResult<Unit, DataError>

    /** Forgets every saved work and list. Favorites and recent searches stay. */
    suspend fun clearCache(): DomainResult<Unit, DataError.Local>
}

sealed interface ArtworkList {
    data object Discover : ArtworkList

    /** Works that contain all the words. Blank [words] find nothing. */
    data class Search(val words: String) : ArtworkList
}
