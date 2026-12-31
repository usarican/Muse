package com.ibrahimutkusarican.muse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ibrahimutkusarican.muse.core.domain.SettingsRepository
import com.ibrahimutkusarican.muse.presentation.MessageCenter
import com.ibrahimutkusarican.muse.presentation.navigation.Navigator
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val settings: SettingsRepository by inject()
    private val navigator: Navigator by inject()
    private val messages: MessageCenter by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        applyLaunchArguments(intent)

        setContent {
            MuseApp(settings, navigator, messages)
        }
    }
}
