package com.ibrahimutkusarican.muse.ui.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import com.ibrahimutkusarican.muse.presentation.settings.SettingsIntent
import com.ibrahimutkusarican.muse.presentation.settings.SettingsLink
import com.ibrahimutkusarican.muse.presentation.settings.SettingsState
import com.ibrahimutkusarican.muse.ui.ScreenTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsScreenTest : ScreenTest<SettingsIntent>() {
    private val loaded = SettingsState(isLoaded = true, guide = GuideAvailability.Ready, version = "1.0")

    private fun show(state: SettingsState) = show { SettingsContent(state, { intents += it }, PaddingValues()) }

    private fun assertSent(vararg expected: SettingsIntent) = assertEquals(expected.toList(), intents.toList())

    @Test
    fun `the theme is picked in a dialog`() {
        show(loaded)
        assertShown("System · colors from the artwork")
        click("Theme")
        click("Dark")
        assertSent(SettingsIntent.SetTheme(ThemeMode.Dark))
        assertMissing("Cancel")
    }

    @Test
    fun `the cache row tells its size`() {
        show(loaded.copy(cacheSizeInBytes = 42_000_000))
        assertShown("Cached artworks", "42 MB")
    }

    @Test
    fun `the cache is cleared only after a question`() {
        show(loaded)
        click("Clear cache")
        assertShown("Clear the cache?")
        click("Cancel")
        assertSent()

        click("Clear cache")
        // The button behind the question has the same words.
        compose.onNode(hasText("Clear cache") and hasAnyAncestor(isDialog())).performClick()
        assertSent(SettingsIntent.ClearCache)
    }

    @Test
    fun `the Guide can be turned off while its model is ready`() {
        show(loaded)
        assertShown("Gemini Nano, on this phone", "Ready")
        assertMissing("Demo Guide")
        click("Guide and smart search")
        assertSent(SettingsIntent.SetGuideEnabled(false))
    }

    @Test
    fun `a phone without the model says why the Guide is off`() {
        show(loaded.copy(isGuideSupported = false, guide = GuideAvailability.Unsupported))
        assertShown("This phone can’t run the on-device model. Everything else works the same.")
        assertMissing("Model")
        find("Guide and smart search").assertIsNotEnabled()
    }

    @Test
    fun `the model tells when it will be downloaded`() {
        show(loaded.copy(guide = GuideAvailability.Downloadable))
        assertShown("Downloads when you first open the Guide")
    }

    @Test
    fun `a download shows its progress`() {
        show(loaded.copy(guide = GuideAvailability.Downloading(progress = 0.4f)))
        assertShown("Downloading, 40%")
    }

    @Test
    fun `a failed download offers another try`() {
        show(loaded.copy(guide = GuideAvailability.Failed(GuideError.DownloadFailed)))
        assertShown("The Guide couldn’t be downloaded.")
        click("Try again")
        assertSent(SettingsIntent.RetryGuide)
    }

    @Test
    fun `the demo switch is there in debug builds`() {
        show(loaded.copy(isDemoGuideVisible = true))
        click("Demo Guide")
        assertSent(SettingsIntent.SetDemoGuide(true))
    }

    @Test
    fun `the demo Guide says that its answers are saved`() {
        show(loaded.copy(isDemoGuideVisible = true, isDemoGuideOn = true))
        assertShown("Demo · saved answers")
        assertMissing("Gemini Nano, on this phone")
        click("Demo Guide")
        assertSent(SettingsIntent.SetDemoGuide(false))
    }

    @Test
    fun `the links are at the end`() {
        show(loaded)
        for (link in listOf(
            "Data from the Art Institute of Chicago API",
            "Open-source licenses",
            "Source code on GitHub",
        )) {
            find(link).performScrollTo()
            click(link)
        }
        assertSent(
            SettingsIntent.OpenLink(SettingsLink.MuseumApi),
            SettingsIntent.OpenLink(SettingsLink.Licenses),
            SettingsIntent.OpenLink(SettingsLink.SourceCode),
        )
        find("Version").performScrollTo()
        assertShown("1.0")
    }
}
