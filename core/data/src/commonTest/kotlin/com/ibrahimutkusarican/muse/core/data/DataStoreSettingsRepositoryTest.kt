package com.ibrahimutkusarican.muse.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.Settings
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.Path
import okio.SYSTEM

class DataStoreSettingsRepositoryTest {

    private val directory: Path =
        FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "muse-settings-${Random.nextLong().toULong()}"
    private val file = directory / SETTINGS_FILE_NAME

    @AfterTest
    fun tearDown() = FileSystem.SYSTEM.deleteRecursively(directory)

    @Test
    fun `a new user gets the defaults`() = runTest {
        launchApp { assertEquals(Settings(ThemeMode.System, true, FavoriteSort.Recent), it.settings.first()) }
    }

    @Test
    fun `settings survive a restart`() = runTest {
        launchApp {
            assertSuccess(it.setThemeMode(ThemeMode.Dark))
            assertSuccess(it.setGuideEnabled(false))
            assertSuccess(it.setFavoriteSort(FavoriteSort.Artist))
            assertSuccess(it.setDemoGuideOn(true))
        }

        launchApp {
            assertEquals(
                Settings(ThemeMode.Dark, false, FavoriteSort.Artist, isDemoGuideOn = true),
                it.settings.first(),
            )
        }
    }

    @Test
    fun `a broken file gives the defaults and can be written again`() = runTest {
        FileSystem.SYSTEM.createDirectories(directory)
        FileSystem.SYSTEM.write(file) { writeUtf8("not a settings file") }

        launchApp {
            assertEquals(Settings(), it.settings.first())
            assertSuccess(it.setThemeMode(ThemeMode.Light))
            assertEquals(ThemeMode.Light, it.settings.first().themeMode)
        }
    }

    @Test
    fun `a disk that fails gives the defaults and an error`() = runTest {
        val repository = DataStoreSettingsRepository(BrokenDataStore)

        assertEquals(Settings(), repository.settings.first())
        assertEquals(DomainResult.Failure(DataError.Local.Unknown), repository.setGuideEnabled(false))
    }

    /** Opens the file, and lets go of it at the end, like an app that is closed. */
    private suspend fun TestScope.launchApp(block: suspend (DataStoreSettingsRepository) -> Unit) {
        val job = Job()
        block(DataStoreSettingsRepository(settingsDataStore(file.toString(), CoroutineScope(coroutineContext + job))))
        job.cancelAndJoin()
    }
}

private object BrokenDataStore : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow { throw IOException("broken by the test") }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        throw IOException("broken by the test")
}
