package com.ibrahimutkusarican.muse.core.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.ibrahimutkusarican.muse.core.database.toLocalDataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException

/** Room's source already reports what goes wrong instead of throwing it. This makes it a [DataErrorException]. */
internal class DataErrorPagingSource<K : Any, V : Any>(
    private val source: PagingSource<K, V>,
) : PagingSource<K, V>() {

    init {
        source.registerInvalidatedCallback(::invalidate)
        registerInvalidatedCallback(source::invalidate)
    }

    override val jumpingSupported: Boolean get() = source.jumpingSupported

    override val keyReuseSupported: Boolean get() = source.keyReuseSupported

    override fun getRefreshKey(state: PagingState<K, V>): K? = source.getRefreshKey(state)

    override suspend fun load(params: LoadParams<K>): LoadResult<K, V> =
        when (val page = source.load(params)) {
            is LoadResult.Error -> page.throwable.toLocalDataError()
                ?.let { LoadResult.Error(DataErrorException(it)) }
                ?: page
            else -> page
        }
}
