package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Stands in for the screens that T14 and T15 build. The last of them deletes it. */
@Composable
fun PlaceholderScreen(@StringRes title: Int, contentPadding: PaddingValues) {
    Box(Modifier.fillMaxSize().padding(contentPadding).padding(MuseTheme.dimens.screenMargin)) {
        Text(stringResource(title), style = MuseTheme.typography.titleLarge)
    }
}
