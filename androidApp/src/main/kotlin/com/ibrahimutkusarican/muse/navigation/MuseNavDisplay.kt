package com.ibrahimutkusarican.muse.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import com.ibrahimutkusarican.muse.ui.detail.DetailScreen
import com.ibrahimutkusarican.muse.ui.discover.DiscoverScreen
import com.ibrahimutkusarican.muse.ui.favorites.FavoritesScreen
import com.ibrahimutkusarican.muse.ui.search.SearchScreen
import com.ibrahimutkusarican.muse.ui.settings.SettingsScreen

/** [contentPadding] is the room that the bars take. Each screen adds it to its own content. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MuseNavDisplay(backStacks: BackStacks, contentPadding: PaddingValues, modifier: Modifier = Modifier) {
    SharedTransitionLayout(modifier) { Screens(backStacks, contentPadding) }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SharedTransitionScope.Screens(backStacks: BackStacks, contentPadding: PaddingValues) {
    val zooms = remember(this) { MuseTab.entries.associateWith { ArtworkZoom(this, it) } }
    val screens = entryProvider<NavKey> {
        entry<Screen.Root> { screen ->
            CompositionLocalProvider(LocalArtworkZoom provides zooms[screen.tab]) {
                when (screen.tab) {
                    MuseTab.Discover -> DiscoverScreen(contentPadding)
                    MuseTab.Search -> SearchScreen(contentPadding)
                    MuseTab.Favorites -> FavoritesScreen(contentPadding)
                    MuseTab.Settings -> SettingsScreen(contentPadding)
                }
            }
        }
        entry<Screen.Detail> { screen ->
            CompositionLocalProvider(LocalArtworkZoom provides zooms[screen.tab]) {
                DetailScreen(screen.id, screen.openGuide, contentPadding)
            }
        }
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

    // One NavDisplay for both cases. Two would show the same screens twice when the setting changes, and crash.
    val isStill = MuseTheme.reduceMotion
    NavDisplay(
        entries = visible,
        transitionSpec = { if (isStill) none else defaultTransitionSpec<NavKey>()() },
        popTransitionSpec = { if (isStill) none else defaultPopTransitionSpec<NavKey>()() },
        predictivePopTransitionSpec = { edge ->
            if (isStill) none else defaultPredictivePopTransitionSpec<NavKey>()(edge)
        },
        onBack = backStacks::goBack,
    )
}

private val none = ContentTransform(EnterTransition.None, ExitTransition.None)
