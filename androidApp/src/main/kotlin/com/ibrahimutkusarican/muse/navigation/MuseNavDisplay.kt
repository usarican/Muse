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
fun MuseNavDisplay(navigator: Navigator, contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    val screens = entryProvider<NavKey> {
        entry<Route.Root> { route ->
            when (route.tab) {
                MuseTab.Discover -> DiscoverScreen(navigator::openDetail, contentPadding)
                MuseTab.Search -> SearchScreen({ navigator.openDetail(it) }, contentPadding)
                MuseTab.Favorites -> FavoritesScreen({ navigator.openDetail(it) }, contentPadding)
                MuseTab.Settings -> SettingsScreen(contentPadding)
            }
        }
        entry<Route.Detail> { route -> DetailScreen(route.id, route.openGuide, navigator::goBack, contentPadding) }
    }
    // All tabs, not only the visible ones: a tab in the background keeps its ViewModels and scroll positions.
    val entries = navigator.stacks.mapValues { (_, stack) ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = screens,
        )
    }
    val visible = navigator.tabsInUse.flatMap { entries.getValue(it) }

    if (MuseTheme.reduceMotion) {
        val none = ContentTransform(EnterTransition.None, ExitTransition.None)
        NavDisplay(
            entries = visible,
            modifier = modifier,
            transitionSpec = { none },
            popTransitionSpec = { none },
            predictivePopTransitionSpec = { none },
            onBack = navigator::goBack,
        )
    } else {
        NavDisplay(entries = visible, modifier = modifier, onBack = navigator::goBack)
    }
}
