package com.ibrahimutkusarican.muse.ui.detail

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.ui.component.PlaceholderScreen

/** Only a title until T14 builds it. [openGuide]: the user came through a Guide button. */
@Composable
fun DetailScreen(id: Long, openGuide: Boolean, goBack: () -> Unit, contentPadding: PaddingValues) {
    PlaceholderScreen(R.string.app_name, contentPadding)
}
