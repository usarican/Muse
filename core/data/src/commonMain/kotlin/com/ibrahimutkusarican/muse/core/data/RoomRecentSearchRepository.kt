package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.RecentSearchDao
import com.ibrahimutkusarican.muse.core.database.RecentSearchEntity
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.RecentSearchRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock

private const val KEEP = 10

internal class RoomRecentSearchRepository(
    private val recentSearchDao: RecentSearchDao,
    private val clock: Clock,
) : RecentSearchRepository {

    override fun observeRecentSearches(): Flow<DomainResult<List<String>, DataError.Local>> =
        recentSearchDao.observe().asResults()

    override suspend fun add(text: String): DomainResult<Unit, DataError.Local> {
        val query = text.trim()
        if (query.isEmpty()) return DomainResult.Success(Unit)
        return localCall { recentSearchDao.add(RecentSearchEntity(query, clock.now()), KEEP) }
    }

    override suspend fun clear(): DomainResult<Unit, DataError.Local> = localCall { recentSearchDao.clear() }
}
