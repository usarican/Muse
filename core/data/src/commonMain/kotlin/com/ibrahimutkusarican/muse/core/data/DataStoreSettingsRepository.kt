package com.ibrahimutkusarican.muse.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.Settings
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

/** DataStore refuses any other ending. */
internal const val SETTINGS_FILE_NAME = "settings.preferences_pb"

/** There must be only one per file. A file that cannot be read is replaced by the defaults. */
internal fun settingsDataStore(
    path: String,
    scope: CoroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob()),
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    scope = scope,
    produceFile = { path.toPath() },
)

internal class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<Settings> = dataStore.data
        // The defaults are better than no app.
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toSettings() }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) = save { it[themeModeKey] = mode.name }

    override suspend fun setGuideEnabled(enabled: Boolean) = save { it[guideEnabledKey] = enabled }

    override suspend fun setDemoGuideOn(on: Boolean) = save { it[demoGuideKey] = on }

    override suspend fun setFavoriteSort(sort: FavoriteSort) = save { it[favoriteSortKey] = sort.name }

    private suspend fun save(change: (MutablePreferences) -> Unit): DomainResult<Unit, DataError.Local> =
        try {
            dataStore.edit { change(it) }
            DomainResult.Success(Unit)
        } catch (_: IOException) {
            DomainResult.Failure(DataError.Local.Unknown)
        }
}

// The names of the enum entries are in the user's file: renaming one resets that setting.
private val themeModeKey = stringPreferencesKey("theme_mode")
private val guideEnabledKey = booleanPreferencesKey("guide_enabled")
private val demoGuideKey = booleanPreferencesKey("demo_guide")
private val favoriteSortKey = stringPreferencesKey("favorite_sort")

private fun Preferences.toSettings(): Settings {
    val defaults = Settings()
    return Settings(
        themeMode = ThemeMode.entries.find { it.name == this[themeModeKey] } ?: defaults.themeMode,
        isGuideEnabled = this[guideEnabledKey] ?: defaults.isGuideEnabled,
        favoriteSort = FavoriteSort.entries.find { it.name == this[favoriteSortKey] } ?: defaults.favoriteSort,
        isDemoGuideOn = this[demoGuideKey] ?: defaults.isDemoGuideOn,
    )
}
