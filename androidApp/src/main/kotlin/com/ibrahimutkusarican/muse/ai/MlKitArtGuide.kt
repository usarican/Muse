package com.ibrahimutkusarican.muse.ai

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.ibrahimutkusarican.muse.core.ai.ArtGuide
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.ai.GuidePrompts
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.core.ai.parseSearchIntent
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Gemini Nano as an [ArtGuide]. Use it inside [CheckedArtGuide], which handles most failures. */
internal class MlKitArtGuide(private val model: NanoModel) : ArtGuide {

    private val _availability = MutableStateFlow<GuideAvailability>(GuideAvailability.Unsupported)
    override val availability: StateFlow<GuideAvailability> = _availability.asStateFlow()

    private val preparing = Mutex()

    /**
     * A second caller waits for the first and then checks again. If the first is cancelled during
     * a download, the second one carries on with it.
     */
    override suspend fun prepare() = preparing.withLock {
        val status = try {
            model.status()
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            _availability.value = e.asStatusFailure()
            return@withLock
        }
        when (status) {
            FeatureStatus.AVAILABLE -> _availability.value = GuideAvailability.Ready
            FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING -> download()
            else -> _availability.value = GuideAvailability.Unsupported
        }
    }

    private suspend fun download() {
        _availability.value = GuideAvailability.Downloading(0f)
        var totalBytes = 0L
        val end = try {
            model.download()
                .onEach { step ->
                    when (step) {
                        is DownloadStatus.DownloadStarted -> totalBytes = step.bytesToDownload
                        is DownloadStatus.DownloadProgress ->
                            _availability.value =
                                GuideAvailability.Downloading(progress(step.totalBytesDownloaded, totalBytes))
                        else -> Unit
                    }
                }
                .firstOrNull { it is DownloadStatus.DownloadCompleted || it is DownloadStatus.DownloadFailed }
        } catch (_: Exception) {
            currentCoroutineContext().ensureActive()
            null
        }
        _availability.value = when (end) {
            is DownloadStatus.DownloadCompleted -> GuideAvailability.Ready
            else -> GuideAvailability.Failed(GuideError.DownloadFailed)
        }
    }

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> = flow {
        val answer = StringBuilder()
        try {
            model.stream(GuidePrompts.explain(record, style)).collect { piece ->
                answer.append(piece)
                emit(GuideAnswer.Text(answer.toString()))
            }
        } catch (e: GenAiException) {
            // CheckedArtGuide turns every other exception into GuideError.Unknown.
            val reason = when (e.errorCode) {
                in BLOCKED -> GuideError.Blocked
                in QUOTA -> GuideError.QuotaExceeded
                else -> throw e
            }
            emit(GuideAnswer.Failed(reason))
        }
    }

    override suspend fun interpret(query: String): SearchIntent? =
        parseSearchIntent(model.answer(GuidePrompts.interpret(query)))

    private companion object {
        /** Errors that mean the device cannot run the model, so "Try again" would not help. */
        val UNSUPPORTED = setOf(
            GenAiException.ErrorCode.AICORE_INCOMPATIBLE,
            GenAiException.ErrorCode.FEATURE_NOT_FOUND,
            GenAiException.ErrorCode.NEEDS_SYSTEM_UPDATE,
            GenAiException.ErrorCode.NOT_AVAILABLE,
            GenAiException.ErrorCode.NOT_SUPPORTED,
        )

        /** The request or the answer did not pass ML Kit's policy check. */
        val BLOCKED = setOf(
            GenAiException.ErrorCode.REQUEST_PROCESSING_ERROR,
            GenAiException.ErrorCode.RESPONSE_GENERATION_ERROR,
            GenAiException.ErrorCode.RESPONSE_PROCESSING_ERROR,
        )

        /** Too many requests in a short time, or in a long one such as a day. Both pass by waiting. */
        val QUOTA = setOf(
            GenAiException.ErrorCode.BUSY,
            GenAiException.ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED,
        )

        fun Exception.asStatusFailure(): GuideAvailability = when ((this as? GenAiException)?.errorCode) {
            in UNSUPPORTED -> GuideAvailability.Unsupported
            in QUOTA -> GuideAvailability.Failed(GuideError.QuotaExceeded)
            else -> GuideAvailability.Failed(GuideError.Unknown)
        }

        fun progress(bytes: Long, total: Long): Float =
            if (total <= 0) 0f else (bytes.toFloat() / total).coerceIn(0f, 1f)
    }
}
