package com.ibrahimutkusarican.muse.presentation.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.SwitchedArtGuide
import com.ibrahimutkusarican.muse.core.domain.ArtworkList
import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.core.domain.TodaysPickRepository
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.ListReport
import com.ibrahimutkusarican.muse.presentation.Message
import com.ibrahimutkusarican.muse.presentation.MessageAction
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.savedAgo
import com.ibrahimutkusarican.muse.presentation.toDataError
import com.ibrahimutkusarican.muse.presentation.toFooter
import com.ibrahimutkusarican.muse.presentation.toUi
import com.ibrahimutkusarican.muse.presentation.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModel(
    private val artworkRepository: ArtworkRepository,
    private val todaysPick: TodaysPickRepository,
    private val favorites: FavoritesRepository,
    private val guide: SwitchedArtGuide,
    private val messages: MessageCenter,
    private val navigator: Navigator,
    private val clock: Clock,
) : ViewModel() {

    val artworks: Flow<PagingData<ArtworkUi>> = artworkRepository.pagedArtworks(ArtworkList.Discover)
        .map { page -> page.map { it.toUi() } }
        .cachedIn(viewModelScope)

    private val _state = MutableStateFlow(DiscoverState())
    val state: StateFlow<DiscoverState> = _state.asStateFlow()

    private val _effects = Channel<DiscoverEffect>(Channel.BUFFERED)
    val effects: Flow<DiscoverEffect> = _effects.receiveAsFlow()

    private val report = MutableStateFlow<ListReport?>(null)

    /** Goes up with every retry: a database flow ends when it fails, so it has to be collected again. */
    private val attempt = MutableStateFlow(0)

    /** The user pulled to refresh, so even a failure that the banner already shows needs an answer. */
    private var isRefreshAsked = false
    private var lastRefreshFailure: Throwable? = null

    init {
        viewModelScope.launch { guide.check() }
        viewModelScope.launch {
            guide.availability.collect { availability ->
                _state.update { it.copy(isGuideAvailable = availability != GuideAvailability.Unsupported) }
            }
        }
        viewModelScope.launch { observeList() }
        viewModelScope.launch { observeTodaysPick() }
        viewModelScope.launch { observeTodaysPickFavorite() }
    }

    fun onIntent(intent: DiscoverIntent) {
        when (intent) {
            is DiscoverIntent.ListChanged -> report.value = ListReport(intent.loadStates, intent.itemCount)
            DiscoverIntent.Refresh -> {
                isRefreshAsked = true
                attempt.update { it + 1 }
                _effects.trySend(DiscoverEffect.RefreshList)
            }
            DiscoverIntent.Retry -> retry()
            DiscoverIntent.ToggleTodaysPickFavorite -> toggleTodaysPickFavorite()
            is DiscoverIntent.OpenArtwork ->
                navigator.open(Route.Detail(intent.id))
            is DiscoverIntent.OpenGuide ->
                navigator.open(Route.Detail(intent.id, openGuide = true))
        }
    }

    private fun retry() {
        attempt.update { it + 1 }
        _effects.trySend(DiscoverEffect.RetryList)
    }

    private suspend fun observeList() {
        val savedList = attempt.flatMapLatest { artworkRepository.observeSavedList(ArtworkList.Discover) }
        combine(report, savedList, ::Pair).collect { (report, saved) -> if (report != null) show(report, saved) }
    }

    private fun show(report: ListReport, savedResult: DomainResult<SavedList?, DataError.Local>) {
        val saved = (savedResult as? DomainResult.Success)?.value
        val savedAgo = saved?.let { savedAgo(it.savedAt, clock.now()) }
        val hasWorks = report.itemCount > 0
        _state.update {
            it.copy(
                content = report.toContent(savedResult),
                banner = if (hasWorks) report.toBanner(savedAgo) else null,
                footer = if (hasWorks) report.loadStates.toFooter(savedAgo) else Footer.Idle,
                isRefreshing = hasWorks && report.isRefreshing,
            )
        }
        val failure = report.refreshFailure
        if (failure != null && failure !== lastRefreshFailure) {
            lastRefreshFailure = failure
            if (hasWorks) tellAbout(failure.toDataError())
            isRefreshAsked = false
        }
    }

    private fun ListReport.toContent(saved: DomainResult<SavedList?, DataError.Local>): Content {
        val failure = refreshFailure
        return when {
            itemCount > 0 -> Content.Ready
            failure != null -> Content.Error(failure.toDataError().toUiText())
            saved is DomainResult.Failure -> Content.Error(saved.error.toUiText())
            isLoading -> Content.Loading
            // The museum sent an empty collection, which is not an answer.
            saved is DomainResult.Success && saved.value?.size == 0 -> Content.Error(UiText.MuseumNotResponding)
            // The new works are saved, and the list is about to read them.
            else -> Content.Loading
        }
    }

    private fun ListReport.toBanner(savedAgo: UiText?): Banner? {
        val errors = listOfNotNull(refreshFailure, appendFailure).map { it.toDataError() }
        return when {
            DataError.Remote.NoInternet in errors -> Banner.Offline
            refreshFailure != null && savedAgo != null -> Banner.RefreshFailed(savedAgo)
            else -> null
        }
    }

    private fun tellAbout(error: DataError) {
        if (error == DataError.Remote.NoInternet && !isRefreshAsked) return
        messages.show(Message(error.toUiText(), MessageAction(UiText.Retry) { retry() }))
    }

    private suspend fun observeTodaysPick() {
        attempt.flatMapLatest { todaysPick.observeTodaysPick() }.collect { result ->
            // Without a pick the grid is still there, and it reports a broken database itself.
            val pick = (result as? DomainResult.Success)?.value
            _state.update { it.copy(todaysPick = pick?.toUi()) }
        }
    }

    private suspend fun observeTodaysPickFavorite() {
        combine(state.map { it.todaysPick?.id }.distinctUntilChanged(), attempt, ::Pair)
            .flatMapLatest { (id, _) ->
                if (id == null) flowOf(DomainResult.Success(false)) else favorites.observeIsFavorite(id)
            }
            .collect { result ->
                val isFavorite = (result as? DomainResult.Success)?.value ?: false
                _state.update { it.copy(isTodaysPickFavorite = isFavorite) }
            }
    }

    private fun toggleTodaysPickFavorite() {
        val id = state.value.todaysPick?.id ?: return
        val isFavorite = state.value.isTodaysPickFavorite
        viewModelScope.launch {
            val result = if (isFavorite) favorites.remove(id) else favorites.add(id)
            if (result is DomainResult.Failure) messages.show(Message(result.error.toUiText()))
        }
    }
}
