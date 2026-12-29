package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * The heart. Its ground follows the artwork on Detail, like the other primary colors.
 *
 * @param title of the work, so that screen readers can tell the hearts of a grid apart.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FavoriteButton(
    title: String,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    val colors = MuseTheme.colors
    val dimens = MuseTheme.dimens
    val label = stringResource(R.string.favorite, title)
    IconToggleButton(
        checked = isFavorite,
        onCheckedChange = { onToggle() },
        modifier = modifier
            .size(if (large) dimens.controlLarge else dimens.touchTarget)
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier
                .size(if (large) dimens.controlLarge else dimens.iconGround)
                .background(
                    color = if (isFavorite) colors.primaryContainer else colors.surfaceContainerHigh,
                    shape = MuseTheme.shapes.favorite,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite),
                contentDescription = null,
                modifier = Modifier.size(if (large) dimens.icon else dimens.iconSmall),
                tint = if (isFavorite) colors.onPrimaryContainer else colors.textPrimary,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun FavoriteButtonPreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8)) {
        FavoriteButton("Nighthawks", isFavorite = true, onToggle = {}, large = true)
        FavoriteButton("Nighthawks", isFavorite = false, onToggle = {}, large = true)
        FavoriteButton("Nighthawks", isFavorite = true, onToggle = {})
        FavoriteButton("Nighthawks", isFavorite = false, onToggle = {})
    }
}
