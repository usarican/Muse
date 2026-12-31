package com.ibrahimutkusarican.muse.ui.search

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.search.ChipKind
import com.ibrahimutkusarican.muse.presentation.search.FilterChip
import com.ibrahimutkusarican.muse.presentation.search.SearchAction
import com.ibrahimutkusarican.muse.presentation.search.SearchContent
import com.ibrahimutkusarican.muse.presentation.search.SearchEffect
import com.ibrahimutkusarican.muse.presentation.search.SearchState
import com.ibrahimutkusarican.muse.presentation.search.SearchViewModel
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.AiProvenance
import com.ibrahimutkusarican.muse.ui.component.ArtworkGrid
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.EmptyState
import com.ibrahimutkusarican.muse.ui.component.LoadingFooter
import com.ibrahimutkusarican.muse.ui.component.LocalImageAttempt
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.MuseButtonStyle
import com.ibrahimutkusarican.muse.ui.component.MuseChip
import com.ibrahimutkusarican.muse.ui.component.PagedFooter
import com.ibrahimutkusarican.muse.ui.component.SearchField
import com.ibrahimutkusarican.muse.ui.component.UnderstoodChip
import com.ibrahimutkusarican.muse.ui.component.pagedWorks
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import com.ibrahimutkusarican.muse.ui.component.skeletonWorks
import com.ibrahimutkusarican.muse.ui.component.wide
import com.ibrahimutkusarican.muse.ui.museViewModel
import com.ibrahimutkusarican.muse.ui.resolve
import kotlinx.coroutines.flow.flowOf

@Composable
fun SearchScreen(contentPadding: PaddingValues) {
    val viewModel = museViewModel<SearchViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val results = viewModel.results.collectAsLazyPagingItems()
    val field = rememberTextFieldState()
    var imageAttempt by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(viewModel, results) {
        snapshotFlow { SearchAction.ListChanged(results.loadState, results.itemCount) }.collect(viewModel::onAction)
    }
    LaunchedEffect(viewModel, results) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SearchEffect.RetryList -> results.retry()
            }
        }
    }
    LaunchedEffect(viewModel, field) {
        snapshotFlow { field.text.toString() }.collect { viewModel.onAction(SearchAction.ChangeQuery(it)) }
    }
    val onAction = { action: SearchAction ->
        viewModel.onAction(action)
        if (action == SearchAction.Retry) imageAttempt++
        // The field owns its text while the user types. Here something else may have changed it, such as Clear.
        val query = viewModel.state.value.query
        if (query != field.text.toString()) field.setTextAndPlaceCursorAtEnd(query)
    }
    BackHandler(enabled = state.content != SearchContent.Start) { onAction(SearchAction.Clear) }
    CompositionLocalProvider(LocalImageAttempt provides imageAttempt) {
        SearchBody(state, results, field, onAction, contentPadding)
    }
}

@Composable
internal fun SearchBody(
    state: SearchState,
    results: LazyPagingItems<ArtworkUi>,
    field: TextFieldState,
    onAction: (SearchAction) -> Unit,
    contentPadding: PaddingValues,
) {
    val focus = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    // A new search starts at its first work. Coming back from a work does not.
    val search = "${state.query} ${state.chips.joinToString { it.label }}"
    var shownSearch by rememberSaveable { mutableStateOf(search) }
    LaunchedEffect(search) {
        if (search != shownSearch) gridState.scrollToItem(0)
        shownSearch = search
    }
    // The bar at the bottom is already in contentPadding, and the keyboard covers it.
    val aboveKeyboard = Modifier.consumeWindowInsets(contentPadding).imePadding()
    ArtworkGrid(contentPadding, aboveKeyboard, gridState) {
        wide("field") {
            SearchField(
                state = field,
                placeholder = stringResource(R.string.search_placeholder),
                onSearch = {
                    // The last typed text may not have reached the ViewModel yet.
                    onAction(SearchAction.ChangeQuery(field.text.toString()))
                    onAction(SearchAction.Submit)
                },
                onClear = { onAction(SearchAction.Clear) },
                onBack = if (state.content == SearchContent.Start) {
                    null
                } else {
                    {
                        focus.clearFocus()
                        onAction(SearchAction.Clear)
                    }
                },
            )
        }
        if (state.chips.isNotEmpty()) wide("chips") { UnderstoodAs(state, onAction) }
        when (val content = state.content) {
            SearchContent.Start -> wide("start") {
                Start(state, onAction) { text ->
                    focus.clearFocus()
                    onAction(SearchAction.ChangeQuery(text))
                    onAction(SearchAction.Submit)
                }
            }
            SearchContent.Loading -> {
                wide("loading") { LoadingFooter(stringResource(R.string.search_loading)) }
                skeletonWorks()
            }
            SearchContent.Results -> {
                wide("results") { ResultsTitle() }
                pagedWorks(results) { onAction(SearchAction.OpenArtwork(it)) }
                if (state.footer != Footer.Idle) {
                    wide("footer") { PagedFooter(state.footer) { onAction(SearchAction.Retry) } }
                }
            }
            is SearchContent.Empty -> wide("empty") { NoResults(state.isSmart, content.removable, onAction) }
            is SearchContent.Error -> wide("error") { SearchFailed(content.error, onAction) }
        }
    }
}

@Composable
private fun Start(state: SearchState, onAction: (SearchAction) -> Unit, onSearch: (String) -> Unit) {
    val dimens = MuseTheme.dimens
    Column(verticalArrangement = Arrangement.spacedBy(dimens.space8)) {
        Text(
            text = stringResource(R.string.search_title),
            modifier = Modifier.semantics { heading() },
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.titleSection,
        )
        Text(
            text = stringResource(
                if (state.isSmartSearchAvailable) R.string.search_intro_smart else R.string.search_intro,
            ),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.body,
        )
        if (state.isSmartSearchAvailable) {
            AiProvenance(
                stringResource(if (state.isDemoGuide) R.string.guide_provenance_demo else R.string.search_provenance),
            )
        }
        SectionLabel(stringResource(R.string.search_try), Modifier.padding(top = dimens.space16))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(dimens.space8)) {
            for (suggestion in stringArrayResource(R.array.search_suggestions)) {
                MuseChip(suggestion, onClick = { onSearch(suggestion) })
            }
        }
        if (state.recent.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = dimens.space16),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel(stringResource(R.string.search_recent))
                MuseButton(
                    text = stringResource(R.string.search_recent_clear),
                    onClick = { onAction(SearchAction.ClearRecent) },
                    style = MuseButtonStyle.Text,
                )
            }
            for (search in state.recent) RecentSearch(search) { onSearch(search) }
        }
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier.semantics { heading() },
        color = MuseTheme.colors.primary,
        style = MuseTheme.typography.labelLarge,
    )
}

@Composable
private fun RecentSearch(text: String, onClick: () -> Unit) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MuseTheme.shapes.medium)
            .clickable(onClick = onClick, role = Role.Button)
            .heightIn(min = dimens.touchTarget),
        horizontalArrangement = Arrangement.spacedBy(dimens.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RecentIcon(R.drawable.ic_history)
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.body,
        )
        RecentIcon(R.drawable.ic_north_west)
    }
}

@Composable
private fun RecentIcon(@DrawableRes icon: Int) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(MuseTheme.dimens.icon),
        tint = MuseTheme.colors.textSecondary,
    )
}

/** Amber, because the model made the chips. */
@Composable
private fun UnderstoodAs(state: SearchState, onAction: (SearchAction) -> Unit) {
    val dimens = MuseTheme.dimens
    Column(verticalArrangement = Arrangement.spacedBy(dimens.space8)) {
        AiProvenance(
            stringResource(if (state.isDemoGuide) R.string.search_understood_demo else R.string.search_understood),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(dimens.space8)) {
            for (chip in state.chips) {
                UnderstoodChip(
                    kind = stringResource(chip.kind.label),
                    value = chip.label,
                    onRemove = { onAction(SearchAction.RemoveChip(chip)) },
                )
            }
        }
    }
}

@Composable
private fun ResultsTitle() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space12),
    ) {
        Text(
            text = stringResource(R.string.search_results),
            modifier = Modifier.weight(1f).alignByBaseline().semantics { heading() },
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.titleSection,
        )
        Text(
            text = stringResource(R.string.search_results_order),
            modifier = Modifier.alignByBaseline(),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun NoResults(isSmart: Boolean, removable: FilterChip?, onAction: (SearchAction) -> Unit) {
    EmptyState(
        title = stringResource(
            if (removable ==
                null
            ) {
                R.string.search_empty_title
            } else {
                R.string.search_empty_title_chips
            },
        ),
        body = stringResource(if (removable == null) R.string.search_empty_body else R.string.search_empty_body_chips),
        icon = R.drawable.ic_search,
        highlighted = false,
    ) {
        if (removable != null) {
            MuseButton(
                text = stringResource(R.string.search_remove_chip, removable.label),
                onClick = { onAction(SearchAction.RemoveChip(removable)) },
                style = MuseButtonStyle.Tonal,
                icon = R.drawable.ic_close,
                large = true,
            )
        }
        if (isSmart) {
            MuseButton(
                text = stringResource(R.string.search_use_keywords),
                onClick = { onAction(SearchAction.UseKeywords) },
                style = MuseButtonStyle.Text,
            )
        }
    }
}

@Composable
private fun SearchFailed(error: UiText, onAction: (SearchAction) -> Unit) {
    EmptyState(
        title = stringResource(R.string.search_error_title),
        body = stringResource(R.string.search_error_body, error.resolve()),
        icon = if (error == UiText.NoInternet) R.drawable.ic_cloud_off else R.drawable.ic_warning,
        highlighted = false,
    ) {
        MuseButton(
            text = stringResource(R.string.try_again),
            onClick = { onAction(SearchAction.Retry) },
            icon = R.drawable.ic_refresh,
            large = true,
        )
        MuseButton(
            text = stringResource(R.string.search_browse_favorites),
            onClick = { onAction(SearchAction.BrowseFavorites) },
            style = MuseButtonStyle.Text,
        )
    }
}

private val ChipKind.label: Int
    get() = when (this) {
        ChipKind.Color -> R.string.chip_color
        ChipKind.Mood -> R.string.chip_mood
        ChipKind.Subject -> R.string.chip_subject
        ChipKind.Period -> R.string.chip_period
        ChipKind.Keyword -> R.string.chip_keyword
    }

private val previewChips = listOf(FilterChip(ChipKind.Color, "Blue"), FilterChip(ChipKind.Mood, "Calm"))

@Composable
private fun PreviewSearch(state: SearchState) = MuseTheme {
    SearchBody(
        state = state,
        results = flowOf(PagingData.from(List(4) { previewArtwork.copy(id = it.toLong()) })).collectAsLazyPagingItems(),
        field = rememberTextFieldState(state.query),
        onAction = {},
        contentPadding = PaddingValues(),
    )
}

@ComponentPreviews
@Composable
private fun SearchStartPreview() =
    PreviewSearch(SearchState(isSmartSearchAvailable = true, recent = listOf("sunlight on snow", "Chicago at night")))

@ComponentPreviews
@Composable
private fun SearchResultsPreview() = PreviewSearch(
    SearchState(
        query = "calm blue water",
        chips = previewChips,
        isSmart = true,
        content = SearchContent.Results,
        footer = Footer.LoadingMore,
    ),
)

@ComponentPreviews
@Composable
private fun SearchEmptyPreview() = PreviewSearch(
    SearchState("calm blue water", previewChips, isSmart = true, content = SearchContent.Empty(previewChips.last())),
)

@ComponentPreviews
@Composable
private fun SearchErrorPreview() = PreviewSearch(
    SearchState("calm blue water", previewChips, isSmart = true, content = SearchContent.Error(UiText.Timeout)),
)
