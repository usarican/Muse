package com.ibrahimutkusarican.muse.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class NavigatorTest {

    private val navigator = Navigator(
        selected = mutableStateOf(MuseTab.Discover),
        stacks = MuseTab.entries.associateWith { mutableListOf<NavKey>(Route.Root(it)) },
    )

    private fun stack(tab: MuseTab) = navigator.stacks.getValue(tab)

    @Test
    fun `a work opens on top of the open tab and hides the bar`() {
        navigator.select(MuseTab.Search)
        navigator.openDetail(1)

        assertEquals(
            listOf<NavKey>(Route.Root(MuseTab.Search), Route.Detail(1, false, MuseTab.Search)),
            stack(MuseTab.Search),
        )
        assertEquals(1, stack(MuseTab.Discover).size)
        assertFalse(navigator.isBarVisible)

        navigator.goBack()
        assertTrue(navigator.isBarVisible)
        assertEquals(MuseTab.Search, navigator.tab)
    }

    @Test
    fun `a second tap does not open the work twice`() {
        navigator.openDetail(1)
        navigator.openDetail(1)

        assertEquals(2, stack(MuseTab.Discover).size)
    }

    @Test
    fun `the same work in two tabs is two routes`() {
        navigator.openDetail(1)
        navigator.select(MuseTab.Favorites)
        navigator.openDetail(1)

        assertNotEquals(stack(MuseTab.Discover).last(), stack(MuseTab.Favorites).last())
    }

    @Test
    fun `a tab stays as it was`() {
        navigator.select(MuseTab.Search)
        navigator.openDetail(1)
        navigator.select(MuseTab.Settings)
        navigator.select(MuseTab.Search)

        assertEquals(2, stack(MuseTab.Search).size)
    }

    @Test
    fun `selecting the open tab again goes to its first screen`() {
        navigator.openDetail(1)
        navigator.select(MuseTab.Discover)

        assertEquals(listOf<NavKey>(Route.Root(MuseTab.Discover)), stack(MuseTab.Discover))
    }

    @Test
    fun `Back from the first screen of a tab goes to Discover`() {
        navigator.select(MuseTab.Settings)
        assertEquals(listOf(MuseTab.Discover, MuseTab.Settings), navigator.tabsInUse)

        navigator.goBack()

        assertEquals(MuseTab.Discover, navigator.tab)
        assertEquals(listOf(MuseTab.Discover), navigator.tabsInUse)
    }
}
