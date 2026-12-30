package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import com.ibrahimutkusarican.muse.core.domain.Settings
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * The guide the user chose in Settings: the device's, the demo, or none. Turned off, it is
 * [GuideAvailability.Unsupported], so no screen has to know about the switch. ViewModels use this one.
 */
class SwitchedArtGuide(
    private val device: ArtGuide,
    /** Null in release builds. */
    private val demo: ArtGuide?,
    private val settings: SettingsRepository,
    scope: CoroutineScope,
) : ArtGuide {

    /** For the "Demo" label. */
    val isDemo: StateFlow<Boolean> = settings.settings
        .map { it.isGuideEnabled && demo != null && it.isDemoGuideOn }
        .stateIn(scope, SharingStarted.Eagerly, false)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val availability: StateFlow<GuideAvailability> = settings.settings
        .map { it.guide() }
        .distinctUntilChanged()
        .flatMapLatest { it?.availability ?: flowOf(GuideAvailability.Unsupported) }
        .stateIn(scope, SharingStarted.Eagerly, GuideAvailability.Unsupported)

    /** Does nothing while the guide is off. Call it again after it is turned on. */
    override suspend fun check() {
        chosen()?.check()
    }

    /** Does nothing while the guide is off. */
    override suspend fun prepare() {
        chosen()?.prepare()
    }

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> = flow {
        when (val guide = chosen()) {
            null -> emit(GuideAnswer.Failed(GuideError.NotReady))
            else -> emitAll(guide.explain(record, style))
        }
    }

    override suspend fun interpret(query: String): SearchIntent? = chosen()?.interpret(query)

    // Not from a StateFlow: right after a change in Settings that one can still be behind.
    private suspend fun chosen(): ArtGuide? = settings.settings.first().guide()

    private fun Settings.guide(): ArtGuide? = when {
        !isGuideEnabled -> null
        isDemoGuideOn && demo != null -> demo
        else -> device
    }
}
