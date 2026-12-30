package com.ibrahimutkusarican.muse.presentation

import com.ibrahimutkusarican.muse.presentation.detail.DetailViewModel
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverViewModel
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesViewModel
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.search.SearchViewModel
import com.ibrahimutkusarican.muse.presentation.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

/** ViewModels are factories: how long one lives is up to the platform that asks for it. */
val presentationModule: Module = module {
    // Lives as long as the app.
    single { MessageCenter(CoroutineScope(SupervisorJob() + Dispatchers.Default)) }
    single { Navigator() }
    factory { DiscoverViewModel(get(), get(), get(), get(), get(), get(), get()) }
    // parametersOf(id, openGuide)
    factory { (id: Long, openGuide: Boolean) -> DetailViewModel(id, openGuide, get(), get(), get(), get(), get()) }
    factory { SearchViewModel(get(), get(), get(), get(), get(), get()) }
    factory { FavoritesViewModel(get(), get(), get(), get()) }
    factory { SettingsViewModel(get(), get(), get(), get(), get()) }
}
