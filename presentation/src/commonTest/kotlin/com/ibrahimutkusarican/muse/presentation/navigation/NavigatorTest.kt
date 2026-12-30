package com.ibrahimutkusarican.muse.presentation.navigation

import com.ibrahimutkusarican.muse.presentation.viewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigatorTest {

    @Test
    fun `commands wait for the UI and arrive once in order`() = viewModelTest {
        val navigator = Navigator()
        navigator.select(Tab.Search)
        navigator.open(Route.Detail(1))
        navigator.back()

        val commands = collected(navigator.commands)

        assertEquals(
            listOf(
                NavigationCommand.Select(Tab.Search),
                NavigationCommand.Open(Route.Detail(1)),
                NavigationCommand.Back,
            ),
            commands,
        )
        assertEquals(emptyList(), collected(navigator.commands))
    }
}
