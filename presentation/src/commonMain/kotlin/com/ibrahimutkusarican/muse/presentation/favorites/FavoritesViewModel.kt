package com.ibrahimutkusarican.muse.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.Favorite
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Message
import com.ibrahimutkusarican.muse.presentation.MessageAction
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.UiText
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModel(
    private val favorites: FavoritesRepository,
    private val settings: SettingsRepository,
    private val messages: MessageCenter,
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesState())
    val state: StateFlow<FavoritesState> = _state.asStateFlow()

    private val _effects = Channel<FavoritesEffect>(Channel.BUFFERED)
    val effects: Flow<FavoritesEffect> = _effects.receiveAsFlow()

    /** Goes up with every retry: a database flow ends when it fails, so it has to be collected again. */
    private val attempt = MutableStateFlow(0)

    /** With the time each one was saved, which Undo needs. */
    private var saved: List<Favorite> = emptyList()

    init {
        viewModelScope.launch {
            val sort = settings.settings.map { it.favoriteSort }.distinctUntilChanged()
            combine(sort, attempt, ::Pair)
                .flatMapLatest { (sort, _) -> favorites.observeFavorites(sort).map { sort to it } }
                .collect { (sort, result) -> show(sort, result) }
        }
    }

    fun onIntent(intent: FavoritesIntent) {
        when (intent) {
            is FavoritesIntent.ChangeSort ->
                viewModelScope.launch { settings.setFavoriteSort(intent.sort).reportFailure() }
            is FavoritesIntent.Remove -> remove(intent.id)
            is FavoritesIntent.OpenArtwork -> _effects.trySend(FavoritesEffect.NavigateToDetail(intent.id))
            FavoritesIntent.BrowseDiscover -> _effects.trySend(FavoritesEffect.NavigateToDiscover)
            FavoritesIntent.Retry -> {
                _state.update { it.copy(content = Content.Loading) }
                attempt.update { it + 1 }
            }
        }
    }

    private fun show(sort: FavoriteSort, result: DomainResult<List<Favorite>, DataError.Local>) {
        when (result) {
            is DomainResult.Success -> {
                saved = result.value
                val items = result.value.map { it.artwork.toUi() }
                _state.update { it.copy(items = items, sort = sort, content = Content.Ready) }
            }
            is DomainResult.Failure ->
                _state.update { it.copy(sort = sort, content = Content.Error(result.error.toUiText())) }
        }
    }

    private fun remove(id: Long) {
        val favorite = saved.find { it.artwork.id == id } ?: return
        viewModelScope.launch {
            when (val result = favorites.remove(id)) {
                is DomainResult.Failure -> result.reportFailure()
                is DomainResult.Success -> messages.show(
                    Message(
                        UiText.FavoriteRemoved(favorite.artwork.title),
                        MessageAction(UiText.Undo) { favorites.restore(favorite).reportFailure() },
                    ),
                )
            }
        }
    }

    private fun DomainResult<Unit, DataError>.reportFailure() {
        if (this is DomainResult.Failure) messages.show(Message(error.toUiText()))
    }
}
