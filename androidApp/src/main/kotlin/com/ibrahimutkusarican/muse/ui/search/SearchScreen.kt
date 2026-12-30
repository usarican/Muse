package com.ibrahimutkusarican.muse.ui.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import com.ibrahimutkusarican.muse.ui.component.PlaceholderScreen

/** Only its title until T15 builds it. */
@Composable
fun SearchScreen(openDetail: (id: Long) -> Unit, contentPadding: PaddingValues) {
    PlaceholderScreen(MuseTab.Search.label, contentPadding)
}
