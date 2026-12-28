package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transformWhile
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val MAX_VALUE_LENGTH = 40
private const val MAX_KEYWORDS = 5

private val lenientJson = Json { ignoreUnknownKeys = true }

/** Reads a model's text answer. Null if there is no valid JSON object in it. */
fun parseSearchIntent(answer: String): SearchIntent? {
    // Small models like to wrap JSON in a code block or a sentence.
    val start = answer.indexOf('{')
    val end = answer.lastIndexOf('}')
    if (start == -1 || end < start) return null
    return try {
        lenientJson.decodeFromString<SearchIntentJson>(answer.substring(start, end + 1)).toIntent()
    } catch (_: SerializationException) {
        null
    }
}

@Serializable
private class SearchIntentJson(
    val color: String? = null,
    val mood: String? = null,
    val subject: String? = null,
    val period: String? = null,
    val keywords: List<String>? = null,
) {
    fun toIntent() = SearchIntent(color, mood, subject, period, keywords.orEmpty())
}

/** Drops values that cannot be a chip. Null if nothing is left. */
internal fun SearchIntent.checked(): SearchIntent? = SearchIntent(
    color = color.asChipValue(),
    mood = mood.asChipValue(),
    subject = subject.asChipValue(),
    period = period.asChipValue(),
    keywords = keywords.mapNotNull { it.asChipValue() }.distinct().take(MAX_KEYWORDS),
).takeIf { it != SearchIntent() }

private fun String?.asChipValue(): String? = this?.trim()?.takeUnless {
    it.isEmpty() || it.length > MAX_VALUE_LENGTH || it.lowercase() in setOf("null", "none")
}

/** Skips blank text, stops an answer that is too long, and turns "no answer" and exceptions into a failure. */
internal fun Flow<GuideAnswer>.checked(maxLength: Int): Flow<GuideAnswer> = flow {
    var last: GuideAnswer? = null
    transformWhile { answer ->
        when (answer) {
            is GuideAnswer.Failed -> {
                emit(answer)
                false
            }
            is GuideAnswer.Text -> {
                val text = answer.text.trim()
                if (text.isNotEmpty()) emit(GuideAnswer.Text(text.cutTo(maxLength)))
                text.length <= maxLength
            }
        }
    }.catch { error ->
        if (error !is Exception) throw error
        emit(GuideAnswer.Failed(GuideError.Unknown))
    }.collect { answer ->
        last = answer
        emit(answer)
    }
    if (last == null) emit(GuideAnswer.Failed(GuideError.EmptyAnswer))
}

/** Cuts after the last full sentence that fits. Without one, cuts at a word. */
internal fun String.cutTo(maxLength: Int): String {
    if (length <= maxLength) return this
    val sentenceEnd = Regex("[.!?](?=\\s)").findAll(this).lastOrNull { it.range.last < maxLength }
    if (sentenceEnd != null) return substring(0, sentenceEnd.range.last + 1)
    return take(maxLength - 1).substringBeforeLast(' ').trimEnd() + "…"
}

// Two to three times what the prompt asks for: only an answer that runs away is cut.
internal val GuideStyle.maxLength: Int
    get() = when (this) {
        GuideStyle.Standard -> 1_500
        GuideStyle.Shorter -> 600
        GuideStyle.Deeper -> 3_000
        GuideStyle.Kids -> 1_000
    }
