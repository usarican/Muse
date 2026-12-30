package com.ibrahimutkusarican.muse.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.LoadStates
import com.ibrahimutkusarican.muse.core.ai.SwitchedArtGuide
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DataErrorException
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** Everything a ViewModel needs, with fakes at the edges. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class ViewModelTestScope(val test: TestScope) {
    val artworks = FakeArtworkRepository()
    val todaysPick = FakeTodaysPickRepository()
    val favorites = FakeFavoritesRepository()
    val recentSearches = FakeRecentSearchRepository()
    val settings = FakeSettingsRepository()
    val model = ScriptedArtGuide()
    val demo = ScriptedArtGuide()
    val guide = SwitchedArtGuide(model, demo, settings, test.backgroundScope)
    val messageCenter = MessageCenter(test.backgroundScope)
    val navigator = Navigator()

    val messages: List<Message> = collected(messageCenter.messages)
    val texts: List<UiText> get() = messages.map { it.text }

    /** Everywhere the ViewModels wanted to go. */
    val navigation: List<NavigationCommand> = collected(navigator.commands)

    private val viewModels = mutableListOf<ViewModel>()

    /** Starts the ViewModel and lets it settle. */
    fun <T : ViewModel> open(viewModel: T): T {
        viewModels += viewModel
        settle()
        return viewModel
    }

    /** What the platform does when the screen is gone for good. */
    fun close(viewModel: ViewModel) {
        viewModel.viewModelScope.cancel()
        settle()
    }

    fun closeAll() {
        viewModels.forEach { it.viewModelScope.cancel() }
        settle()
    }

    fun settle() = test.runCurrent()

    /** Everything [flow] sends from now on. */
    fun <T> collected(flow: Flow<T>): List<T> {
        val items = mutableListOf<T>()
        test.backgroundScope.launch { flow.collect { items += it } }
        settle()
        return items
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
internal fun viewModelTest(block: suspend ViewModelTestScope.() -> Unit) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    val scope = ViewModelTestScope(this)
    try {
        scope.block()
    } finally {
        scope.closeAll()
        Dispatchers.resetMain()
    }
}

internal val idle = LoadState.NotLoading(endOfPaginationReached = false)
internal val end = LoadState.NotLoading(endOfPaginationReached = true)
internal fun failed(error: DataError) = LoadState.Error(DataErrorException(error))

/** What Paging says about a list with a mediator. [refresh] and [append] are the museum's side. */
internal fun loadStates(
    refresh: LoadState = idle,
    append: LoadState = idle,
    sourceRefresh: LoadState = idle,
    sourceAppend: LoadState = idle,
) = CombinedLoadStates(
    refresh = refresh,
    prepend = end,
    append = append,
    source = LoadStates(sourceRefresh, end, sourceAppend),
    mediator = LoadStates(refresh, end, append),
)
