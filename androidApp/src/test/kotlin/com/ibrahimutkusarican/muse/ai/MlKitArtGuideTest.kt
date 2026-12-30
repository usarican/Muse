package com.ibrahimutkusarican.muse.ai

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.common.GenAiException.ErrorCode
import com.ibrahimutkusarican.muse.core.ai.CheckedArtGuide
import com.ibrahimutkusarican.muse.core.ai.GuideAnswer
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Downloadable
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Downloading
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Failed
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Ready
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Unsupported
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.ai.GuidePrompt
import com.ibrahimutkusarican.muse.core.ai.GuidePrompts
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.SearchIntent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class MlKitArtGuideTest {

    private val record = ArtworkRecord("Water Lilies")
    private val downloadFailed = Failed(GuideError.DownloadFailed)

    private fun error(code: Int) = GenAiException("test", null, code)

    /** Every state [prepare] goes through, starting with the one before it. */
    private fun statesDuringPrepare(model: NanoModel): List<GuideAvailability> {
        val states = mutableListOf<GuideAvailability>()
        runTest {
            val guide = MlKitArtGuide(model)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                guide.availability.collect { states += it }
            }
            guide.prepare()
        }
        return states
    }

    @Test
    fun `an available model is ready`() {
        assertEquals(listOf(Unsupported, Ready), statesDuringPrepare(FakeNanoModel()))
    }

    @Test
    fun `an unavailable model is unsupported`() {
        assertEquals(
            listOf<GuideAvailability>(Unsupported),
            statesDuringPrepare(FakeNanoModel({ FeatureStatus.UNAVAILABLE })),
        )
    }

    @Test
    fun `a device without AICore is unsupported and does not crash`() {
        listOf(
            ErrorCode.AICORE_INCOMPATIBLE,
            ErrorCode.FEATURE_NOT_FOUND,
            ErrorCode.NEEDS_SYSTEM_UPDATE,
            ErrorCode.NOT_AVAILABLE,
            ErrorCode.NOT_SUPPORTED,
        ).forEach { code ->
            assertEquals(Unsupported, statesDuringPrepare(FakeNanoModel({ throw error(code) })).last(), "for: $code")
        }
    }

    @Test
    fun `a status check that breaks can be tried again`() = runTest {
        var broken = true
        val guide = MlKitArtGuide(
            FakeNanoModel({ if (broken) throw error(ErrorCode.UNKNOWN) else FeatureStatus.AVAILABLE }),
        )

        guide.prepare()
        assertEquals(Failed(GuideError.Unknown), guide.availability.value)

        broken = false
        guide.prepare()
        assertEquals(Ready, guide.availability.value)
    }

    @Test
    fun `a download reports its progress and ends ready`() {
        listOf(FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING).forEach { status ->
            val model = FakeNanoModel(
                status = { status },
                download = flowOf(
                    DownloadStatus.DownloadStarted(200),
                    DownloadStatus.DownloadProgress(50),
                    DownloadStatus.DownloadProgress(300),
                    DownloadStatus.DownloadCompleted,
                ),
            )

            assertEquals(
                listOf(Unsupported, Downloading(0f), Downloading(0.25f), Downloading(1f), Ready),
                statesDuringPrepare(model),
            )
        }
    }

    @Test
    fun `a check finds the state and never downloads`() = runTest {
        var downloads = 0
        mapOf(
            FeatureStatus.AVAILABLE to Ready,
            FeatureStatus.DOWNLOADABLE to Downloadable,
            FeatureStatus.DOWNLOADING to Downloadable,
            FeatureStatus.UNAVAILABLE to Unsupported,
        ).forEach { (status, expected) ->
            val guide = MlKitArtGuide(FakeNanoModel({ status }, flow { downloads++ }))

            guide.check()

            assertEquals(expected, guide.availability.value, "for: $status")
        }
        assertEquals(0, downloads)
    }

    @Test
    fun `a check keeps a failed download, so only the user starts another`() = runTest {
        var status = FeatureStatus.DOWNLOADABLE
        val guide = MlKitArtGuide(FakeNanoModel({ status }, emptyFlow()))
        guide.prepare()

        guide.check()
        assertEquals(downloadFailed, guide.availability.value)

        status = FeatureStatus.AVAILABLE
        guide.check()
        assertEquals(Ready, guide.availability.value)
    }

    @Test
    fun `a download nobody waits for is downloadable again`() = runTest {
        val guide = MlKitArtGuide(
            FakeNanoModel({ FeatureStatus.DOWNLOADABLE }, flow { awaitCancellation() }),
        )
        val download = launch { guide.prepare() }
        runCurrent()
        assertEquals(Downloading(0f), guide.availability.value)

        download.cancel()
        runCurrent()

        assertEquals(Downloadable, guide.availability.value)
    }

    @Test
    fun `progress without a known size stays at zero`() {
        val model = FakeNanoModel(
            status = { FeatureStatus.DOWNLOADING },
            download = flowOf(DownloadStatus.DownloadProgress(50), DownloadStatus.DownloadCompleted),
        )

        assertEquals(listOf(Unsupported, Downloading(0f), Ready), statesDuringPrepare(model))
    }

    @Test
    fun `a download that fails, throws or just ends is a failure`() {
        listOf(
            flowOf(DownloadStatus.DownloadFailed(error(ErrorCode.NOT_ENOUGH_DISK_SPACE))),
            flow { throw error(ErrorCode.UNKNOWN) },
            emptyFlow(),
        ).forEach { download ->
            val model = FakeNanoModel({ FeatureStatus.DOWNLOADABLE }, download)

            assertEquals(downloadFailed, statesDuringPrepare(model).last())
        }
    }

    @Test
    fun `a second caller carries on when the first is cancelled during a download`() = runTest {
        var downloads = 0
        val model = FakeNanoModel(
            status = { FeatureStatus.DOWNLOADABLE },
            download = flow {
                if (++downloads == 1) awaitCancellation()
                emit(DownloadStatus.DownloadCompleted)
            },
        )
        val guide = MlKitArtGuide(model)
        val first = launch { guide.prepare() }
        val second = launch { guide.prepare() }
        runCurrent()
        assertEquals(1, downloads)
        assertEquals(Downloading(0f), guide.availability.value)

        first.cancel()
        second.join()

        assertEquals(2, downloads)
        assertEquals(Ready, guide.availability.value)
    }

    @Test
    fun `the pieces are joined into the answer so far`() = runTest {
        val model = FakeNanoModel(pieces = flowOf("A", " pond", "."))

        assertEquals(
            listOf("A", "A pond", "A pond.").map { GuideAnswer.Text(it) },
            MlKitArtGuide(model).explain(record, GuideStyle.Kids).toList(),
        )
        assertEquals(listOf(GuidePrompts.explain(record, GuideStyle.Kids)), model.prompts)
    }

    @Test
    fun `a policy refusal is blocked and keeps the text before it`() = runTest {
        listOf(
            ErrorCode.REQUEST_PROCESSING_ERROR,
            ErrorCode.RESPONSE_GENERATION_ERROR,
            ErrorCode.RESPONSE_PROCESSING_ERROR,
        ).forEach { code ->
            val model = FakeNanoModel(pieces = flow { emit("A pond"); throw error(code) })

            assertEquals(
                listOf(GuideAnswer.Text("A pond"), GuideAnswer.Failed(GuideError.Blocked)),
                MlKitArtGuide(model).explain(record, GuideStyle.Standard).toList(),
            )
        }
    }

    @Test
    fun `a used up quota has its own reason and keeps the text before it`() = runTest {
        listOf(ErrorCode.BUSY, ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED).forEach { code ->
            val answering = FakeNanoModel(pieces = flow { emit("A pond"); throw error(code) })

            assertEquals(
                listOf(GuideAnswer.Text("A pond"), GuideAnswer.Failed(GuideError.QuotaExceeded)),
                MlKitArtGuide(answering).explain(record, GuideStyle.Standard).toList(),
            )
            assertEquals(
                Failed(GuideError.QuotaExceeded),
                statesDuringPrepare(FakeNanoModel({ throw error(code) })).last(),
            )
        }
    }

    @Test
    fun `any other model error is unknown once checked`() = runTest {
        val guide =
            CheckedArtGuide(
                MlKitArtGuide(FakeNanoModel(pieces = flow { throw error(ErrorCode.BACKGROUND_USE_BLOCKED) })),
            )
        guide.prepare()

        assertEquals(
            listOf(GuideAnswer.Failed(GuideError.Unknown)),
            guide.explain(record, GuideStyle.Standard).toList(),
        )
    }

    @Test
    fun `a JSON answer becomes a search intent`() = runTest {
        val model = FakeNanoModel(answer = { """{"color":"blue","subject":"water"}""" })

        assertEquals(SearchIntent(color = "blue", subject = "water"), MlKitArtGuide(model).interpret("blue water"))
        assertEquals(listOf(GuidePrompts.interpret("blue water")), model.prompts)
    }

    @Test
    fun `broken JSON or a model error falls back to keywords`() = runTest {
        listOf<() -> String>(
            { "{\"color\":" },
            { "" },
            { throw error(ErrorCode.BUSY) },
        ).forEach { answer ->
            val guide = CheckedArtGuide(MlKitArtGuide(FakeNanoModel(answer = answer)))
            guide.prepare()

            assertEquals(Ready, guide.availability.value)
            assertNull(guide.interpret("blue water"))
        }
    }
}

private class FakeNanoModel(
    private val status: () -> Int = { FeatureStatus.AVAILABLE },
    private val download: Flow<DownloadStatus> = emptyFlow(),
    private val pieces: Flow<String> = emptyFlow(),
    private val answer: () -> String = { "" },
) : NanoModel {
    val prompts = mutableListOf<GuidePrompt>()

    override suspend fun status() = status.invoke()

    override fun download() = download

    override fun stream(prompt: GuidePrompt): Flow<String> {
        prompts += prompt
        return pieces
    }

    override suspend fun answer(prompt: GuidePrompt): String {
        prompts += prompt
        return answer.invoke()
    }
}
