package com.ibrahimutkusarican.muse

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Empty until T9 brings the theme and T14 the first screen. */
@Composable
fun MuseApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {}
    }
}

@Preview
@Composable
private fun MuseAppPreview() {
    MuseApp()
}
