package com.ibrahimutkusarican.muse.navigation

import androidx.navigation3.runtime.NavKey
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import kotlinx.serialization.Serializable

/** Every place the app can be. Saved with the back stack, so the app comes back to it after process death. */
@Serializable
sealed interface Route : NavKey {

    /** The first screen of a tab. */
    @Serializable
    data class Root(val tab: MuseTab) : Route

    /**
     * [tab] is where it was opened. The same work can be open in two tabs, and Navigation 3 tells screens
     * and their ViewModels apart by their route.
     */
    @Serializable
    data class Detail(val id: Long, val openGuide: Boolean, val tab: MuseTab) : Route
}
