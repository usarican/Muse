package com.ibrahimutkusarican.muse.core.data

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.ibrahimutkusarican.muse.core.database.PageDao
import com.ibrahimutkusarican.muse.core.database.PageMetaEntity
import com.ibrahimutkusarican.muse.core.database.WorkEntity
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.network.ArtworkApi
import com.ibrahimutkusarican.muse.core.network.dto.ArtworkPageDto
import kotlin.time.Clock

/** Loads the pages of one list from the museum and saves them. The UI reads them from the database. */
@OptIn(ExperimentalPagingApi::class)
internal class ArtworkRemoteMediator(
    private val list: ArtworkList,
    private val api: ArtworkApi,
    private val pageDao: PageDao,
    private val clock: Clock,
) : RemoteMediator<Int, WorkEntity>() {

    override suspend fun initialize(): InitializeAction =
        when (val meta = localCall { pageDao.meta(list.key) }) {
            is DomainResult.Success -> {
                val isFresh = meta.value?.cachedAt?.isFresh(clock.now(), list.cacheAge) ?: false
                if (isFresh) InitializeAction.SKIP_INITIAL_REFRESH else InitializeAction.LAUNCH_INITIAL_REFRESH
            }
            // The refresh meets the same problem, and it can report it.
            is DomainResult.Failure -> InitializeAction.LAUNCH_INITIAL_REFRESH
        }

    override suspend fun load(loadType: LoadType, state: PagingState<Int, WorkEntity>): MediatorResult {
        val isLastPage = when (loadType) {
            LoadType.REFRESH -> loadFirstPage()
            LoadType.APPEND -> loadNextPage()
            // A list always starts at page 1.
            LoadType.PREPEND -> DomainResult.Success(true)
        }
        return when (isLastPage) {
            is DomainResult.Success -> MediatorResult.Success(endOfPaginationReached = isLastPage.value)
            is DomainResult.Failure -> MediatorResult.Error(DataErrorException(isLastPage.error))
        }
    }

    /** Replaces the list, but only after the new page has arrived: a failed refresh keeps the saved works. */
    private suspend fun loadFirstPage(): DomainResult<Boolean, DataError> =
        fetch(FIRST_PAGE).then { page ->
            val now = clock.now()
            val nextPage = page.nextPageAfter(FIRST_PAGE)
            localCall {
                pageDao.replaceWithFirstPage(
                    PageMetaEntity(list.key, nextPage, page.pagination.totalPages, cachedAt = now),
                    page.toEntities(now),
                )
                nextPage == null
            }
        }

    private suspend fun loadNextPage(): DomainResult<Boolean, DataError> =
        localCall { pageDao.meta(list.key) }.then { meta ->
            when {
                // The cache was cleared while the list was on screen: start again.
                meta == null -> loadFirstPage()
                else -> when (val number = meta.nextPage) {
                    null -> DomainResult.Success(true)
                    else -> loadPage(number)
                }
            }
        }

    private suspend fun loadPage(number: Int): DomainResult<Boolean, DataError> =
        fetch(number).then { page ->
            val nextPage = page.nextPageAfter(number)
            localCall {
                pageDao.appendPage(list.key, nextPage, page.pagination.totalPages, page.toEntities(clock.now()))
            }.then { isSaved ->
                // Not saved: the cache was cleared while this page was loading.
                if (isSaved) DomainResult.Success(nextPage == null) else loadFirstPage()
            }
        }

    private suspend fun fetch(page: Int): DomainResult<ArtworkPageDto, DataError.Remote> =
        api.search(query = list.key.ifEmpty { null }, page = page, limit = PAGE_SIZE)

    private companion object {
        const val FIRST_PAGE = 1
    }
}

/** Null at the end: the last page, or the last one the museum's search limit allows. */
private fun ArtworkPageDto.nextPageAfter(number: Int): Int? =
    (number + 1).takeIf { it <= pagination.totalPages && it * PAGE_SIZE <= SEARCH_LIMIT }
