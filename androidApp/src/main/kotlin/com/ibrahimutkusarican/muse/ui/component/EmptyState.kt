package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * Fills a screen that has nothing to show: an error, no results, no favorites yet.
 * An error always gets a retry button in [actions].
 *
 * @param highlighted blue ground when the person can do something about it, gray when not.
 */
@Composable
fun EmptyState(
    title: String,
    body: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    highlighted: Boolean = true,
    actions: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = MuseTheme.colors
    val dimens = MuseTheme.dimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.space16, vertical = dimens.space48),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.space8),
    ) {
        Box(
            modifier = Modifier
                .size(dimens.illustration)
                .background(
                    color = if (highlighted) colors.primaryContainer else colors.surfaceContainerHigh,
                    shape = MuseTheme.shapes.illustration,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(dimens.iconLarge),
                tint = if (highlighted) colors.onPrimaryContainer else colors.textSecondary,
            )
        }
        Text(
            text = title,
            modifier = Modifier.padding(top = dimens.space16).semantics { heading() },
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            style = MuseTheme.typography.titleSection,
        )
        Text(
            text = body,
            modifier = Modifier.padding(bottom = dimens.space16),
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            style = MuseTheme.typography.body,
        )
        actions()
    }
}

@ComponentPreviews
@Composable
private fun EmptyStatePreview() = PreviewSurface {
    EmptyState(
        title = "Nothing on the walls yet",
        body = "You’re offline. Connect once to fill the gallery; after that, saved works open anywhere.",
        icon = R.drawable.ic_cloud_off,
    ) {
        MuseButton("Try again", onClick = {}, icon = R.drawable.ic_refresh, large = true)
    }
}

@ComponentPreviews
@Composable
private fun EmptyStateNoResultsPreview() = PreviewSurface {
    EmptyState(
        title = "Nothing matches all three",
        body = "Neon pink is rare in a collection this old. Remove a filter to widen the search.",
        icon = R.drawable.ic_search,
        highlighted = false,
    ) {
        MuseButton(
            "Remove “Neon pink”",
            onClick = {},
            style = MuseButtonStyle.Tonal,
            icon = R.drawable.ic_close,
            large = true,
        )
        MuseButton("Search by keywords instead", onClick = {}, style = MuseButtonStyle.Text)
    }
}
