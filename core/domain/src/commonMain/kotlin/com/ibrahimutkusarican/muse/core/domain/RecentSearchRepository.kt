package com.ibrahimutkusarican.muse.core.domain

import kotlinx.coroutines.flow.Flow

/** What the user searched for. Only on the device. */
interface RecentSearchRepository {

    /** Newest first, at most 10. */
    fun observeRecentSearches(): Flow<DomainResult<List<String>, DataError.Local>>

    /** Saves [text], or moves it to the top. Blank text is ignored. */
    suspend fun add(text: String): DomainResult<Unit, DataError.Local>

    suspend fun clear(): DomainResult<Unit, DataError.Local>
}
