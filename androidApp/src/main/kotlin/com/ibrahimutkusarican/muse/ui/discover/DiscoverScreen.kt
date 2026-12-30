package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import com.ibrahimutkusarican.muse.ui.component.PlaceholderScreen

/** Only its title until T14 builds it. */
@Composable
fun DiscoverScreen(openDetail: (id: Long, openGuide: Boolean) -> Unit, contentPadding: PaddingValues) {
    PlaceholderScreen(MuseTab.Discover.label, contentPadding)
}
