package com.ibrahimutkusarican.muse.core.data

import app.cash.turbine.test
import com.ibrahimutkusarican.muse.core.database.PageMetaEntity
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import kotlinx.coroutines.flow.toList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

class RoomTodaysPickRepositoryTest {

    // FakeClock starts at 13:46 UTC.

    @Test
    fun `the pick appears once the first page is saved`() = dataTest {
        todaysPick.observeTodaysPick().test {
            assertNull(awaitItem().value())
            saveFirstPage(1L..20L)
            assertNotNull(awaitItem().value())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `the pick stays all day when the list changes`() = dataTest {
        saveFirstPage(1L..20L)
        val pick = pick()

        clock.advanceBy(10.hours)
        saveFirstPage(21L..40L)

        assertEquals(pick, pick())
    }

    @Test
    fun `the pick changes at midnight while the screen is open`() = dataTest {
        saveFirstPage(1L..20L)
        todaysPick.observeTodaysPick().test {
            val today = awaitItem().value()

            clock.advanceBy(11.hours)

            assertNotEquals(today, awaitItem().value())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `two days in a row never have the same pick`() = dataTest {
        saveFirstPage(1L..3L)
        val picks = List(5) { pick().also { clock.advanceBy(1.days) } }

        assertTrue(picks.zipWithNext().none { (today, tomorrow) -> today == tomorrow }, "picks: $picks")
    }

    @Test
    fun `clearing the cache brings the same pick back`() = dataTest {
        saveFirstPage(1L..20L)
        val pick = pick()

        artworks.clearCache()
        assertNull(todaysPick.observeTodaysPick().firstValue())
        saveFirstPage(1L..20L)

        assertEquals(pick, pick())
    }

    @Test
    fun `a database that cannot be read is a failure`() = dataTest {
        breakWorks()

        assertEquals(
            listOf(DomainResult.Failure(DataError.Local.Unknown)),
            todaysPick.observeTodaysPick().toList(),
        )
    }

    private suspend fun DataTestScope.pick(): Long = assertNotNull(todaysPick.observeTodaysPick().firstValue()).id

    private suspend fun DataTestScope.saveFirstPage(ids: LongRange) = database.pageDao().replaceWithFirstPage(
        PageMetaEntity(query = "", nextPage = 2, totalPages = 5, cachedAt = clock.now()),
        ids.map { dto(it).toEntity(IIIF_URL, clock.now()) },
    )
}
