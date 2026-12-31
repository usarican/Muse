package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.FavoriteDao
import com.ibrahimutkusarican.muse.core.database.FavoriteEntity
import com.ibrahimutkusarican.muse.core.database.WorkEntity
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.Favorite
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class RoomFavoritesRepository(
    private val favoriteDao: FavoriteDao,
    private val clock: Clock,
) : FavoritesRepository {

    /**
     * Clearing the cache deletes works that are no longer favorites, and Undo may come after it. In memory is enough,
     * because Undo is gone too when the app is closed.
     */
    private val removed = MutableStateFlow(emptyMap<Long, WorkEntity>())

    // distinctUntilChanged: Room also emits when a work that is not a favorite is saved.
    override fun observeFavorites(sort: FavoriteSort): Flow<DomainResult<List<Favorite>, DataError.Local>> =
        when (sort) {
            FavoriteSort.Recent -> favoriteDao.observeByRecent()
            FavoriteSort.Artist -> favoriteDao.observeByArtist()
            FavoriteSort.Date -> favoriteDao.observeByDate()
        }.distinctUntilChanged().map { works -> works.map { it.toFavorite() } }.asResults()

    override fun observeIsFavorite(id: Long): Flow<DomainResult<Boolean, DataError.Local>> =
        favoriteDao.observeIsFavorite(id).distinctUntilChanged().asResults()

    override suspend fun add(id: Long): DomainResult<Unit, DataError.Local> =
        localCall { favoriteDao.add(FavoriteEntity(id, favoritedAt = clock.now())) }

    override suspend fun remove(id: Long): DomainResult<Unit, DataError.Local> =
        localCall {
            val work = favoriteDao.remove(id)
            if (work != null) removed.update { it + (id to work) }
        }

    override suspend fun restore(favorite: Favorite): DomainResult<Unit, DataError.Local> =
        localCall {
            val id = favorite.artwork.id
            val entity = FavoriteEntity(id, favorite.favoritedAt)
            val work = removed.value[id]
            if (work == null) favoriteDao.add(entity) else favoriteDao.restore(work, entity)
            removed.update { it - id }
        }
}
