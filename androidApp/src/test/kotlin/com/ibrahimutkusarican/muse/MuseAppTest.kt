package com.ibrahimutkusarican.muse

import android.provider.Settings
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The ways through the app that matter most, from the first screen to the database and back. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class MuseAppTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val museum get() = (compose.activity.application as TestApplication).museum

    @Test
    fun `a work from Discover becomes a favorite and is in Favorites`() {
        openWork()
        see(hasContentDescription("Favorite, Work 2")).performClick()
        see(hasContentDescription("Favorite, Work 2") and isOn())
        click(hasContentDescription("Back"))

        openTab("Favorites")
        see(hasText("Saved works open without a connection"))
        see(hasText("Work 2", substring = true)).performClick()
        see(hasContentDescription("Favorite, Work 2") and isOn())
    }

    /** It crashed while two NavDisplays showed the same screens for a moment. */
    @Test
    fun `an open work stays when the phone's animation setting changes`() {
        openWork()
        for (scale in listOf(0f, 1f, 0f)) {
            setAnimations(scale)
            see(hasContentDescription("Favorite, Work 2")).assertIsDisplayed()
        }
        click(hasContentDescription("Back"))
        see(hasText("Keep exploring"))
    }

    @Test
    fun `a search finds works and opens one`() {
        openTab("Search")
        see(hasSetTextAction()).performTextInput("work 3")
        compose.onNode(hasSetTextAction()).performImeAction()

        see(hasText("Results"))
        click(hasText("Work 3", substring = true) and hasRole(Role.Button))
        see(hasContentDescription("Favorite, Work 3"))
    }

    private fun openWork() {
        see(hasText("Keep exploring"))
        click(hasText("Work 2", substring = true) and hasRole(Role.Button))
        see(hasContentDescription("Back"))
        see(hasContentDescription("Favorite, Work 2"))
    }

    private fun openTab(name: String) = click(hasText(name) and hasRole(Role.Tab))

    private fun click(matcher: SemanticsMatcher) {
        see(matcher).performClick()
    }

    /** Room and paging work on their own threads, so everything is waited for. */
    private fun see(matcher: SemanticsMatcher) = run {
        try {
            compose.waitUntil(TIMEOUT) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            throw AssertionError("Not on the screen: ${matcher.description}\n" + compose.onRoot().printToString(), e)
        }
        compose.onAllNodes(matcher).onFirst()
    }

    private fun hasRole(role: Role) = SemanticsMatcher.expectValue(SemanticsProperties.Role, role)

    private fun setAnimations(scale: Float) {
        val resolver = compose.activity.contentResolver
        Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, scale)
        resolver.notifyChange(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), null)
        compose.waitForIdle()
    }

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
