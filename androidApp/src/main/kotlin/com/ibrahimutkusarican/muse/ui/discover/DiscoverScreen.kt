package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.ibrahimutkusarican.muse.R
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
import com.ibrahimutkusarican.muse.ui.component.ArtworkTile
import com.ibrahimutkusarican.muse.ui.component.ArtworkTileSkeleton
import com.ibrahimutkusarican.muse.ui.component.Banner
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.EmptyState
import com.ibrahimutkusarican.muse.ui.component.EndFooter
import com.ibrahimutkusarican.muse.ui.component.ErrorFooter
import com.ibrahimutkusarican.muse.ui.component.LoadingFooter
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.OfflineFooter
import com.ibrahimutkusarican.muse.ui.component.PreviewSurface
import com.ibrahimutkusarican.muse.ui.component.skeleton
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
    DiscoverContent(state, artworks, viewModel::onIntent, contentPadding)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscoverContent(
    state: DiscoverState,
    artworks: LazyPagingItems<ArtworkUi>,
    onIntent: (DiscoverIntent) -> Unit,
    contentPadding: PaddingValues,
) {
    val dimens = MuseTheme.dimens
    val direction = LocalLayoutDirection.current
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = { onIntent(DiscoverIntent.Refresh) },
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMNS),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = contentPadding.calculateStartPadding(direction) + dimens.screenMargin,
                top = contentPadding.calculateTopPadding() + dimens.space16,
                end = contentPadding.calculateEndPadding(direction) + dimens.screenMargin,
                bottom = contentPadding.calculateBottomPadding() + dimens.space16,
            ),
            horizontalArrangement = Arrangement.spacedBy(dimens.space12),
            verticalArrangement = Arrangement.spacedBy(dimens.space16),
        ) {
            wide("header") { Header() }
            when (val content = state.content) {
                Content.Loading -> loading()
                is Content.Error -> wide("error") { NothingSaved(content.error) { onIntent(DiscoverIntent.Retry) } }
                Content.Ready -> works(state, artworks, onIntent)
            }
        }
        // Keeps the status bar readable while works scroll below it.
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(contentPadding.calculateTopPadding())
                .background(MuseTheme.colors.background),
        )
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
    items(
        count = artworks.itemCount,
        key = artworks.itemKey { it.id },
        contentType = artworks.itemContentType { "work" },
    ) { index ->
        val mirrored = index % COLUMNS == 1
        val artwork = artworks[index]
        if (artwork == null) {
            ArtworkTileSkeleton(mirrored = mirrored)
        } else {
            ArtworkTile(
                title = artwork.title,
                byline = artwork.subtitle.ifEmpty { null },
                imageUrl = artwork.gridImageUrl,
                onClick = { onIntent(DiscoverIntent.OpenArtwork(artwork.id)) },
                mirrored = mirrored,
            )
        }
    }
    if (state.footer != Footer.Idle) {
        wide("footer") { DiscoverFooter(state.footer) { onIntent(DiscoverIntent.Retry) } }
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
    items(SKELETON_TILES, contentType = { "skeleton" }) { index ->
        ArtworkTileSkeleton(mirrored = index % COLUMNS == 1)
    }
}

/** One item over the full width. */
private fun LazyGridScope.wide(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }

@Composable
private fun Header() {
    Column {
        Text(
            text = stringResource(R.string.museum_name).uppercase(),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.labelMedium,
        )
        Text(
            text = stringResource(R.string.tab_discover),
            modifier = Modifier.semantics { heading() },
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.titleLarge,
        )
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

@Composable
private fun DiscoverFooter(footer: Footer, onRetry: () -> Unit) = when (footer) {
    Footer.Idle -> Unit
    Footer.LoadingMore -> LoadingFooter(stringResource(R.string.footer_loading))
    Footer.EndReached -> EndFooter(stringResource(R.string.footer_end))
    is Footer.Error -> ErrorFooter(
        title = footer.error.resolve(),
        supporting = stringResource(R.string.footer_error_supporting),
        retryLabel = stringResource(R.string.retry),
        onRetry = onRetry,
    )
    is Footer.Offline -> OfflineFooter(
        title = stringResource(R.string.footer_offline_title),
        supporting = stringResource(R.string.footer_offline_supporting),
        retryLabel = stringResource(R.string.try_again),
        onRetry = onRetry,
    )
}

private const val COLUMNS = 2
private const val SKELETON_TILES = 4

@ComponentPreviews
@Composable
private fun DiscoverBannersAndFootersPreview() = PreviewSurface {
    Header()
    DiscoverBanner(Banner.Offline)
    DiscoverBanner(Banner.RefreshFailed(UiText.HoursAgo(2)))
    KeepExploring()
    DiscoverFooter(Footer.Error(UiText.Timeout), onRetry = {})
    DiscoverFooter(Footer.Offline(UiText.HoursAgo(2)), onRetry = {})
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
