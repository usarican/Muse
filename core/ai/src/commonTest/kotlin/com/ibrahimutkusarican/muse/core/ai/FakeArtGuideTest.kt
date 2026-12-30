package com.ibrahimutkusarican.muse.core.ai

import app.cash.turbine.test
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FakeArtGuideTest {

    @Test
    fun `every style streams its saved text`() = runTest {
        GuideStyle.entries.forEach { style ->
            val answers = CheckedArtGuide(FakeArtGuide()).explain(ArtworkRecord("Water Lilies"), style).toList()

            assertTrue(answers.size > 5)
            assertEquals(GuideAnswer.Text(FakeArtGuide.savedAnswer(style)), answers.last())
        }
    }

    @Test
    fun `it goes through every state`() = runTest {
        val guide = FakeArtGuide(GuideAvailability.Unsupported)

        guide.availability.test {
            assertEquals(GuideAvailability.Unsupported, awaitItem())

            guide.show(GuideAvailability.Failed(GuideError.DownloadFailed))
            assertIs<GuideAvailability.Failed>(awaitItem())

            guide.show(GuideAvailability.Downloadable)
            assertEquals(GuideAvailability.Downloadable, awaitItem())

            launch { guide.prepare() }
            repeat(11) { step -> assertEquals(GuideAvailability.Downloading(step / 10f), awaitItem()) }
            assertEquals(GuideAvailability.Ready, awaitItem())
        }
    }

    @Test
    fun `prepare changes nothing on an unsupported device`() = runTest {
        val guide = FakeArtGuide(GuideAvailability.Unsupported)

        guide.prepare()

        assertEquals(GuideAvailability.Unsupported, guide.availability.value)
    }

    @Test
    fun `a cancelled download can start again`() = runTest {
        val guide = FakeArtGuide(GuideAvailability.Downloadable)
        val first = launch { guide.prepare() }
        testScheduler.advanceTimeBy(100)
        assertIs<GuideAvailability.Downloading>(guide.availability.value)

        first.cancelAndJoin()
        assertEquals(GuideAvailability.Downloadable, guide.availability.value)

        guide.prepare()
        assertEquals(GuideAvailability.Ready, guide.availability.value)
    }

    @Test
    fun `a sentence becomes an intent`() = runTest {
        assertEquals(
            SearchIntent(color = "blue", mood = "calm", keywords = listOf("paintings", "water")),
            FakeArtGuide().interpret("Calm blue paintings of water"),
        )
    }
}
