package com.ibrahimutkusarican.muse.core.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.ibrahimutkusarican.muse.core.database.FavoriteDao
import com.ibrahimutkusarican.muse.core.database.PageDao
import com.ibrahimutkusarican.muse.core.database.WorkDao
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.ImageCache
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.core.domain.imageUrls
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Clock

internal class OfflineFirstArtworkRepository(
    private val api: ArtworkApi,
    private val pageDao: PageDao,
    private val workDao: WorkDao,
    private val favoriteDao: FavoriteDao,
    private val images: ImageCache,
    private val clock: Clock,
) : ArtworkRepository {

    /** Goes up when the cache is cleared. Paging does not load again by itself once it has reached the end. */
    private val cacheVersion = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun pagedArtworks(list: ArtworkList): Flow<PagingData<Artwork>> {
        if (list.findsNothing) return flowOf(PagingData.empty(noWorks))
        return cacheVersion
            .flatMapLatest { pager(list).flow }
            .map { page -> page.map { it.toArtwork() } }
    }

    @OptIn(ExperimentalPagingApi::class)
    private fun pager(list: ArtworkList) = Pager(
        config = pagingConfig,
        remoteMediator = ArtworkRemoteMediator(list, api, pageDao, clock),
        pagingSourceFactory = { DataErrorPagingSource(pageDao.pagingSource(list.key)) },
    )

    override fun observeSavedList(list: ArtworkList): Flow<DomainResult<SavedList?, DataError.Local>> {
        if (list.findsNothing) return flowOf(DomainResult.Success(null))
        return pageDao.observeSavedPages(list.key)
            .distinctUntilChanged()
            .map { pages -> pages?.let { SavedList(it.cachedAt, it.size) } }
            .asResults()
    }

    override fun observeArtwork(id: Long): Flow<DomainResult<Artwork?, DataError.Local>> =
        workDao.observe(id).distinctUntilChanged().map { it?.toArtwork() }.asResults()

    override fun observeCacheSize(): Flow<DomainResult<Long, DataError.Local>> =
        combine(workDao.observeCacheSize(), favoriteImages(), cacheVersion) { texts, keep, _ ->
            texts + images.size(keep)
        }.distinctUntilChanged().asResults()

    override suspend fun refreshArtwork(id: Long): DomainResult<Unit, DataError> =
        localCall { workDao.observe(id).first() }.then { saved ->
            if (saved != null && saved.cachedAt.isFresh(clock.now(), ARTWORK_CACHE_AGE)) {
                DomainResult.Success(Unit)
            } else {
                loadArtwork(id)
            }
        }

    override suspend fun clearCache(): DomainResult<Unit, DataError.Local> = localCall {
        val keep = favoriteImages().first()
        workDao.clearCache()
        images.clear(keep)
        cacheVersion.update { it + 1 }
    }

    private fun favoriteImages(): Flow<Set<String>> = favoriteDao.observeByRecent()
        .map { works -> works.flatMapTo(mutableSetOf()) { it.toFavorite().artwork.imageUrls } }
        .distinctUntilChanged()

    private suspend fun loadArtwork(id: Long): DomainResult<Unit, DataError> =
        api.artwork(id).then { response ->
            localCall { workDao.upsert(response.data.toEntity(response.config.iiifUrl, clock.now())) }
        }
}

/**
 * Paging asks the museum for the next page as soon as it has read the last saved one, and every saved page makes it
 * read [PagingConfig.initialLoadSize] works again. The default of three pages would fetch one page more at each start.
 *
 * That second read starts near the visible works. Placeholders keep the place of those above, so the list does not jump.
 */
private val pagingConfig = PagingConfig(
    pageSize = PAGE_SIZE,
    prefetchDistance = 6,
    enablePlaceholders = true,
    initialLoadSize = PAGE_SIZE * 2,
)

/** Without load states, a screen would keep waiting for the first answer. */
private val noWorks = LoadState.NotLoading(endOfPaginationReached = true).let { LoadStates(it, it, it) }
