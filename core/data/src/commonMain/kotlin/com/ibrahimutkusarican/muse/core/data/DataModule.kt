package com.ibrahimutkusarican.muse.core.data

import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import com.ibrahimutkusarican.muse.core.domain.RecentSearchRepository
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.core.domain.TodaysPickRepository
import org.koin.core.module.Module
import org.koin.core.scope.Scope
import org.koin.dsl.module
import kotlin.time.Clock

val dataModule: Module = module {
    single<Clock> { Clock.System }
    single<ArtworkRepository> { OfflineFirstArtworkRepository(get(), get(), get(), get(), get(), get()) }
    single<FavoritesRepository> { RoomFavoritesRepository(get(), get()) }
    single<RecentSearchRepository> { RoomRecentSearchRepository(get(), get()) }
    single<TodaysPickRepository> { RoomTodaysPickRepository(get(), get(), get()) }
    // Holds the only DataStore of the settings file.
    single<SettingsRepository> { DataStoreSettingsRepository(settingsDataStore(settingsPath())) }
}

/** Each platform decides where the file lives. */
internal expect fun Scope.settingsPath(): String
