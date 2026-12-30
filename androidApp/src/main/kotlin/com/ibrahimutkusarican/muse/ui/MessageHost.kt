package com.ibrahimutkusarican.muse.ui

import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Shows the messages of the whole app, one after the other. Only the root has one. */
@Composable
fun MessageHost(center: MessageCenter) {
    val host = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(center, resources) {
        center.messages.collect { message ->
            val action = message.action
            val result = host.showSnackbar(
                message = message.text.resolve(resources),
                actionLabel = action?.label?.resolve(resources),
                // Long, not endless, also with a button: the next message waits for this one.
                duration = if (action == null) SnackbarDuration.Short else SnackbarDuration.Long,
            )
            if (action != null && result == SnackbarResult.ActionPerformed) center.perform(action)
        }
    }
    SnackbarHost(host) { data ->
        Snackbar(
            snackbarData = data,
            shape = MuseTheme.shapes.largeIncreased,
            containerColor = MuseTheme.colors.textPrimary,
            contentColor = MuseTheme.colors.background,
            actionColor = MuseTheme.colors.primaryContainer,
        )
    }
}
