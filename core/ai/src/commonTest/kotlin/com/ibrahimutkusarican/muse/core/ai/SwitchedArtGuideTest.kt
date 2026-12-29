package com.ibrahimutkusarican.muse.core.ai

import com.ibrahimutkusarican.muse.core.domain.ArtworkRecord
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.DomainResult
import com.ibrahimutkusarican.muse.core.domain.FavoriteSort
import com.ibrahimutkusarican.muse.core.domain.Settings
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SwitchedArtGuideTest {

    private val settings = FakeSettings()
    private val device = FakeArtGuide(GuideAvailability.Failed(GuideError.DownloadFailed))
    private val demo = FakeArtGuide(GuideAvailability.Ready)

    private fun TestScope.guide(demo: ArtGuide? = this@SwitchedArtGuideTest.demo) =
        SwitchedArtGuide(device, demo, settings, backgroundScope).also { runCurrent() }

    @Test
    fun `turned on it is the guide of the device`() = runTest {
        val guide = guide()
        assertEquals(device.availability.value, guide.availability.value)
        assertFalse(guide.isDemo.value)

        guide.prepare()
        runCurrent()

        assertEquals(GuideAvailability.Ready, guide.availability.value)
    }

    @Test
    fun `turned off it is unsupported and leaves the model alone`() = runTest {
        settings.setGuideEnabled(false)
        val before = device.availability.value
        val guide = guide()

        guide.prepare()

        assertEquals(before, device.availability.value)
        assertEquals(GuideAvailability.Unsupported, guide.availability.value)
        assertNull(guide.interpret("blue water"))
        assertEquals(
            listOf<GuideAnswer>(GuideAnswer.Failed(GuideError.NotReady)),
            guide.explain(ArtworkRecord("Water Lilies"), GuideStyle.Standard).toList(),
        )
    }

    @Test
    fun `the demo takes over only where there is one`() = runTest {
        settings.setDemoGuideOn(true)

        val debug = guide()
        assertEquals(GuideAvailability.Ready, debug.availability.value)
        assertTrue(debug.isDemo.value)
        assertNotNull(debug.interpret("blue water"))

        val release = guide(demo = null)
        assertEquals(device.availability.value, release.availability.value)
        assertFalse(release.isDemo.value)
    }
}

private class FakeSettings : SettingsRepository {
    override val settings = MutableStateFlow(Settings())

    private fun save(change: (Settings) -> Settings): DomainResult<Unit, DataError.Local> {
        settings.update(change)
        return DomainResult.Success(Unit)
    }

    override suspend fun setThemeMode(mode: ThemeMode) = save { it.copy(themeMode = mode) }
    override suspend fun setGuideEnabled(enabled: Boolean) = save { it.copy(isGuideEnabled = enabled) }
    override suspend fun setDemoGuideOn(on: Boolean) = save { it.copy(isDemoGuideOn = on) }
    override suspend fun setFavoriteSort(sort: FavoriteSort) = save { it.copy(favoriteSort = sort) }
}
