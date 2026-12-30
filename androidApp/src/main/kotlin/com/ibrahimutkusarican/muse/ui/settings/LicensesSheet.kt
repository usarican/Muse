package com.ibrahimutkusarican.muse.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.SettingsRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

/** The open source in the app, with the full license texts from `assets/licenses`. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LicensesSheet(onClose: () -> Unit) {
    val dimens = MuseTheme.dimens
    ModalBottomSheet(onDismissRequest = onClose, containerColor = MuseTheme.colors.background) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = dimens.screenMargin,
                end = dimens.screenMargin,
                bottom = dimens.space24,
            ),
            verticalArrangement = Arrangement.spacedBy(dimens.space16),
        ) {
            item {
                Text(
                    text = stringResource(R.string.about_licenses),
                    modifier = Modifier.semantics { heading() },
                    color = MuseTheme.colors.textPrimary,
                    style = MuseTheme.typography.titleSection,
                )
            }
            items(licenses) { License(it) }
        }
    }
}

@Composable
private fun License(license: License) {
    val assets = LocalContext.current.assets
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val text by produceState("", isOpen) {
        if (isOpen) {
            value =
                withContext(Dispatchers.IO) { assets.open(license.file).bufferedReader().use { it.readText() } }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8)) {
        SettingsRow(
            title = license.name,
            supporting = license.projects.joinToString(),
            onClick = { isOpen = !isOpen },
        )
        if (isOpen) Text(text, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodySmall)
    }
}

internal class License(val name: String, val file: String, val projects: List<String>)

/** Written by hand: a new dependency in the app goes here too. */
internal val licenses = listOf(
    License(
        name = "Apache License 2.0",
        file = "licenses/apache_2_0.txt",
        projects = listOf(
            "Kotlin", "kotlinx.coroutines", "kotlinx.datetime", "kotlinx.serialization", "AndroidX", "Jetpack Compose",
            "Material Symbols", "Ktor", "OkHttp", "Okio", "Coil", "Koin", "Kermit",
        ),
    ),
    License("MIT License", "licenses/material_kolor.txt", listOf("MaterialKolor")),
    License(
        "SIL Open Font License 1.1, Instrument Serif",
        "licenses/instrument_serif_ofl.txt",
        listOf("Instrument Serif"),
    ),
    License("SIL Open Font License 1.1, Roboto Flex", "licenses/roboto_flex_ofl.txt", listOf("Roboto Flex")),
)
