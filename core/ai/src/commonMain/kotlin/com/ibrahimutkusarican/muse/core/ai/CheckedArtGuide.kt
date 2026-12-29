package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * The rules every model has to follow, in one place for Kotlin and Swift:
 * it is asked only when it is ready, its output is checked, and its exceptions stay here.
 */
class CheckedArtGuide(private val platform: ArtGuide) : ArtGuide by platform {

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> = flow {
        if (availability.value != GuideAvailability.Ready) {
            emit(GuideAnswer.Failed(GuideError.NotReady))
        } else {
            emitAll(platform.explain(record, style).checked(style.maxLength))
        }
    }

    override suspend fun interpret(query: String): SearchIntent? {
        if (query.isBlank() || availability.value != GuideAvailability.Ready) return null
        return try {
            platform.interpret(query)?.checked()
        } catch (_: Exception) {
            // Rethrows if the caller was cancelled. A timeout inside the model is only a failure.
            currentCoroutineContext().ensureActive()
            null
        }
    }
}
