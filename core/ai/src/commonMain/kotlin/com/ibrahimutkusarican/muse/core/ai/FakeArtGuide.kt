package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Saved answers instead of a model, for tests and the demo switch in debug builds. */
class FakeArtGuide(
    initial: GuideAvailability = GuideAvailability.Ready,
    private val stepDelay: Duration = 60.milliseconds,
) : ArtGuide {

    private val _availability = MutableStateFlow(initial)
    override val availability: StateFlow<GuideAvailability> = _availability.asStateFlow()

    private val preparing = Mutex()

    /** Jumps to any state. */
    fun show(state: GuideAvailability) {
        _availability.value = state
    }

    /** The state is already the answer. */
    override suspend fun check() = Unit

    /** Plays a download, unless the model is ready or the device is unsupported. */
    override suspend fun prepare() = preparing.withLock {
        val state = availability.value
        if (state == GuideAvailability.Ready || state == GuideAvailability.Unsupported) return@withLock
        try {
            for (step in 0..DOWNLOAD_STEPS) {
                show(GuideAvailability.Downloading(step.toFloat() / DOWNLOAD_STEPS))
                delay(stepDelay)
            }
        } catch (e: CancellationException) {
            show(GuideAvailability.Downloadable)
            throw e
        }
        show(GuideAvailability.Ready)
    }

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> = flow {
        val words = savedAnswer(style).split(' ')
        for (count in 1..words.size) {
            delay(stepDelay)
            emit(GuideAnswer.Text(words.take(count).joinToString(" ")))
        }
    }

    /** Knows a few colors and moods. Every other longer word is a keyword. */
    override suspend fun interpret(query: String): SearchIntent {
        delay(stepDelay)
        val words = query.lowercase().split(Regex("\\W+"))
        val color = words.firstOrNull { it in COLORS }
        val mood = words.firstOrNull { it in MOODS }
        return SearchIntent(
            color = color,
            mood = mood,
            keywords = words.filter { it.length > 3 && it != color && it != mood },
        )
    }

    companion object {
        private const val DOWNLOAD_STEPS = 10
        private val COLORS = setOf("red", "orange", "yellow", "green", "blue", "purple", "black", "white", "gold")
        private val MOODS = setOf("calm", "happy", "sad", "dark", "quiet", "dramatic", "playful")

        /** Says nothing about the work, because nobody wrote it for that work. */
        fun savedAnswer(style: GuideStyle): String = when (style) {
            GuideStyle.Standard ->
                "This is a saved demo text, not a description of this work. On a phone with an " +
                    "on-device model, the Guide explains the work here, using only the museum's record."
            GuideStyle.Shorter ->
                "This is a saved demo text. The Guide would sum up the work here."
            GuideStyle.Deeper ->
                "This is a saved demo text, not a description of this work. On a phone with an " +
                    "on-device model, the Guide says more here about the technique, the style and the time. " +
                    "It still uses only the museum's record, and leaves out what the record does not say."
            GuideStyle.Kids ->
                "This is a demo text. Here the Guide tells you about the picture in easy words!"
        }
    }
}
