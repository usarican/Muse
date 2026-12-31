package com.ibrahimutkusarican.muse.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Downloadable
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Downloading
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Failed
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Ready
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Unsupported
import com.ibrahimutkusarican.muse.core.ai.GuideError
import com.ibrahimutkusarican.muse.core.domain.ThemeMode
import com.ibrahimutkusarican.muse.presentation.settings.SettingsEffect
import com.ibrahimutkusarican.muse.presentation.settings.SettingsIntent
import com.ibrahimutkusarican.muse.presentation.settings.SettingsLink
import com.ibrahimutkusarican.muse.presentation.settings.SettingsState
import com.ibrahimutkusarican.muse.presentation.settings.SettingsViewModel
import com.ibrahimutkusarican.muse.presentation.toUiText
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.AiStatusChip
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.MuseButtonStyle
import com.ibrahimutkusarican.muse.ui.component.RowArrow
import com.ibrahimutkusarican.muse.ui.component.RowPlace
import com.ibrahimutkusarican.muse.ui.component.RowValue
import com.ibrahimutkusarican.muse.ui.component.ScreenTitle
import com.ibrahimutkusarican.muse.ui.component.SettingsHeader
import com.ibrahimutkusarican.muse.ui.component.SettingsRow
import com.ibrahimutkusarican.muse.ui.component.SettingsSwitchRow
import com.ibrahimutkusarican.muse.ui.component.StatusBarGround
import com.ibrahimutkusarican.muse.ui.component.withScreenMargins
import com.ibrahimutkusarican.muse.ui.museViewModel
import com.ibrahimutkusarican.muse.ui.resolve
import java.text.NumberFormat
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.catch
import org.koin.android.ext.android.get

@Composable
fun SettingsScreen(contentPadding: PaddingValues) {
    val viewModel = museViewModel<SettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isLicensesOpen by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(viewModel) { viewModel.onIntent(SettingsIntent.RefreshCacheSize) }
    LaunchedEffect(viewModel, context) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsEffect.OpenUrl -> context.openWebPage(effect.url)
                SettingsEffect.ShowLicenses -> isLicensesOpen = true
            }
        }
    }
    SettingsContent(state, viewModel::onIntent, contentPadding)
    if (isLicensesOpen) LicensesSheet(onClose = { isLicensesOpen = false })
}

private fun Context.openWebPage(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // A phone without a browser. There is nothing to offer instead.
    }
}

@Composable
internal fun SettingsContent(state: SettingsState, onIntent: (SettingsIntent) -> Unit, contentPadding: PaddingValues) {
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding.withScreenMargins()),
            verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.segmentGap),
        ) {
            ScreenTitle(stringResource(R.string.tab_settings))
            Appearance(state.themeMode) { onIntent(SettingsIntent.SetTheme(it)) }
            Guide(state, onIntent)
            Storage(state.cacheSizeInBytes) { onIntent(SettingsIntent.ClearCache) }
            About(state.version) { onIntent(SettingsIntent.OpenLink(it)) }
        }
        StatusBarGround(contentPadding)
    }
}

@Composable
private fun Appearance(mode: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }
    SettingsHeader(stringResource(R.string.settings_appearance))
    SettingsRow(
        title = stringResource(R.string.settings_theme),
        supporting = stringResource(R.string.settings_theme_supporting, stringResource(mode.label)),
        icon = R.drawable.ic_palette,
        onClick = { isPickerOpen = true },
        trailing = { RowArrow() },
    )
    if (isPickerOpen) {
        ThemePicker(
            selected = mode,
            onSelect = {
                isPickerOpen = false
                onSelect(it)
            },
            onClose = { isPickerOpen = false },
        )
    }
}

@Composable
private fun ThemePicker(selected: ThemeMode, onSelect: (ThemeMode) -> Unit, onClose: () -> Unit) {
    val dimens = MuseTheme.dimens
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { MuseButton(stringResource(R.string.cancel), onClose, style = MuseButtonStyle.Text) },
        title = { Text(stringResource(R.string.settings_theme), style = MuseTheme.typography.titleSection) },
        text = {
            Column(Modifier.selectableGroup()) {
                for (mode in ThemeMode.entries) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(mode == selected, role = Role.RadioButton, onClick = { onSelect(mode) })
                            .heightIn(min = dimens.touchTarget),
                        horizontalArrangement = Arrangement.spacedBy(dimens.space16),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == selected, onClick = null)
                        Text(
                            text = stringResource(mode.label),
                            color = MuseTheme.colors.textPrimary,
                            style = MuseTheme.typography.body,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun Guide(state: SettingsState, onIntent: (SettingsIntent) -> Unit) {
    val isModelVisible = state.isGuideEnabled && state.guide != GuideAvailability.Unsupported
    val rows = 1 + (if (isModelVisible) 1 else 0) + (if (state.isDemoGuideVisible) 1 else 0)
    SettingsHeader(stringResource(R.string.settings_guide))
    SettingsSwitchRow(
        title = stringResource(R.string.settings_guide_switch),
        checked = state.isGuideEnabled && state.isGuideSupported,
        onCheckedChange = { onIntent(SettingsIntent.SetGuideEnabled(it)) },
        place = RowPlace(0, rows),
        supporting = stringResource(
            when {
                !state.isGuideSupported -> R.string.settings_guide_unsupported
                state.isDemoGuideOn -> R.string.guide_provenance_demo
                else -> R.string.settings_guide_supporting
            },
        ),
        enabled = state.isGuideSupported,
        isAi = true,
    )
    if (isModelVisible) ModelRow(state.guide, RowPlace(1, rows)) { onIntent(SettingsIntent.RetryGuide) }
    if (state.isDemoGuideVisible) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_demo_guide),
            checked = state.isDemoGuideOn,
            onCheckedChange = { onIntent(SettingsIntent.SetDemoGuide(it)) },
            place = RowPlace(rows - 1, rows),
            supporting = stringResource(R.string.settings_demo_guide_supporting),
        )
    }
}

@Composable
private fun ModelRow(guide: GuideAvailability, place: RowPlace, onRetry: () -> Unit) {
    val title = stringResource(R.string.settings_model)
    when (guide) {
        GuideAvailability.Unsupported -> Unit
        GuideAvailability.Ready ->
            SettingsRow(title, place = place, trailing = { AiStatusChip(stringResource(R.string.model_ready)) })
        GuideAvailability.Downloadable ->
            SettingsRow(title, place = place, supporting = stringResource(R.string.model_downloadable))
        is GuideAvailability.Downloading -> {
            val percent = NumberFormat.getPercentInstance().format(guide.progress)
            SettingsRow(title, place = place, supporting = stringResource(R.string.model_downloading, percent))
        }
        is GuideAvailability.Failed ->
            SettingsRow(title, place = place, supporting = guide.reason.toUiText().resolve(), button = {
                MuseButton(stringResource(R.string.try_again), onRetry, style = MuseButtonStyle.Outlined)
            })
    }
}

@Composable
private fun Storage(sizeInBytes: Long?, onClear: () -> Unit) {
    var isQuestionOpen by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    SettingsHeader(stringResource(R.string.settings_storage))
    SettingsRow(
        title = stringResource(R.string.settings_cache),
        supporting = sizeInBytes?.let { Formatter.formatShortFileSize(context, it) },
        icon = R.drawable.ic_image,
        button = {
            MuseButton(
                text = stringResource(R.string.settings_clear_cache),
                onClick = { isQuestionOpen = true },
                style = MuseButtonStyle.Outlined,
            )
        },
    )
    if (isQuestionOpen) {
        AlertDialog(
            onDismissRequest = { isQuestionOpen = false },
            confirmButton = {
                MuseButton(
                    text = stringResource(R.string.settings_clear_cache),
                    onClick = {
                        isQuestionOpen = false
                        onClear()
                    },
                )
            },
            dismissButton = {
                MuseButton(stringResource(R.string.cancel), { isQuestionOpen = false }, style = MuseButtonStyle.Text)
            },
            title = {
                Text(stringResource(R.string.settings_clear_cache_title), style = MuseTheme.typography.titleSection)
            },
            text = { Text(stringResource(R.string.settings_clear_cache_body), style = MuseTheme.typography.body) },
        )
    }
}

@Composable
private fun About(version: String, onOpen: (SettingsLink) -> Unit) {
    val rows = 4
    SettingsHeader(stringResource(R.string.settings_about))
    SettingsRow(
        title = stringResource(R.string.about_museum),
        place = RowPlace(0, rows),
        onClick = { onOpen(SettingsLink.MuseumApi) },
        trailing = { RowArrow(isExternal = true) },
    )
    SettingsRow(
        title = stringResource(R.string.about_licenses),
        place = RowPlace(1, rows),
        onClick = { onOpen(SettingsLink.Licenses) },
        trailing = { RowArrow() },
    )
    SettingsRow(
        title = stringResource(R.string.about_source),
        place = RowPlace(2, rows),
        onClick = { onOpen(SettingsLink.SourceCode) },
        trailing = { RowArrow(isExternal = true) },
    )
    SettingsRow(stringResource(R.string.about_version), place = RowPlace(3, rows), trailing = { RowValue(version) })
}

private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.System -> R.string.theme_system
        ThemeMode.Light -> R.string.theme_light
        ThemeMode.Dark -> R.string.theme_dark
    }

@Composable
private fun PreviewSettings(state: SettingsState) =
    MuseTheme { SettingsContent(state, onIntent = {}, contentPadding = PaddingValues()) }

@ComponentPreviews
@Composable
private fun SettingsPreview() = PreviewSettings(
    SettingsState(guide = GuideAvailability.Ready, cacheSizeInBytes = 42_000_000, version = "1.0"),
)

@ComponentPreviews
@Composable
private fun SettingsFailedPreview() = PreviewSettings(
    SettingsState(
        guide = GuideAvailability.Failed(GuideError.DownloadFailed),
        isDemoGuideVisible = true,
        version = "1.0",
    ),
)

@ComponentPreviews
@Composable
private fun SettingsUnsupportedPreview() = PreviewSettings(SettingsState(isGuideSupported = false, version = "1.0"))
