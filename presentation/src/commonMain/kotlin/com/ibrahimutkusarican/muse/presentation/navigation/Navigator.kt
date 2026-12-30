package com.ibrahimutkusarican.muse.presentation.navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Where every ViewModel says where to go. There is one for the whole app. It holds no back stack: that one is the
 * platform's, because swipe back and the system's Back change it too.
 *
 * The root of each UI collects [commands] and applies them to its own stacks.
 */
class Navigator {

    private val _commands = Channel<NavigationCommand>(Channel.UNLIMITED)

    /** Collect it in one place only: each command arrives once. One sent while the UI is rebuilt waits for it. */
    val commands: Flow<NavigationCommand> = _commands.receiveAsFlow()

    /** On top of the tab that is open. */
    fun open(route: Route) = send(NavigationCommand.Open(route))

    fun back() = send(NavigationCommand.Back)

    fun select(tab: Tab) = send(NavigationCommand.Select(tab))

    private fun send(command: NavigationCommand) {
        _commands.trySend(command)
    }
}

sealed interface NavigationCommand {
    data class Open(val route: Route) : NavigationCommand
    data object Back : NavigationCommand
    data class Select(val tab: Tab) : NavigationCommand
}

/** The screens that open on top of a tab. */
sealed interface Route {
    /** [openGuide]: open the Guide tab at once. */
    data class Detail(val id: Long, val openGuide: Boolean = false) : Route
}

enum class Tab { Discover, Search, Favorites, Settings }
