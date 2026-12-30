package com.ibrahimutkusarican.muse

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import com.ibrahimutkusarican.muse.navigation.MuseNavDisplay
import com.ibrahimutkusarican.muse.navigation.rememberBackStacks
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.MessageHost
import com.ibrahimutkusarican.muse.ui.component.MuseNavigationBar

/** The root: the open screen, the bar with the tabs, and the messages above it. */
@Composable
fun MuseApp(settings: SettingsRepository, navigator: Navigator, messages: MessageCenter) {
    val current by settings.settings.collectAsStateWithLifecycle(initialValue = null)
    // Nothing for a moment is better than the wrong theme for a moment.
    val themeMode = current?.themeMode ?: return
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    WindowTheme(themeMode, darkTheme)
    MuseTheme(darkTheme) {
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

/** What the system draws: the icons in its bars, and the empty window at the next launch. */
@Composable
private fun WindowTheme(mode: ThemeMode, darkTheme: Boolean) {
    val activity = LocalActivity.current as? ComponentActivity ?: return
    LaunchedEffect(activity, darkTheme) {
        activity.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
        )
    }
    // Before Android 12 an app cannot tell the system, so its launch window follows the phone.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        LaunchedEffect(activity, mode) {
            activity.getSystemService(UiModeManager::class.java).setApplicationNightMode(
                when (mode) {
                    ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
                    ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
                    ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
                },
            )
        }
    }
}
