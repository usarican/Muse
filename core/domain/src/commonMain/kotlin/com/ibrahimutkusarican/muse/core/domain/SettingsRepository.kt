package com.ibrahimutkusarican.muse.core.domain

import kotlinx.coroutines.flow.Flow

/** The user's choices. They survive a restart. */
interface SettingsRepository {

    val settings: Flow<Settings>

    suspend fun setThemeMode(mode: ThemeMode): DomainResult<Unit, DataError.Local>

    suspend fun setGuideEnabled(enabled: Boolean): DomainResult<Unit, DataError.Local>

    /** Only debug builds use it: see [Settings.isDemoGuideOn]. */
    suspend fun setDemoGuideOn(on: Boolean): DomainResult<Unit, DataError.Local>

    suspend fun setFavoriteSort(sort: FavoriteSort): DomainResult<Unit, DataError.Local>
}

/** The defaults are what a new user gets. */
data class Settings(
    val themeMode: ThemeMode = ThemeMode.System,
    val isGuideEnabled: Boolean = true,
    val favoriteSort: FavoriteSort = FavoriteSort.Recent,
    /** Saved answers instead of a model. Release builds ignore it. */
    val isDemoGuideOn: Boolean = false,
)

/** [System] follows the phone. */
enum class ThemeMode { System, Light, Dark }
