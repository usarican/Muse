package com.ibrahimutkusarican.muse.core.ai

import app.cash.turbine.test
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer.Failed
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer.Text
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CheckedArtGuideTest {

    private val record = ArtworkRecord("Water Lilies")

    private suspend fun answers(vararg raw: GuideAnswer) = answers(flowOf(*raw))

    private suspend fun answers(raw: Flow<GuideAnswer>) =
        CheckedArtGuide(StubArtGuide(answers = raw)).explain(record, GuideStyle.Shorter).toList()

    @Test
    fun `a good answer passes through`() = runTest {
        assertEquals(listOf(Text("A"), Text("A pond.")), answers(Text("A"), Text("A pond.")))
    }

    @Test
    fun `an empty answer is a failure`() = runTest {
        assertEquals(listOf(Failed(GuideError.EmptyAnswer)), answers())
        assertEquals(listOf(Failed(GuideError.EmptyAnswer)), answers(Text(""), Text(" \n")))
    }

    @Test
    fun `an exception becomes a failure and keeps the text before it`() = runTest {
        val broken = flow {
            emit(Text("A pond."))
            error("model crashed")
        }

        assertEquals(listOf(Text("A pond."), Failed(GuideError.Unknown)), answers(broken))
    }

    @Test
    fun `a failure ends the answer`() = runTest {
        assertEquals(listOf(Failed(GuideError.Blocked)), answers(Failed(GuideError.Blocked), Text("late")))
    }

    @Test
    fun `an answer that runs away is cut after a sentence and the model is stopped`() = runTest {
        var stopped = false
        val endless = flow {
            var text = "A pond."
            try {
                while (true) {
                    text += " It has lilies."
                    emit(Text(text))
                }
            } finally {
                stopped = true
            }
        }

        val last = answers(endless).last() as Text

        assertTrue(last.text.length <= GuideStyle.Shorter.maxLength)
        assertTrue(last.text.endsWith("lilies."))
        assertTrue(stopped)
    }

    @Test
    fun `a long answer without a sentence end is cut at a word`() {
        assertEquals("one two…", "one two three".cutTo(10))
    }

    @Test
    fun `cancelling the stream stops the model and sends no failure`() = runTest {
        val stopped = CompletableDeferred<Unit>()
        val slow = flow {
            emit(Text("A pond"))
            try {
                awaitCancellation()
            } finally {
                stopped.complete(Unit)
            }
        }

        CheckedArtGuide(StubArtGuide(answers = slow)).explain(record, GuideStyle.Standard).test {
            assertEquals(Text("A pond"), awaitItem())
            cancel()
            ensureAllEventsConsumed()
        }

        assertTrue(stopped.isCompleted)
    }

    @Test
    fun `a model that is not ready is not asked`() = runTest {
        listOf(
            GuideAvailability.Unsupported,
            GuideAvailability.Downloadable,
            GuideAvailability.Downloading(0.5f),
            GuideAvailability.Failed(GuideError.DownloadFailed),
        ).forEach { state ->
            val platform = StubArtGuide(state)
            val guide = CheckedArtGuide(platform)

            assertEquals(listOf(Failed(GuideError.NotReady)), guide.explain(record, GuideStyle.Standard).toList())
            assertNull(guide.interpret("blue"))
            assertEquals(0, platform.calls, "for: $state")
        }
    }

    @Test
    fun `a good intent is cleaned up`() = runTest {
        val raw = SearchIntent(
            color = " blue ",
            mood = "None",
            subject = "",
            period = "x".repeat(200),
            keywords = listOf("boat", "boat", "null", "a", "b", "c", "d", "e"),
        )

        assertEquals(
            SearchIntent(color = "blue", keywords = listOf("boat", "a", "b", "c", "d")),
            CheckedArtGuide(StubArtGuide(intent = { raw })).interpret("blue boats"),
        )
    }

    @Test
    fun `no usable intent means keywords`() = runTest {
        val raws = listOf<suspend () -> SearchIntent?>(
            { null },
            { SearchIntent() },
            { SearchIntent(color = "null", keywords = listOf(" ")) },
            { error("model crashed") },
            { withTimeout(1_000) { awaitCancellation() } },
        )

        raws.forEach { assertNull(CheckedArtGuide(StubArtGuide(intent = it)).interpret("blue")) }
    }

    @Test
    fun `a blank query is not sent to the model`() = runTest {
        val platform = StubArtGuide(intent = { SearchIntent(color = "blue") })

        assertNull(CheckedArtGuide(platform).interpret("  "))
        assertEquals(0, platform.calls)
    }

    @Test
    fun `cancelling a search is not swallowed`() = runTest {
        val guide = CheckedArtGuide(StubArtGuide(intent = { awaitCancellation() }))
        var returned = false
        val search = async {
            guide.interpret("blue")
            returned = true
        }
        yield() // lets the search start

        search.cancel()
        search.join()

        assertTrue(search.isCancelled)
        assertEquals(false, returned)
    }
}

/** Answers with exactly what a test gives it, unlike [FakeArtGuide]. */
private class StubArtGuide(
    state: GuideAvailability = GuideAvailability.Ready,
    private val answers: Flow<GuideAnswer> = flowOf(),
    private val intent: suspend () -> SearchIntent? = { null },
) : ArtGuide {
    var calls = 0
        private set

    override val availability = MutableStateFlow(state)

    override suspend fun check() = Unit
    override suspend fun prepare() = Unit

    override fun explain(record: ArtworkRecord, style: GuideStyle): Flow<GuideAnswer> {
        calls++
        return answers
    }

    override suspend fun interpret(query: String): SearchIntent? {
        calls++
        return intent()
    }
}
