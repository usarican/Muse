package com.ibrahimutkusarican.muse.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.core.ai.SwitchedArtGuide
import com.ibrahimutkusarican.muse.core.domain.Artwork
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoritesRepository
import com.ibrahimutkusarican.muse.core.domain.toRecord
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Message
import com.ibrahimutkusarican.muse.presentation.MessageAction
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.toUi
import com.ibrahimutkusarican.muse.presentation.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [openGuide]: the user came through a Guide button, so the Guide tab is open from the start. */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    private val id: Long,
    openGuide: Boolean,
    private val artworks: ArtworkRepository,
    private val favorites: FavoritesRepository,
    private val guide: SwitchedArtGuide,
    private val messages: MessageCenter,
    private val navigator: Navigator,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    private val _effects = Channel<DetailEffect>(Channel.BUFFERED)
    val effects: Flow<DetailEffect> = _effects.receiveAsFlow()

    /** Goes up with every retry: a database flow ends when it fails, so it has to be collected again. */
    private val attempt = MutableStateFlow(0)

    private var artwork: Artwork? = null
    private var loading: Job? = null
    private var answering: Job? = null
    private var preparing: Job? = null

    /** The tab to show as soon as there are tabs. */
    private var wantedTab = if (openGuide) DetailTab.Guide else DetailTab.Details
    private var isGuideChecked = false

    init {
        viewModelScope.launch { attempt.flatMapLatest { artworks.observeArtwork(id) }.collect(::showArtwork) }
        viewModelScope.launch {
            attempt.flatMapLatest { favorites.observeIsFavorite(id) }.collect { result ->
                _state.update { it.copy(isFavorite = (result as? DomainResult.Success)?.value ?: false) }
            }
        }
        viewModelScope.launch { guide.isDemo.collect { isDemo -> _state.update { it.copy(isDemoGuide = isDemo) } } }
        viewModelScope.launch { guide.availability.collect(::showAvailability) }
        load()
        checkGuide()
    }

    fun onIntent(intent: DetailIntent) {
        when (intent) {
            is DetailIntent.SelectTab -> selectTab(intent.tab)
            DetailIntent.ToggleFavorite -> toggleFavorite()
            is DetailIntent.ChangeStyle -> changeStyle(intent.style)
            DetailIntent.StopGuide -> stopGuide()
            DetailIntent.RetryGuide ->
                if (guide.availability.value == GuideAvailability.Ready) startAnswer() else prepareGuide()
            DetailIntent.Retry -> {
                if (artwork == null) _state.update { it.copy(content = Content.Loading) }
                attempt.update { it + 1 }
                load()
            }
            DetailIntent.Share -> artwork?.let {
                _effects.trySend(DetailEffect.ShareArtwork(it.title, "https://www.artic.edu/artworks/$id"))
            }
            DetailIntent.OpenDescription ->
                if (state.value.artwork?.description != null) _effects.trySend(DetailEffect.ShowDescription)
            DetailIntent.GoBack -> navigator.back()
        }
    }

    // The work

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            val result = artworks.refreshArtwork(id)
            if (result !is DomainResult.Failure) return@launch
            // Asks the database itself: a request can fail before the saved work has reached the screen.
            val saved = artworks.observeArtwork(id).first()
            val isSaved = artwork != null || (saved as? DomainResult.Success)?.value != null
            when {
                !isSaved -> showError(result.error)
                // Everything saved is on screen, so being offline is not worth a message.
                result.error != DataError.Remote.NoInternet -> messages.show(
                    Message(
                        result.error.toUiText(),
                        MessageAction(UiText.Retry) { onIntent(DetailIntent.Retry) },
                    ),
                )
            }
        }
    }

    private fun showArtwork(result: DomainResult<Artwork?, DataError.Local>) {
        when (result) {
            is DomainResult.Failure -> if (artwork == null) showError(result.error)
            is DomainResult.Success -> {
                // Null: still loading, or the cache was cleared while the work is on screen.
                val new = result.value ?: return
                val isFirst = artwork == null
                artwork = new
                _state.update {
                    it.copy(artwork = new.toUi(), content = Content.Ready, guideSources = new.toRecord().sources())
                }
                if (isFirst) startGuideIfWanted()
            }
        }
    }

    private fun showError(error: DataError) = _state.update { it.copy(content = Content.Error(error.toUiText())) }

    private fun toggleFavorite() {
        val isFavorite = state.value.isFavorite
        viewModelScope.launch {
            val result = if (isFavorite) favorites.remove(id) else favorites.add(id)
            if (result is DomainResult.Failure) messages.show(Message(result.error.toUiText()))
        }
    }

    // The Guide

    private fun checkGuide() {
        viewModelScope.launch {
            guide.check()
            isGuideChecked = true
            _state.update { it.copy(isGuideNoteVisible = it.guide == GuideState.Hidden) }
        }
    }

    /** Can start a large download, so only when the user is at the Guide. */
    private fun prepareGuide() {
        if (preparing?.isActive == true) return
        preparing = viewModelScope.launch { guide.prepare() }
    }

    private fun showAvailability(availability: GuideAvailability) {
        if (availability != GuideAvailability.Ready) answering?.cancel()
        val new = when (availability) {
            GuideAvailability.Unsupported -> GuideState.Hidden
            GuideAvailability.Downloadable -> GuideState.Preparing(0f)
            is GuideAvailability.Downloading -> GuideState.Preparing(availability.progress)
            is GuideAvailability.Failed -> GuideState.Failed(availability.reason.toUiText())
            GuideAvailability.Ready -> GuideState.Idle
        }
        val isHidden = new == GuideState.Hidden
        _state.update {
            it.copy(
                guide = new,
                tab = if (isHidden) DetailTab.Details else wantedTab,
                isGuideNoteVisible = isHidden && isGuideChecked,
            )
        }
        startGuideIfWanted()
    }

    private fun selectTab(tab: DetailTab) {
        if (state.value.guide == GuideState.Hidden) return
        wantedTab = tab
        _state.update { it.copy(tab = tab) }
        startGuideIfWanted()
    }

    /**
     * The model is downloaded and runs only once the user looks at the Guide: the download is large,
     * and every answer costs battery and quota.
     */
    private fun startGuideIfWanted() {
        if (state.value.tab != DetailTab.Guide) return
        when {
            guide.availability.value == GuideAvailability.Downloadable -> prepareGuide()
            state.value.guide == GuideState.Idle -> startAnswer()
        }
    }

    private fun changeStyle(style: GuideStyle) {
        val current = state.value
        if (current.guideStyle == style && current.guide is GuideState.Streaming) return
        _state.update { it.copy(guideStyle = style) }
        if (guide.availability.value == GuideAvailability.Ready) startAnswer()
    }

    private fun startAnswer() {
        val record = artwork?.toRecord() ?: return
        val style = state.value.guideStyle
        answering?.cancel()
        _state.update { it.copy(guide = GuideState.Streaming("")) }
        answering = viewModelScope.launch {
            guide.explain(record, style).collect { answer ->
                val new = when (answer) {
                    is GuideAnswer.Text -> GuideState.Streaming(answer.text)
                    is GuideAnswer.Failed -> GuideState.Failed(answer.reason.toUiText())
                }
                _state.update { it.copy(guide = new) }
            }
            finishAnswer()
        }
    }

    private fun stopGuide() {
        if (state.value.guide !is GuideState.Streaming) return
        answering?.cancel()
        finishAnswer()
    }

    private fun finishAnswer() = _state.update {
        val text = (it.guide as? GuideState.Streaming)?.text ?: return@update it
        it.copy(guide = if (text.isEmpty()) GuideState.Idle else GuideState.Done(text))
    }
}

private fun ArtworkRecord.sources(): List<GuideSource> = listOf(
    GuideSource.Title to title,
    GuideSource.Artist to artist,
    GuideSource.Date to date,
    GuideSource.Medium to medium,
    GuideSource.Style to style,
    GuideSource.Description to description,
).mapNotNull { (source, value) -> source.takeUnless { value.isNullOrBlank() } }
