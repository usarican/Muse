package com.ibrahimutkusarican.muse.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import com.ibrahimutkusarican.muse.presentation.navigation.NavigationCommand
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.presentation.navigation.Route
import com.ibrahimutkusarican.muse.presentation.navigation.Tab
import com.ibrahimutkusarican.muse.ui.component.MuseTab

/**
 * Android's side of the shared `Navigator`: one back stack per tab, so a tab is as it was when the user comes back to it.
 * Back from the first screen of a tab goes to Discover, and from there out of the app.
 */
class BackStacks(selected: MutableState<MuseTab>, val stacks: Map<MuseTab, MutableList<NavKey>>) {

    var tab: MuseTab by selected
        private set

    /** The bar is only on the first screen of a tab. */
    val isBarVisible: Boolean
        get() = stacks.getValue(tab).size == 1

    /** Discover stays below the other tabs: that is where Back goes. */
    val tabsInUse: List<MuseTab>
        get() = listOf(MuseTab.Discover, tab).distinct()

    /** What a ViewModel asked for. */
    fun apply(command: NavigationCommand) = when (command) {
        is NavigationCommand.Open -> when (val route = command.route) {
            is Route.Detail -> open(Screen.Detail(route.id, route.openGuide, tab))
        }
        NavigationCommand.Back -> goBack()
        is NavigationCommand.Select -> select(command.tab.toMuseTab())
    }

    /** Selecting the open tab again goes back to its first screen. */
    fun select(tab: MuseTab) {
        if (tab == this.tab) stacks.getValue(tab).run { while (size > 1) removeAt(lastIndex) }
        this.tab = tab
    }

    private fun open(screen: Screen) {
        val stack = stacks.getValue(tab)
        // A quick second tap on a tile must not open the work twice.
        if (stack.last() != screen) stack.add(screen)
    }

    fun goBack() {
        val stack = stacks.getValue(tab)
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else tab = MuseTab.Discover
    }
}

private fun Tab.toMuseTab() = when (this) {
    Tab.Discover -> MuseTab.Discover
    Tab.Search -> MuseTab.Search
    Tab.Favorites -> MuseTab.Favorites
    Tab.Settings -> MuseTab.Settings
}

/** Follows [navigator] for as long as the root is on screen. */
@Composable
fun rememberBackStacks(navigator: Navigator): BackStacks {
    val selected = rememberSaveable { mutableStateOf(MuseTab.Discover) }
    val stacks = MuseTab.entries.associateWith { rememberNavBackStack(Screen.Root(it)) }
    val backStacks = remember { BackStacks(selected, stacks) }
    LaunchedEffect(navigator, backStacks) { navigator.commands.collect(backStacks::apply) }
    return backStacks
}
