package com.ibrahimutkusarican.muse

import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.ibrahimutkusarican.muse.navigation.MuseNavDisplay
import com.ibrahimutkusarican.muse.navigation.rememberBackStacks
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.MessageHost
import com.ibrahimutkusarican.muse.ui.component.MuseNavigationBar

/** The root: the open screen, the bar with the tabs, and the messages above it. */
@Composable
fun MuseApp(navigator: Navigator, messages: MessageCenter) {
    MuseTheme {
        val backStacks = rememberBackStacks(navigator)
        Scaffold(
            bottomBar = {
                if (backStacks.isBarVisible) MuseNavigationBar(backStacks.tab, backStacks::select)
            },
            snackbarHost = { MessageHost(messages) },
        ) { contentPadding ->
            MuseNavDisplay(backStacks, contentPadding)
        }
    }
}
