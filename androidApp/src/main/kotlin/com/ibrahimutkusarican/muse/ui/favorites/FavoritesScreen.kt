package com.ibrahimutkusarican.muse.ui.favorites

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ibrahimutkusarican.muse.ui.component.MuseTab
import com.ibrahimutkusarican.muse.ui.component.PlaceholderScreen

/** Only its title until T15 builds it. */
@Composable
fun FavoritesScreen(openDetail: (id: Long) -> Unit, contentPadding: PaddingValues) {
    PlaceholderScreen(MuseTab.Favorites.label, contentPadding)
}
