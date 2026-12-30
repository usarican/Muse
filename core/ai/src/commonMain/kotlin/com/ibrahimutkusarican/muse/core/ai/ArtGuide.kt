package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** The on-device model. Each platform writes one and wraps it in [CheckedArtGuide]. */
interface ArtGuide {

    /** [GuideAvailability.Unsupported] until the first [check], so nothing is offered too early. */
    val availability: StateFlow<GuideAvailability>

    /**
     * Asks the device what it can do and never downloads. Every screen that shows the Guide or smart
     * search calls it. A failed download stays [GuideAvailability.Failed] until [prepare] is called.
     */
    suspend fun check()

    /**
     * Downloads the model if needed. Only for a user who opened the Guide or asked to try again,
     * because the download is large. Call it again to retry after
     * [GuideAvailability.Failed]. The outcome is in [availability]; this never throws a failure.
     */
    suspend fun prepare()

    /** Starts when collected, stops when the collector is cancelled. */
    fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer>

    /** Null means: use the query as keywords. */
    suspend fun interpret(query: String): SearchIntent?
}

sealed interface GuideAvailability {
    data object Ready : GuideAvailability

    /** The device can run the model but does not have it yet. [ArtGuide.prepare] gets it. */
    data object Downloadable : GuideAvailability

    /** [progress] goes from 0 to 1. */
    data class Downloading(val progress: Float) : GuideAvailability
    data object Unsupported : GuideAvailability
    data class Failed(val reason: GuideError) : GuideAvailability
}

sealed interface GuideAnswer {
    /** The whole answer so far, not only the new part. */
    data class Text(val text: String) : GuideAnswer

    /** Always the last one. Text sent before it is still valid. */
    data class Failed(val reason: GuideError) : GuideAnswer
}

enum class GuideError {
    /** Asked while the model was not [GuideAvailability.Ready]. */
    NotReady,
    DownloadFailed,

    /** The model's safety filter refused. */
    Blocked,
    EmptyAnswer,

    /** The device allows no more answers for now. Only waiting helps, so never retry it automatically. */
    QuotaExceeded,
    Unknown,
}

enum class GuideStyle { Standard, Shorter, Deeper, Kids }
