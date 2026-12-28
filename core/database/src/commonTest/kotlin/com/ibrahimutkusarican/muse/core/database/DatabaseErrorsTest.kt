package com.ibrahimutkusarican.muse.core.database

import com.ibrahimutkusarican.muse.core.domain.DataError
import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNull

class DatabaseErrorsTest {

    @Test
    fun `a full disk is reported as DiskFull`() = databaseTest { db ->
        // SQLite reports a full disk the same way when a database may not grow any more.
        db.execute("PRAGMA max_page_count = 1")

        val error = assertFails {
            db.workDao().upsert(work(1, description = "x".repeat(1_000_000)))
        }

        assertEquals(DataError.Local.DiskFull, error.toLocalDataError())
    }

    @Test
    fun `any other SQLite error is Unknown`() = databaseTest { db ->
        val error = assertFails { db.favoriteDao().add(FavoriteEntity(workId = 404, at(0))) }

        assertEquals(DataError.Local.Unknown, error.toLocalDataError())
    }

    @Test
    fun `cancellation is not a database error`() {
        assertNull(CancellationException().toLocalDataError())
    }
}
