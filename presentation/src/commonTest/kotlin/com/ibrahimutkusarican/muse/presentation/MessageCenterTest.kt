package com.ibrahimutkusarican.muse.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class MessageCenterTest {

    @Test
    fun `messages arrive in order and do not come back`() = viewModelTest {
        messageCenter.show(Message(UiText.CacheCleared))
        messageCenter.show(Message(UiText.NoInternet))
        settle()

        assertEquals(listOf(UiText.CacheCleared, UiText.NoInternet), texts)
        assertEquals(emptyList(), collected(messageCenter.messages))
    }

    @Test
    fun `an action runs when the user taps it`() = viewModelTest {
        var runs = 0
        messageCenter.show(Message(UiText.CacheCleared, MessageAction(UiText.Undo) { runs++ }))
        settle()
        assertEquals(0, runs)

        messageCenter.perform(messages.single().action!!)
        settle()

        assertEquals(1, runs)
    }
}
