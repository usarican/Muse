package com.ibrahimutkusarican.muse.ui.discover

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.navigation.ZoomSource
import com.ibrahimutkusarican.muse.navigation.artworkZoom
import com.ibrahimutkusarican.muse.navigation.openFrom
import com.ibrahimutkusarican.muse.presentation.ArtworkUi
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.ArtworkImage
import com.ibrahimutkusarican.muse.ui.component.ComponentPreviews
import com.ibrahimutkusarican.muse.ui.component.FavoriteButton
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.MuseButtonStyle
import com.ibrahimutkusarican.muse.ui.component.PreviewSurface
import com.ibrahimutkusarican.muse.ui.component.previewArtwork

/** The large card on top of Discover. Its title sits on the image, so it is light in both themes. */
@Composable
internal fun TodaysPick(
    artwork: ArtworkUi,
    isFavorite: Boolean,
    isGuideAvailable: Boolean,
    onOpen: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = MuseTheme.dimens
    val shape = MuseTheme.shapes.extraLargeIncreased
    Box(
        modifier = modifier
            .fillMaxWidth()
            .artworkZoom(artwork.id, shape, ZoomSource.TodaysPick)
            .clip(shape)
            .background(MuseTheme.colors.surfaceContainerLow)
            .clickable(onClick = openFrom(ZoomSource.TodaysPick, onOpen), role = Role.Button),
    ) {
        ArtworkImage(
            url = artwork.detailImageUrl,
            contentDescription = null, // the title and the artist are read with it
            modifier = Modifier.matchParentSize(),
        )
        // Gives the card its shape. With large text the texts below make it taller.
        Spacer(Modifier.fillMaxWidth().aspectRatio(PICK_RATIO))
        OnImage(dark = true) {
            val ground = MuseTheme.colors.background.copy(alpha = PICK_GROUND_ALPHA)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(top = dimens.space48), // room for the label
            ) {
                // The fade ends above the title, so that the texts are readable on a pale work too.
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(dimens.space48)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, ground))),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ground)
                        .padding(start = dimens.space20, end = dimens.space20, bottom = dimens.space20),
                    verticalArrangement = Arrangement.spacedBy(dimens.space4),
                ) {
                    PickTexts(artwork)
                    OnImage(dark = false) {
                        PickActions(
                            title = artwork.title,
                            isFavorite = isFavorite,
                            isGuideAvailable = isGuideAvailable,
                            onOpenGuide = openFrom(ZoomSource.TodaysPick, onOpenGuide),
                            onToggleFavorite = onToggleFavorite,
                        )
                    }
                }
            }
        }
        OnImage(dark = false) { PickLabel(Modifier.padding(dimens.space16)) }
    }
}

/** What sits on an image looks the same in light and dark, because the image does not change either. */
@Composable
private fun OnImage(dark: Boolean, content: @Composable () -> Unit) =
    MuseTheme(darkTheme = dark, reduceMotion = MuseTheme.reduceMotion, content = content)

@Composable
private fun PickLabel(modifier: Modifier) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier
            .background(MuseTheme.colors.background, MuseTheme.shapes.medium)
            .padding(horizontal = dimens.space12, vertical = dimens.space8),
        horizontalArrangement = Arrangement.spacedBy(dimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_sunny),
            contentDescription = null,
            modifier = Modifier.size(dimens.iconSmall),
            tint = MuseTheme.colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.todays_pick),
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun PickTexts(artwork: ArtworkUi) {
    Text(
        text = artwork.title,
        color = MuseTheme.colors.textPrimary,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        style = MuseTheme.typography.titleArtwork,
    )
    if (artwork.subtitle.isNotEmpty()) {
        Text(
            text = artwork.subtitle,
            color = MuseTheme.colors.textPrimary,
            style = MuseTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun PickActions(
    title: String,
    isFavorite: Boolean,
    isGuideAvailable: Boolean,
    onOpenGuide: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Row(
        modifier = Modifier.padding(top = MuseTheme.dimens.space12),
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isGuideAvailable) {
            MuseButton(
                text = stringResource(R.string.guide),
                onClick = onOpenGuide,
                style = MuseButtonStyle.Guide,
                icon = R.drawable.ic_auto_awesome,
                large = true,
            )
        }
        FavoriteButton(title, isFavorite, onToggleFavorite, large = true)
    }
}

/** Width to height, also for its skeleton. */
internal const val PICK_RATIO = 0.85f

/** How much the dark ground behind the texts covers the image. */
internal const val PICK_GROUND_ALPHA = 0.85f

@ComponentPreviews
@Composable
private fun TodaysPickPreview() = PreviewSurface {
    TodaysPick(
        artwork = previewArtwork,
        isFavorite = false,
        isGuideAvailable = true,
        onOpen = {},
        onOpenGuide = {},
        onToggleFavorite = {},
    )
}
