package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Ready
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.Footer
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.discover.Banner
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverEffect
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverIntent
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverState
import com.ibrahimutkusarican.muse.presentation.discover.DiscoverViewModel
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.ArtworkGrid
import com.ibrahimutkusarican.muse.ui.component.Banner
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.EmptyState
import com.ibrahimutkusarican.muse.ui.component.LoadingFooter
import com.ibrahimutkusarican.muse.ui.component.LocalImageAttempt
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.PagedFooter
import com.ibrahimutkusarican.muse.ui.component.PreviewSurface
import com.ibrahimutkusarican.muse.ui.component.ScreenTitle
import com.ibrahimutkusarican.muse.ui.component.pagedWorks
import com.ibrahimutkusarican.muse.ui.component.skeleton
import com.ibrahimutkusarican.muse.ui.component.skeletonWorks
import com.ibrahimutkusarican.muse.ui.component.wide
import com.ibrahimutkusarican.muse.ui.museViewModel
import com.ibrahimutkusarican.muse.ui.resolve
import kotlinx.coroutines.flow.flowOf

@Composable
fun DiscoverScreen(contentPadding: PaddingValues) {
    val viewModel = museViewModel<DiscoverViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val artworks = viewModel.artworks.collectAsLazyPagingItems()

    LaunchedEffect(viewModel, artworks) {
        snapshotFlow { DiscoverIntent.ListChanged(artworks.loadState, artworks.itemCount) }
            .collect(viewModel::onIntent)
    }
    LaunchedEffect(viewModel, artworks) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DiscoverEffect.RefreshList -> artworks.refresh()
                DiscoverEffect.RetryList -> artworks.retry()
            }
        }
    }
    // Broken images get another chance once a refresh is over.
    var imageAttempt by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(state.isRefreshing) { if (!state.isRefreshing) imageAttempt++ }
    CompositionLocalProvider(LocalImageAttempt provides imageAttempt) {
        DiscoverContent(state, artworks, viewModel::onIntent, contentPadding)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscoverContent(
    state: DiscoverState,
    artworks: LazyPagingItems<ArtworkUi>,
    onIntent: (DiscoverIntent) -> Unit,
    contentPadding: PaddingValues,
) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onIntent(DiscoverIntent.Refresh) },
        modifier = Modifier.fillMaxSize(),
    ) {
        ArtworkGrid(contentPadding) {
            wide("header") { Header() }
            when (val content = state.content) {
                Content.Loading -> loading()
                is Content.Error -> wide("error") { NothingSaved(content.error) { onIntent(DiscoverIntent.Retry) } }
                Content.Ready -> works(state, artworks, onIntent)
            }
        }
    }
}

private fun LazyGridScope.works(
    state: DiscoverState,
    artworks: LazyPagingItems<ArtworkUi>,
    onIntent: (DiscoverIntent) -> Unit,
) {
    state.banner?.let { banner -> wide("banner") { DiscoverBanner(banner) } }
    state.todaysPick?.let { pick ->
        wide("todaysPick") {
            TodaysPick(
                artwork = pick,
                isFavorite = state.isTodaysPickFavorite,
                isGuideAvailable = state.isGuideAvailable,
                onOpen = { onIntent(DiscoverIntent.OpenArtwork(pick.id)) },
                onOpenGuide = { onIntent(DiscoverIntent.OpenGuide(pick.id)) },
                onToggleFavorite = { onIntent(DiscoverIntent.ToggleTodaysPickFavorite) },
            )
        }
        wide("keepExploring") { KeepExploring() }
    }
    pagedWorks(artworks) { onIntent(DiscoverIntent.OpenArtwork(it)) }
    if (state.footer != Footer.Idle) {
        wide("footer") { PagedFooter(state.footer) { onIntent(DiscoverIntent.Retry) } }
    }
}

private fun LazyGridScope.loading() {
    wide("loadingPick") {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(PICK_RATIO)
                    .skeleton(MuseTheme.shapes.extraLargeIncreased),
            )
            LoadingFooter(stringResource(R.string.discover_loading))
        }
    }
    wide("keepExploring") { KeepExploring() }
    skeletonWorks()
}

@Composable
private fun Header() {
    Column {
        Text(
            text = stringResource(R.string.museum_name).uppercase(),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.labelMedium,
        )
        ScreenTitle(stringResource(R.string.tab_discover))
    }
}

@Composable
private fun KeepExploring() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = MuseTheme.dimens.space8),
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space12),
    ) {
        Text(
            text = stringResource(R.string.keep_exploring),
            modifier = Modifier.weight(1f).alignByBaseline().semantics { heading() },
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.titleSection,
        )
        Text(
            text = stringResource(R.string.updated_daily),
            modifier = Modifier.alignByBaseline(),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun DiscoverBanner(banner: Banner) = when (banner) {
    Banner.Offline -> Banner(
        title = stringResource(R.string.offline_banner),
        icon = R.drawable.ic_cloud_off,
        supporting = stringResource(R.string.offline_banner_supporting),
    )
    is Banner.RefreshFailed -> Banner(
        title = stringResource(R.string.saved_banner, banner.savedAgo.resolve()),
        icon = R.drawable.ic_schedule,
    )
}

@Composable
private fun NothingSaved(error: UiText, onRetry: () -> Unit) {
    val isOffline = error == UiText.NoInternet
    EmptyState(
        title = stringResource(R.string.discover_empty_title),
        body = if (isOffline) stringResource(R.string.discover_empty_offline) else error.resolve(),
        icon = if (isOffline) R.drawable.ic_cloud_off else R.drawable.ic_warning,
    ) {
        MuseButton(stringResource(R.string.try_again), onRetry, icon = R.drawable.ic_refresh, large = true)
    }
}

@ComponentPreviews
@Composable
private fun DiscoverBannersAndFootersPreview() = PreviewSurface {
    Header()
    DiscoverBanner(Banner.Offline)
    DiscoverBanner(Banner.RefreshFailed(UiText.HoursAgo(2)))
    KeepExploring()
    PagedFooter(Footer.Error(UiText.Timeout), onRetry = {})
    PagedFooter(Footer.Offline(UiText.HoursAgo(2)), onRetry = {})
}

@ComponentPreviews
@Composable
private fun DiscoverErrorPreview() = MuseTheme {
    DiscoverContent(
        state = DiscoverState(content = Content.Error(UiText.NoInternet)),
        artworks = flowOf(PagingData.empty<ArtworkUi>()).collectAsLazyPagingItems(),
        onIntent = {},
        contentPadding = PaddingValues(),
    )
}

@ComponentPreviews
@Composable
private fun DiscoverLoadingPreview() = MuseTheme {
    DiscoverContent(
        state = DiscoverState(),
        artworks = flowOf(PagingData.empty<ArtworkUi>()).collectAsLazyPagingItems(),
        onIntent = {},
        contentPadding = PaddingValues(),
    )
}
