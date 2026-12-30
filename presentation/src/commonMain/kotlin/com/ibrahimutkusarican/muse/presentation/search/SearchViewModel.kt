package com.ibrahimutkusarican.muse.presentation.search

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
import com.ibrahimutkusarican.muse.core.domain.RecentSearchRepository
import com.ibrahimutkusarican.muse.core.domain.SavedList
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.ListReport
import com.ibrahimutkusarican.muse.presentation.Message
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.navigation.Tab
import com.ibrahimutkusarican.muse.presentation.savedAgo
import com.ibrahimutkusarican.muse.presentation.toDataError
import com.ibrahimutkusarican.muse.presentation.toFooter
import com.ibrahimutkusarican.muse.presentation.toUi
import com.ibrahimutkusarican.muse.presentation.toUiText
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val DEBOUNCE = 300.milliseconds

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val artworkRepository: ArtworkRepository,
    private val recentSearches: RecentSearchRepository,
    private val guide: SwitchedArtGuide,
    private val messages: MessageCenter,
    private val clock: Clock,
    private val navigator: Navigator,
) : ViewModel() {

    /** What the list searches for. The query while typing, or the chips joined. */
    private val words = MutableStateFlow("")

    val results: Flow<PagingData<ArtworkUi>> = words
        .flatMapLatest { artworkRepository.pagedArtworks(ArtworkList.Search(it)) }
        .map { page -> page.map { it.toUi() } }
        .cachedIn(viewModelScope)

    private val _state = MutableStateFlow(SearchState())
    val state: StateFlow<SearchState> = _state.asStateFlow()

    private val _effects = Channel<SearchEffect>(Channel.BUFFERED)
    val effects: Flow<SearchEffect> = _effects.receiveAsFlow()

    private val report = MutableStateFlow<ListReport?>(null)
    private val isInterpreting = MutableStateFlow(false)

    /** Goes up with every retry: a database flow ends when it fails, so it has to be collected again. */
    private val attempt = MutableStateFlow(0)

    /** The wait while typing, or the model at work. Every new input cancels it, so an old answer never arrives. */
    private var pending: Job? = null

    init {
        viewModelScope.launch { guide.check() }
        viewModelScope.launch {
            guide.availability.collect { availability ->
                _state.update { it.copy(isSmartSearchAvailable = availability == GuideAvailability.Ready) }
            }
        }
        viewModelScope.launch { guide.isDemo.collect { isDemo -> _state.update { it.copy(isDemoGuide = isDemo) } } }
        viewModelScope.launch {
            attempt.flatMapLatest { recentSearches.observeRecentSearches() }.collect { result ->
                // Search works without them.
                _state.update { it.copy(recent = (result as? DomainResult.Success)?.value.orEmpty()) }
            }
        }
        viewModelScope.launch { observeList() }
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.ListChanged -> report.value = ListReport(action.loadStates, action.itemCount)
            is SearchAction.ChangeQuery -> changeQuery(action.text)
            SearchAction.Submit -> submit()
            is SearchAction.RemoveChip -> removeChip(action.chip)
            SearchAction.UseKeywords -> {
                cancelPending()
                searchKeywords(state.value.query)
            }
            SearchAction.Clear -> clear()
            SearchAction.ClearRecent -> viewModelScope.launch { recentSearches.clear().reportFailure() }
            SearchAction.Retry -> {
                attempt.update { it + 1 }
                _effects.trySend(SearchEffect.RetryList)
            }
            is SearchAction.OpenArtwork -> navigator.open(Route.Detail(action.id))
            SearchAction.BrowseFavorites -> navigator.select(Tab.Favorites)
        }
    }

    private fun changeQuery(text: String) {
        // A text field can report the same text again, for example when it gets the focus.
        if (text == state.value.query) return
        if (text.isBlank()) {
            clear()
            _state.update { it.copy(query = text) }
            return
        }
        _state.update { it.copy(query = text, chips = emptyList(), isSmart = false) }
        replacePending {
            delay(DEBOUNCE)
            searchKeywords(text)
        }
    }

    private fun submit() {
        val query = state.value.query.trim()
        if (query.isEmpty()) return
        // On its own, so that typing on does not cancel it.
        viewModelScope.launch { recentSearches.add(query).reportFailure() }
        replacePending {
            isInterpreting.value = true
            val chips = guide.interpret(query)?.toChips().orEmpty()
            if (chips.isEmpty()) searchKeywords(query) else searchChips(chips)
            isInterpreting.value = false
        }
    }

    private fun removeChip(chip: FilterChip) {
        val chips = state.value.chips - chip
        if (chips.isEmpty()) {
            clear()
        } else {
            cancelPending()
            searchChips(chips)
        }
    }

    private fun clear() {
        cancelPending()
        _state.update { it.copy(query = "", chips = emptyList(), isSmart = false) }
        words.value = ""
    }

    private fun cancelPending() {
        pending?.cancel()
        isInterpreting.value = false
    }

    private fun replacePending(block: suspend CoroutineScope.() -> Unit) {
        cancelPending()
        pending = viewModelScope.launch(block = block)
    }

    private fun searchKeywords(query: String) {
        _state.update { it.copy(chips = emptyList(), isSmart = false) }
        words.value = query.trim()
    }

    private fun searchChips(chips: List<FilterChip>) {
        _state.update { it.copy(chips = chips, isSmart = true) }
        words.value = chips.joinToString(" ") { it.label }
    }

    private suspend fun observeList() {
        // The words travel with what is saved for them, so the two always belong together.
        val searches = combine(words, attempt, ::Pair).flatMapLatest { (words, _) ->
            artworkRepository.observeSavedList(ArtworkList.Search(words))
                .map { Search(words, it) }
                .onStart { emit(Search(words, DomainResult.Success(null))) }
        }
        combine(searches, isInterpreting, report, ::Triple).collect { (search, isInterpreting, report) ->
            val savedAgo = search.savedList?.let { savedAgo(it.savedAt, clock.now()) }
            _state.update {
                val content = if (isInterpreting) SearchContent.Loading else contentOf(search, report, it.chips)
                it.copy(
                    content = content,
                    footer = if (content == SearchContent.Results && report != null) {
                        report.loadStates.toFooter(savedAgo)
                    } else {
                        Footer.Idle
                    },
                )
            }
        }
    }

    private fun contentOf(search: Search, report: ListReport?, chips: List<FilterChip>): SearchContent {
        if (search.words.isEmpty()) return SearchContent.Start
        if (report == null) return SearchContent.Loading
        val failure = report.refreshFailure
        return when {
            report.itemCount > 0 -> SearchContent.Results
            failure != null -> SearchContent.Error(failure.toDataError().toUiText())
            search.saved is DomainResult.Failure -> SearchContent.Error(search.saved.error.toUiText())
            report.isLoading -> SearchContent.Loading
            search.savedList?.size == 0 -> SearchContent.Empty(chips.narrowest())
            // The new works are saved, and the list is about to read them.
            else -> SearchContent.Loading
        }
    }

    private fun DomainResult<Unit, DataError>.reportFailure() {
        if (this is DomainResult.Failure) messages.show(Message(error.toUiText()))
    }

    private class Search(val words: String, val saved: DomainResult<SavedList?, DataError.Local>) {
        val savedList: SavedList? get() = (saved as? DomainResult.Success)?.value
    }
}

private fun SearchIntent.toChips(): List<FilterChip> = buildList {
    color?.let { add(FilterChip(ChipKind.Color, it.asLabel())) }
    mood?.let { add(FilterChip(ChipKind.Mood, it.asLabel())) }
    subject?.let { add(FilterChip(ChipKind.Subject, it.asLabel())) }
    period?.let { add(FilterChip(ChipKind.Period, it.asLabel())) }
    keywords.forEach { add(FilterChip(ChipKind.Keyword, it.asLabel())) }
}

private fun String.asLabel(): String = replaceFirstChar { it.uppercase() }

/**
 * A guess, because asking the museum again without each chip would cost a request per chip. A work has to contain
 * every word, and museum records rarely name a mood or a color. The subject is what the user came for.
 */
private fun List<FilterChip>.narrowest(): FilterChip? =
    if (size < 2) null else minBy { NARROWEST_FIRST.indexOf(it.kind) }

private val NARROWEST_FIRST =
    listOf(ChipKind.Mood, ChipKind.Color, ChipKind.Period, ChipKind.Keyword, ChipKind.Subject)
