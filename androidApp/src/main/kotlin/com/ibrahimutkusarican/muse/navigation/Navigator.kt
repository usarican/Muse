package com.ibrahimutkusarican.muse.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.ibrahimutkusarican.muse.ui.component.MuseTab

/**
 * Where the app is: one back stack per tab, so a tab is as it was when the user comes back to it.
 * Back from the first screen of a tab goes to Discover, and from there out of the app.
 */
class Navigator(selected: MutableState<MuseTab>, val stacks: Map<MuseTab, MutableList<NavKey>>) {

    var tab: MuseTab by selected
        private set

    /** The bar is only on the first screen of a tab. */
    val isBarVisible: Boolean
        get() = stacks.getValue(tab).size == 1

    /** Discover stays below the other tabs: that is where Back goes. */
    val tabsInUse: List<MuseTab>
        get() = listOf(MuseTab.Discover, tab).distinct()

    /** Selecting the open tab again goes back to its first screen. */
    fun select(tab: MuseTab) {
        if (tab == this.tab) stacks.getValue(tab).run { while (size > 1) removeAt(lastIndex) }
        this.tab = tab
    }

    fun openDetail(id: Long, openGuide: Boolean = false) {
        val stack = stacks.getValue(tab)
        val route = Route.Detail(id, openGuide, tab)
        // A quick second tap on a tile must not open the work twice.
        if (stack.last() != route) stack.add(route)
    }

    fun goBack() {
        val stack = stacks.getValue(tab)
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else tab = MuseTab.Discover
    }
}

@Composable
fun rememberNavigator(): Navigator {
    val selected = rememberSaveable { mutableStateOf(MuseTab.Discover) }
    val stacks = MuseTab.entries.associateWith { rememberNavBackStack(Route.Root(it)) }
    return remember { Navigator(selected, stacks) }
}
