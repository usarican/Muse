package com.ibrahimutkusarican.muse

import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow

/** Swift cannot create a Kotlin flow. This is [ArtGuide.availability][com.ibrahimutkusarican.muse.core.ai.ArtGuide] for it. */
class GuideAvailabilityHolder(initial: GuideAvailability) {
    private val _flow = MutableStateFlow(initial)
    val flow: StateFlow<GuideAvailability> = _flow.asStateFlow()

    fun set(value: GuideAvailability) {
        _flow.value = value
    }
}

interface GuideAnswerSink {
    fun send(answer: GuideAnswer)
    fun finish()
}

/** [start] begins the answer when the flow is collected, and returns what cancels it. */
fun guideAnswers(start: (GuideAnswerSink) -> (() -> Unit)): Flow<GuideAnswer> = callbackFlow {
    val cancel = start(object : GuideAnswerSink {
        override fun send(answer: GuideAnswer) {
            trySend(answer)
        }

        override fun finish() {
            close()
        }
    })
    awaitClose { cancel() }
}
