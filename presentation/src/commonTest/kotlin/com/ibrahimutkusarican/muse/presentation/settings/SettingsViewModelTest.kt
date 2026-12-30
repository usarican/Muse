package com.ibrahimutkusarican.muse.presentation.settings

import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.domain.AppInfo
import com.ibrahimutkusarican.muse.core.domain.DataError
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.ViewModelTestScope
import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest {

    private fun ViewModelTestScope.open(isDebug: Boolean = true) =
        open(SettingsViewModel(settings, artworks, guide, messageCenter, AppInfo("1.0", isDebug)))

    private fun ViewModelTestScope.send(viewModel: SettingsViewModel, intent: SettingsIntent) {
        viewModel.onIntent(intent)
        settle()
    }

    @Test
    fun `the state says when the saved theme is known`() = viewModelTest {
        settings.setThemeMode(ThemeMode.Dark)
        val viewModel = SettingsViewModel(settings, artworks, guide, messageCenter, AppInfo("1.0", isDebug = true))
        assertFalse(viewModel.state.value.isLoaded)

        open(viewModel)

        assertTrue(viewModel.state.value.isLoaded)
        assertEquals(ThemeMode.Dark, viewModel.state.value.themeMode)
    }

    @Test
    fun `a new theme is saved`() = viewModelTest {
        val viewModel = open()
        assertEquals(ThemeMode.System, viewModel.state.value.themeMode)

        send(viewModel, SettingsIntent.SetTheme(ThemeMode.Dark))

        assertEquals(ThemeMode.Dark, viewModel.state.value.themeMode)
        assertEquals(ThemeMode.Dark, settings.settings.value.themeMode)
    }

    @Test
    fun `a setting that cannot be saved stays and says so`() = viewModelTest {
        settings.writeError = DataError.Local.Unknown
        val viewModel = open()

        send(viewModel, SettingsIntent.SetTheme(ThemeMode.Dark))

        assertEquals(ThemeMode.System, viewModel.state.value.themeMode)
        assertEquals(listOf<UiText>(UiText.StorageFailed), texts)
    }

    @Test
    fun `the Guide can be turned off and on again`() = viewModelTest {
        val viewModel = open()
        assertEquals(GuideAvailability.Ready, viewModel.state.value.guide)

        send(viewModel, SettingsIntent.SetGuideEnabled(false))
        assertFalse(viewModel.state.value.isGuideEnabled)
        assertEquals(GuideAvailability.Unsupported, viewModel.state.value.guide)
        // Off is not the same as unsupported: the switch has to stay usable, also after a restart.
        assertTrue(viewModel.state.value.isGuideSupported)
        assertTrue(open().state.value.isGuideSupported)

        val calls = model.checkCalls
        send(viewModel, SettingsIntent.SetGuideEnabled(true))
        assertEquals(GuideAvailability.Ready, viewModel.state.value.guide)
        assertEquals(calls + 1, model.checkCalls)
    }

    @Test
    fun `an unsupported device disables the switch`() = viewModelTest {
        model.afterPrepare = GuideAvailability.Unsupported

        assertFalse(open().state.value.isGuideSupported)
    }

    @Test
    fun `only Try again downloads the model`() = viewModelTest {
        model.afterCheck = GuideAvailability.Downloadable
        val viewModel = open()
        send(viewModel, SettingsIntent.SetGuideEnabled(false))
        send(viewModel, SettingsIntent.SetGuideEnabled(true))
        assertEquals(GuideAvailability.Downloadable, viewModel.state.value.guide)
        assertTrue(viewModel.state.value.isGuideSupported)
        assertEquals(0, model.prepareCalls)

        send(viewModel, SettingsIntent.RetryGuide)
        assertEquals(1, model.prepareCalls)
        assertEquals(GuideAvailability.Ready, viewModel.state.value.guide)
    }

    @Test
    fun `clearing the cache updates the size and says so`() = viewModelTest {
        artworks.cacheSize.value = 42_000
        val viewModel = open()
        assertEquals(42_000, viewModel.state.value.cacheSizeInBytes)

        send(viewModel, SettingsIntent.ClearCache)

        assertEquals(0, viewModel.state.value.cacheSizeInBytes)
        assertEquals(listOf<UiText>(UiText.CacheCleared), texts)
    }

    @Test
    fun `the cache is measured again when the screen comes up`() = viewModelTest {
        artworks.readError.value = DataError.Local.Unknown
        val viewModel = open()
        assertNull(viewModel.state.value.cacheSizeInBytes)

        artworks.readError.value = null
        artworks.cacheSize.value = 42_000
        send(viewModel, SettingsIntent.RefreshCacheSize)

        assertEquals(42_000, viewModel.state.value.cacheSizeInBytes)
    }

    @Test
    fun `a cache that cannot be cleared says why`() = viewModelTest {
        artworks.cacheSize.value = 42_000
        artworks.clearError = DataError.Local.DiskFull
        val viewModel = open()

        send(viewModel, SettingsIntent.ClearCache)

        assertEquals(42_000, viewModel.state.value.cacheSizeInBytes)
        assertEquals(listOf<UiText>(UiText.DiskFull), texts)
    }

    @Test
    fun `the demo switch works in debug builds only`() = viewModelTest {
        val release = open(isDebug = false)
        send(release, SettingsIntent.SetDemoGuide(true))
        assertFalse(release.state.value.isDemoGuideVisible)
        assertFalse(settings.settings.value.isDemoGuideOn)

        val debug = open()
        assertTrue(debug.state.value.isDemoGuideVisible)
        send(debug, SettingsIntent.SetDemoGuide(true))
        assertTrue(debug.state.value.isDemoGuideOn)
        assertEquals(1, demo.checkCalls)
    }

    @Test
    fun `links are effects`() = viewModelTest {
        val viewModel = open()
        val effects = collected(viewModel.effects)

        SettingsLink.entries.forEach { send(viewModel, SettingsIntent.OpenLink(it)) }

        assertIs<SettingsEffect.OpenUrl>(effects[0])
        assertEquals(SettingsEffect.ShowLicenses, effects[1])
        assertEquals(SettingsEffect.OpenUrl("https://github.com/usarican/Muse"), effects[2])
    }
}
