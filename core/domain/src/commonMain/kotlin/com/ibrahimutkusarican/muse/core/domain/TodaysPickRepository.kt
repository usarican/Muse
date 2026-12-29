package com.ibrahimutkusarican.muse.core.domain

import kotlinx.coroutines.flow.Flow

/** One work of Discover, the same for a whole day. */
interface TodaysPickRepository {

    /** Changes at midnight on the device. Null while no work is saved to choose from. */
    fun observeTodaysPick(): Flow<DomainResult<Artwork?, DataError.Local>>
}
