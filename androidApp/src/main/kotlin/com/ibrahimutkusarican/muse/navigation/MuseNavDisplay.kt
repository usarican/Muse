package com.ibrahimutkusarican.muse.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import com.ibrahimutkusarican.muse.ui.detail.DetailScreen
import com.ibrahimutkusarican.muse.ui.discover.DiscoverScreen
import com.ibrahimutkusarican.muse.ui.favorites.FavoritesScreen
import com.ibrahimutkusarican.muse.ui.search.SearchScreen
import com.ibrahimutkusarican.muse.ui.settings.SettingsScreen

/** [contentPadding] is the room that the bars take. Each screen adds it to its own content. */
@Composable
fun MuseNavDisplay(backStacks: BackStacks, contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    val screens = entryProvider<NavKey> {
        entry<Screen.Root> { screen ->
            when (screen.tab) {
                MuseTab.Discover -> DiscoverScreen(contentPadding)
                MuseTab.Search -> SearchScreen(contentPadding)
                MuseTab.Favorites -> FavoritesScreen(contentPadding)
                MuseTab.Settings -> SettingsScreen(contentPadding)
            }
        }
        entry<Screen.Detail> { screen -> DetailScreen(screen.id, screen.openGuide, contentPadding) }
    }
    // All tabs, not only the visible ones: a tab in the background keeps its ViewModels and scroll positions.
    val entries = backStacks.stacks.mapValues { (_, stack) ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = screens,
        )
    }
    val visible = backStacks.tabsInUse.flatMap { entries.getValue(it) }

    if (MuseTheme.reduceMotion) {
        val none = ContentTransform(EnterTransition.None, ExitTransition.None)
        NavDisplay(
            entries = visible,
            modifier = modifier,
            transitionSpec = { none },
            popTransitionSpec = { none },
            predictivePopTransitionSpec = { none },
            onBack = backStacks::goBack,
        )
    } else {
        NavDisplay(entries = visible, modifier = modifier, onBack = backStacks::goBack)
    }
}
