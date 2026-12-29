package com.ibrahimutkusarican.muse

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Empty until T14 brings the first screen. */
@Composable
fun MuseApp() {
    MuseTheme {
        Surface(modifier = Modifier.fillMaxSize()) {}
    }
}

@Preview
@Composable
private fun MuseAppPreview() {
    MuseApp()
}
