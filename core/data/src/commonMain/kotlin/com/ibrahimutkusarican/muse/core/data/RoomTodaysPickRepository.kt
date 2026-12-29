package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.database.PageDao
import com.ibrahimutkusarican.muse.core.database.TodaysPickDao
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.TodaysPickRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transform
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

internal class RoomTodaysPickRepository(
    private val todaysPickDao: TodaysPickDao,
    private val pageDao: PageDao,
    private val clock: Clock,
    private val timeZone: () -> TimeZone = { TimeZoneContext.System.currentTimeZone() },
) : TodaysPickRepository {

    private val discover = ArtworkList.Discover.key

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTodaysPick(): Flow<DomainResult<Artwork?, DataError.Local>> =
        days().flatMapLatest { day -> observe(day.toEpochDays()) }.distinctUntilChanged().asResults()

    private fun observe(day: Long): Flow<Artwork?> =
        combine(todaysPickDao.observe(day), pageDao.observeSavedPages(discover)) { pick, pages ->
            pick?.toArtwork() to (pages != null && pages.size > 0)
        }.transform { (pick, canChoose) ->
            // Once chosen, the database emits it.
            if (pick == null && canChoose) todaysPickDao.choose(day, discover, PAGE_SIZE) else emit(pick)
        }

    /** Looks at the clock often instead of waiting for midnight: a wait stands still while the phone sleeps. */
    private fun days(): Flow<LocalDate> = flow {
        while (true) {
            emit(clock.now().toLocalDateTime(timeZone()).date)
            delay(1.minutes)
        }
    }.distinctUntilChanged()
}
