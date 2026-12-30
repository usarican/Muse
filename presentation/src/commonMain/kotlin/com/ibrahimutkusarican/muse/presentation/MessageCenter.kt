package com.ibrahimutkusarican.muse.presentation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * Short messages that must outlive the screen that caused them, such as "Removed · Undo". There is one for the whole
 * app. The root of each UI collects [messages] and shows them with its own component, one after the other.
 *
 * What only one screen cares about, such as navigation, stays in that screen's `Effect`.
 */
class MessageCenter(private val scope: CoroutineScope) {

    // No replay: a message must not come back when the UI is rebuilt. The buffer is for a UI that is still
    // showing the one before.
    private val _messages = MutableSharedFlow<Message>(
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages: SharedFlow<Message> = _messages.asSharedFlow()

    fun show(message: Message) {
        _messages.tryEmit(message)
    }

    /** Call it when the user taps the button. It works after the screen that sent the message is gone. */
    fun perform(action: MessageAction) {
        scope.launch { action.run() }
    }
}

class Message(val text: UiText, val action: MessageAction? = null)

class MessageAction(val label: UiText, internal val run: suspend () -> Unit)
