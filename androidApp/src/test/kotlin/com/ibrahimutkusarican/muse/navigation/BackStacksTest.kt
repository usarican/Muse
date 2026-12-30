package com.ibrahimutkusarican.muse.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.navigation3.runtime.NavKey
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.navigation.Tab
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class BackStacksTest {

    private val backStacks = BackStacks(
        selected = mutableStateOf(MuseTab.Discover),
        stacks = MuseTab.entries.associateWith { mutableListOf<NavKey>(Screen.Root(it)) },
    )

    private fun open(id: Long) = backStacks.apply(NavigationCommand.Open(Route.Detail(id)))

    private fun stack(tab: MuseTab) = backStacks.stacks.getValue(tab)

    @Test
    fun `a work opens on top of the open tab and hides the bar`() {
        backStacks.select(MuseTab.Search)
        open(1)

        assertEquals(
            listOf<NavKey>(Screen.Root(MuseTab.Search), Screen.Detail(1, false, MuseTab.Search)),
            stack(MuseTab.Search),
        )
        assertEquals(1, stack(MuseTab.Discover).size)
        assertFalse(backStacks.isBarVisible)

        backStacks.goBack()
        assertTrue(backStacks.isBarVisible)
        assertEquals(MuseTab.Search, backStacks.tab)
    }

    @Test
    fun `a second tap does not open the work twice`() {
        open(1)
        open(1)

        assertEquals(2, stack(MuseTab.Discover).size)
    }

    @Test
    fun `the same work in two tabs is two screens`() {
        open(1)
        backStacks.select(MuseTab.Favorites)
        open(1)

        assertNotEquals(stack(MuseTab.Discover).last(), stack(MuseTab.Favorites).last())
    }

    @Test
    fun `a tab stays as it was`() {
        backStacks.select(MuseTab.Search)
        open(1)
        backStacks.select(MuseTab.Settings)
        backStacks.select(MuseTab.Search)

        assertEquals(2, stack(MuseTab.Search).size)
    }

    @Test
    fun `selecting the open tab again goes to its first screen`() {
        open(1)
        backStacks.select(MuseTab.Discover)

        assertEquals(listOf<NavKey>(Screen.Root(MuseTab.Discover)), stack(MuseTab.Discover))
    }

    @Test
    fun `Back from the first screen of a tab goes to Discover`() {
        backStacks.select(MuseTab.Settings)
        assertEquals(listOf(MuseTab.Discover, MuseTab.Settings), backStacks.tabsInUse)

        backStacks.goBack()

        assertEquals(MuseTab.Discover, backStacks.tab)
        assertEquals(listOf(MuseTab.Discover), backStacks.tabsInUse)
    }

    @Test
    fun `a ViewModel can go back and change the tab`() {
        backStacks.select(MuseTab.Favorites)
        open(1)

        backStacks.apply(NavigationCommand.Back)
        assertEquals(1, stack(MuseTab.Favorites).size)

        backStacks.apply(NavigationCommand.Select(Tab.Discover))
        assertEquals(MuseTab.Discover, backStacks.tab)
    }
}
