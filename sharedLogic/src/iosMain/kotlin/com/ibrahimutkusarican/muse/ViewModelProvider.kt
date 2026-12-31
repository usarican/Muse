package com.ibrahimutkusarican.muse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.detail.DetailViewModel
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverViewModel
import com.ibrahimutkusarican.muse.presentation.favorites.FavoritesViewModel
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.search.SearchViewModel
import com.ibrahimutkusarican.muse.presentation.settings.SettingsViewModel
import kotlinx.coroutines.cancel
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform

/** What the Swift wrappers need from Koin: Swift cannot call `get<T>()`. Call `initKoin()` first. */
object ViewModelProvider {
    private val koin get() = KoinPlatform.getKoin()

    fun discover(): DiscoverViewModel = koin.get()
    fun detail(id: Long, openGuide: Boolean): DetailViewModel = koin.get { parametersOf(id, openGuide) }
    fun search(): SearchViewModel = koin.get()
    fun favorites(): FavoritesViewModel = koin.get()
    fun settings(): SettingsViewModel = koin.get()

    fun messages(): MessageCenter = koin.get()
    fun navigator(): Navigator = koin.get()

    /** Every wrapper calls it in `deinit`. iOS has no ViewModelStore that would do it. */
    fun close(viewModel: ViewModel) = viewModel.viewModelScope.cancel()
}
