package com.ibrahimutkusarican.muse.ui.detail

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.toBitmap
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Failed
import com.ibrahimutkusarican.muse.core.ai.GuideAvailability.Ready
import com.ibrahimutkusarican.muse.navigation.aboveArtworkZoom
import com.ibrahimutkusarican.muse.navigation.artworkZoom
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.presentation.Content
import com.ibrahimutkusarican.muse.presentation.UiText
import com.ibrahimutkusarican.muse.presentation.detail.DetailEffect
import com.ibrahimutkusarican.muse.presentation.detail.DetailIntent
import com.ibrahimutkusarican.muse.presentation.detail.DetailState
import com.ibrahimutkusarican.muse.presentation.detail.DetailTab
import com.ibrahimutkusarican.muse.presentation.detail.DetailViewModel
import com.ibrahimutkusarican.muse.presentation.detail.GuideState
import com.ibrahimutkusarican.muse.theme.ArtworkTheme
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.theme.mainColor
import com.ibrahimutkusarican.muse.ui.component.ArtworkImage
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.EmptyState
import com.ibrahimutkusarican.muse.ui.component.FactRow
import com.ibrahimutkusarican.muse.ui.component.FavoriteButton
import com.ibrahimutkusarican.muse.ui.component.GuideFailed
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.RowPlace
import com.ibrahimutkusarican.muse.ui.component.Segment
import com.ibrahimutkusarican.muse.ui.component.SegmentedButtons
import com.ibrahimutkusarican.muse.ui.component.previewArtwork
import com.ibrahimutkusarican.muse.ui.component.skeleton
import com.ibrahimutkusarican.muse.ui.museViewModel
import com.ibrahimutkusarican.muse.ui.resolve
import org.koin.core.parameter.parametersOf

/** [openGuide]: the user came through a Guide button. */
@Composable
fun DetailScreen(id: Long, openGuide: Boolean, contentPadding: PaddingValues) {
    val viewModel = museViewModel<DetailViewModel> { parametersOf(id, openGuide) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isDescriptionOpen by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(viewModel, context) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DetailEffect.ShareArtwork -> context.share(effect.title, effect.url)
                DetailEffect.ShowDescription -> isDescriptionOpen = true
            }
        }
    }
    var mainColor by remember { mutableStateOf<Color?>(null) }
    ArtworkTheme(mainColor) {
        DetailContent(id, state, viewModel::onIntent, onMainColor = { mainColor = it }, contentPadding)
        val description = state.artwork?.description
        if (isDescriptionOpen && description != null) {
            DescriptionSheet(description, onClose = { isDescriptionOpen = false })
        }
    }
}

private fun Context.share(title: String, url: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, title)
        .putExtra(Intent.EXTRA_TEXT, "$title\n$url")
    startActivity(Intent.createChooser(send, null))
}

@Composable
internal fun DetailContent(
    id: Long,
    state: DetailState,
    onIntent: (DetailIntent) -> Unit,
    onMainColor: (Color?) -> Unit,
    contentPadding: PaddingValues,
) {
    val dimens = MuseTheme.dimens
    val artwork = state.artwork
    val content = state.content
    val direction = LocalLayoutDirection.current
    // In landscape the system bar can be at the side.
    val sides = PaddingValues(
        start = contentPadding.calculateStartPadding(direction),
        end = contentPadding.calculateEndPadding(direction),
    )
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(sides)
                .padding(bottom = contentPadding.calculateBottomPadding() + dimens.space24),
        ) {
            if (content is Content.Error) {
                LoadFailed(
                    error = content.error,
                    onRetry = { onIntent(DetailIntent.Retry) },
                    modifier = Modifier.padding(top = contentPadding.calculateTopPadding() + dimens.controlLarge),
                )
            } else {
                // One frame for the skeleton and the image, so that the zoom goes on when the work arrives.
                Box(Modifier.artworkZoom(id, pictureShape)) {
                    if (artwork == null) {
                        Box(Modifier.fillMaxWidth().aspectRatio(PICTURE_RATIO).skeleton(pictureShape))
                    } else {
                        Picture(artwork, onMainColor)
                    }
                }
                if (artwork == null) {
                    TextSkeleton()
                } else {
                    Heart(artwork, state.isFavorite) { onIntent(DetailIntent.ToggleFavorite) }
                    Body(artwork, state, onIntent)
                }
            }
        }
        // Stays in reach while the page scrolls.
        Row(
            modifier = Modifier
                .aboveArtworkZoom()
                .fillMaxWidth()
                .padding(sides)
                .padding(top = contentPadding.calculateTopPadding())
                .padding(horizontal = dimens.space12, vertical = dimens.space8),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RoundButton(R.drawable.ic_arrow_back, stringResource(R.string.back)) { onIntent(DetailIntent.GoBack) }
            if (artwork != null) {
                RoundButton(R.drawable.ic_share, stringResource(R.string.share)) { onIntent(DetailIntent.Share) }
            }
        }
    }
}

@Composable
private fun RoundButton(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(MuseTheme.dimens.touchTarget),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = MuseTheme.colors.background,
            contentColor = MuseTheme.colors.textPrimary,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = label, modifier = Modifier.size(MuseTheme.dimens.icon))
    }
}

@Composable
private fun Picture(artwork: ArtworkUi, onMainColor: (Color?) -> Unit) {
    var loaded by remember { mutableStateOf<coil3.Image?>(null) }
    LaunchedEffect(loaded) { loaded?.let { onMainColor(it.toBitmap().mainColor()) } }
    ArtworkImage(
        url = artwork.detailImageUrl,
        contentDescription = artwork.imageLabel,
        modifier = Modifier.fillMaxWidth().aspectRatio(PICTURE_RATIO).clip(pictureShape),
        canRetry = true,
        placeholderUrl = artwork.gridImageUrl,
        onSuccess = { loaded = it.result.image },
    )
}

/** Half of it lies on the image above. */
@Composable
private fun ColumnScope.Heart(artwork: ArtworkUi, isFavorite: Boolean, onToggle: () -> Unit) {
    val half = MuseTheme.dimens.controlLarge / 2
    FavoriteButton(
        title = artwork.title,
        isFavorite = isFavorite,
        onToggle = onToggle,
        modifier = Modifier
            .align(Alignment.End)
            .padding(end = MuseTheme.dimens.space24)
            .layout { measurable, constraints ->
                val button = measurable.measure(constraints)
                val overlap = half.roundToPx()
                layout(button.width, button.height - overlap) { button.place(0, -overlap) }
            }
            .aboveArtworkZoom(),
        large = true,
    )
}

@Composable
private fun Body(artwork: ArtworkUi, state: DetailState, onIntent: (DetailIntent) -> Unit) {
    val dimens = MuseTheme.dimens
    Column(
        modifier = Modifier.padding(horizontal = dimens.screenMargin),
        verticalArrangement = Arrangement.spacedBy(dimens.space16),
    ) {
        Column {
            Text(
                text = artwork.title,
                modifier = Modifier.semantics { heading() },
                color = MuseTheme.colors.textPrimary,
                style = MuseTheme.typography.titleArtwork,
            )
            if (artwork.subtitle.isNotEmpty()) {
                Text(artwork.subtitle, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.body)
            }
        }
        if (state.guide != GuideState.Hidden) {
            SegmentedButtons(
                segments = listOf(
                    Segment(stringResource(R.string.guide), isAi = true),
                    Segment(stringResource(R.string.detail_details)),
                ),
                selectedIndex = state.tab.ordinal,
                onSelect = { onIntent(DetailIntent.SelectTab(DetailTab.entries[it])) },
                tonal = true,
            )
        }
        when (state.tab) {
            DetailTab.Guide -> GuidePanel(state, onIntent)
            DetailTab.Details -> Details(artwork, state.isGuideNoteVisible) { onIntent(DetailIntent.OpenDescription) }
        }
    }
}

@Composable
private fun ColumnScope.Details(artwork: ArtworkUi, isGuideNoteVisible: Boolean, onOpenDescription: () -> Unit) {
    val dimens = MuseTheme.dimens
    val facts = listOfNotNull(
        artwork.artist?.let { stringResource(R.string.fact_artist) to it },
        artwork.date?.let { stringResource(R.string.fact_date) to it },
        artwork.medium?.let { stringResource(R.string.fact_medium) to it },
        artwork.style?.let { stringResource(R.string.fact_style) to it },
        artwork.place()?.let { stringResource(R.string.fact_gallery) to it },
    )
    Column(verticalArrangement = Arrangement.spacedBy(dimens.segmentGap)) {
        facts.forEachIndexed { index, (label, value) -> FactRow(label, value, place = RowPlace(index, facts.size)) }
    }
    if (artwork.description != null) {
        MuseButton(
            text = stringResource(R.string.description_read),
            onClick = onOpenDescription,
            modifier = Modifier.fillMaxWidth(),
            icon = R.drawable.ic_description,
            large = true,
        )
    }
    if (isGuideNoteVisible) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimens.space8)) {
            Icon(
                painter = painterResource(R.drawable.ic_info),
                contentDescription = null,
                modifier = Modifier.size(dimens.iconSmall),
                tint = MuseTheme.colors.textSecondary,
            )
            Text(
                text = stringResource(R.string.guide_unavailable),
                color = MuseTheme.colors.textSecondary,
                style = MuseTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun ArtworkUi.place(): String? {
    val room = gallery
    return when {
        !isOnView -> room
        room == null -> stringResource(R.string.on_view)
        else -> stringResource(R.string.on_view_in, room)
    }
}

@Composable
private fun LoadFailed(error: UiText, onRetry: () -> Unit, modifier: Modifier) {
    EmptyState(
        title = stringResource(R.string.detail_error_title),
        body = error.resolve(),
        icon = R.drawable.ic_warning,
        modifier = modifier,
    ) {
        MuseButton(stringResource(R.string.try_again), onRetry, icon = R.drawable.ic_refresh, large = true)
    }
}

@Composable
private fun TextSkeleton() {
    val dimens = MuseTheme.dimens
    val label = stringResource(R.string.detail_loading)
    Column(
        modifier = Modifier.padding(top = dimens.space16).semantics { contentDescription = label },
        verticalArrangement = Arrangement.spacedBy(dimens.space16),
    ) {
        for (width in listOf(TITLE_WIDTH, BYLINE_WIDTH)) {
            Box(
                Modifier
                    .padding(horizontal = dimens.screenMargin)
                    .fillMaxWidth(width)
                    .height(dimens.skeletonLine)
                    .skeleton(MuseTheme.shapes.full),
            )
        }
    }
}

/** The museum's own text, with the credit that its license asks for. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DescriptionSheet(description: String, onClose: () -> Unit) {
    val dimens = MuseTheme.dimens
    ModalBottomSheet(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = dimens.space24, end = dimens.space24, bottom = dimens.space24),
            verticalArrangement = Arrangement.spacedBy(dimens.space16),
        ) {
            Text(
                text = stringResource(R.string.description_title),
                modifier = Modifier.semantics { heading() },
                color = MuseTheme.colors.textPrimary,
                style = MuseTheme.typography.titleSection,
            )
            Text(description, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.body)
            Text(
                text = stringResource(R.string.description_credit),
                color = MuseTheme.colors.textSecondary,
                style = MuseTheme.typography.bodySmall,
            )
        }
    }
}

/** Round at the bottom only: the top is the edge of the screen. */
private val pictureShape =
    MuseTheme.shapes.extraExtraLarge.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)

private const val PICTURE_RATIO = 1.3f
private const val TITLE_WIDTH = 0.6f
private const val BYLINE_WIDTH = 0.4f

@Composable
private fun DetailPreview(state: DetailState) = MuseTheme {
    DetailContent(1, state, onIntent = {}, onMainColor = {}, contentPadding = PaddingValues())
}

private val ready = DetailState(artwork = previewArtwork, content = Content.Ready, isFavorite = true)

@ComponentPreviews
@Composable
private fun DetailsPreview() = DetailPreview(ready.copy(guide = GuideState.Idle))

@ComponentPreviews
@Composable
private fun NoGuidePreview() = DetailPreview(ready.copy(isGuideNoteVisible = true))

@ComponentPreviews
@Composable
private fun GuideFailedPreview() =
    DetailPreview(ready.copy(tab = DetailTab.Guide, guide = GuideState.Failed(UiText.GuideFailed)))
