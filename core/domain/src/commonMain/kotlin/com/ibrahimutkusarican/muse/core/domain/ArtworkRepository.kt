package com.ibrahimutkusarican.muse.core.domain

import androidx.paging.PagingData
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

/**
 * The museum's works. Everything that is observed comes from the device, so it works offline.
 *
 * In every repository, a flow that cannot be read ends with one [DomainResult.Failure]. Collect it again to retry.
 */
interface ArtworkRepository {

    /**
     * An endless list. Saved works show at once, and a refresh starts if they are too old. A load that fails is a
     * `LoadState.Error` with a [DataErrorException].
     */
    fun pagedArtworks(list: ArtworkList): Flow<PagingData<Artwork>>

    /** What is on the device of [list]. Null if it was never loaded. */
    fun observeSavedList(list: ArtworkList): Flow<DomainResult<SavedList?, DataError.Local>>

    /** Null while the work is not saved. */
    fun observeArtwork(id: Long): Flow<DomainResult<Artwork?, DataError.Local>>

    /** Loads the work if it is not saved or too old. After a failure, a saved work is still there. */
    suspend fun refreshArtwork(id: Long): DomainResult<Unit, DataError>

    /** About how many bytes [clearCache] would free, with the images. New images alone do not send a new size. */
    fun observeCacheSize(): Flow<DomainResult<Long, DataError.Local>>

    /** Forgets every saved work, list and image. Favorites, with their images, and recent searches stay. */
    suspend fun clearCache(): DomainResult<Unit, DataError.Local>
}

data class SavedList(
    /** When it was last loaded from the museum, for "saved 2 hours ago". */
    val savedAt: Instant,
    /** How many works are saved. 0 means the museum has none for this list. */
    val size: Int,
)

sealed interface ArtworkList {
    data object Discover : ArtworkList

    /** Works that contain all the words. Blank [words] find nothing. */
    data class Search(val words: String) : ArtworkList
}
