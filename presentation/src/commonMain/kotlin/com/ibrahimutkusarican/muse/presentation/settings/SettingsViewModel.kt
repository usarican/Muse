package com.ibrahimutkusarican.muse.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.SwitchedArtGuide
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import com.ibrahimutkusarican.muse.core.domain.ArtworkRepository
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.presentation.Message
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.toUiText
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModel(
    private val settings: SettingsRepository,
    private val artworks: ArtworkRepository,
    private val guide: SwitchedArtGuide,
    private val messages: MessageCenter,
    appInfo: AppInfo,
) : ViewModel() {

    private val _state =
        MutableStateFlow(SettingsState(isDemoGuideVisible = appInfo.isDebug, version = appInfo.version))
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    /** Goes up to measure the cache again. A size that could not be read gets another chance. */
    private val attempt = MutableStateFlow(0)

    /** The device was asked, so `Unsupported` is an answer and not only the start value. */
    private val isGuideChecked = MutableStateFlow(false)
    private var asking: Job? = null

    init {
        viewModelScope.launch {
            combine(settings.settings, guide.availability, isGuideChecked, ::Triple)
                .collect { (settings, availability, isChecked) ->
                    val isUnsupported = availability == GuideAvailability.Unsupported
                    _state.update {
                        it.copy(
                            isLoaded = true,
                            themeMode = settings.themeMode,
                            isGuideEnabled = settings.isGuideEnabled,
                            isGuideSupported = !(isChecked && settings.isGuideEnabled && isUnsupported),
                            guide = availability,
                            isDemoGuideOn = it.isDemoGuideVisible && settings.isDemoGuideOn,
                        )
                    }
                }
        }
        viewModelScope.launch {
            attempt.flatMapLatest { artworks.observeCacheSize() }.collect { result ->
                _state.update { it.copy(cacheSizeInBytes = (result as? DomainResult.Success)?.value) }
            }
        }
        checkGuide()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.RefreshCacheSize -> attempt.update { it + 1 }
            is SettingsIntent.SetTheme -> save { settings.setThemeMode(intent.mode) }
            is SettingsIntent.SetGuideEnabled -> save {
                settings.setGuideEnabled(intent.isEnabled).also { checkGuide() }
            }
            is SettingsIntent.SetDemoGuide -> if (state.value.isDemoGuideVisible) {
                save { settings.setDemoGuideOn(intent.isOn).also { checkGuide() } }
            }
            SettingsIntent.RetryGuide -> askGuide { prepare() }
            SettingsIntent.ClearCache -> clearCache()
            is SettingsIntent.OpenLink -> _effects.trySend(intent.link.toEffect())
        }
    }

    /** The guide can be another one than before, so it is asked again. */
    private fun checkGuide() = askGuide { check() }

    private fun askGuide(ask: suspend SwitchedArtGuide.() -> Unit) {
        asking?.cancel()
        isGuideChecked.value = false
        asking = viewModelScope.launch {
            guide.ask()
            isGuideChecked.value = true
        }
    }

    private fun clearCache() {
        viewModelScope.launch {
            val text = when (val result = artworks.clearCache()) {
                is DomainResult.Success -> UiText.CacheCleared
                is DomainResult.Failure -> result.error.toUiText()
            }
            attempt.update { it + 1 }
            messages.show(Message(text))
        }
    }

    private fun save(change: suspend () -> DomainResult<Unit, DataError.Local>) {
        viewModelScope.launch {
            val result = change()
            if (result is DomainResult.Failure) messages.show(Message(result.error.toUiText()))
        }
    }
}

private fun SettingsLink.toEffect(): SettingsEffect = when (this) {
    SettingsLink.MuseumApi -> SettingsEffect.OpenUrl("https://api.artic.edu/docs/")
    SettingsLink.SourceCode -> SettingsEffect.OpenUrl("https://github.com/usarican/Muse")
    SettingsLink.Licenses -> SettingsEffect.ShowLicenses
}
