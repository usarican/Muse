package com.ibrahimutkusarican.muse.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.ibrahimutkusarican.muse.theme.MuseTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Draws one state of a screen and collects what the screen sends. There is no ViewModel behind it. */
@RunWith(RobolectricTestRunner::class)
abstract class ScreenTest<Intent> {
    @get:Rule
    val compose = createComposeRule()

    protected val intents = mutableListOf<Intent>()

    protected fun show(content: @Composable () -> Unit) = compose.setContent { MuseTheme { content() } }

    /** Finds it by its text or by what a screen reader says. */
    protected fun find(text: String): SemanticsNodeInteraction =
        compose.onAllNodes(hasText(text) or hasContentDescription(text)).onFirst()

    protected fun assertShown(vararg texts: String) = texts.forEach { find(it).assertIsDisplayed() }

    protected fun assertMissing(vararg texts: String) = texts.forEach { find(it).assertDoesNotExist() }

    protected fun click(text: String) {
        find(text).performClick()
    }
}
