package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** A calm message above content that is still there, such as "Offline · showing saved works". */
@Composable
fun Banner(
    title: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    supporting: String? = null,
) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MuseTheme.colors.surfaceContainerHigh, MuseTheme.shapes.largeIncreased)
            .padding(horizontal = dimens.space16, vertical = dimens.space12)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(dimens.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconGround(icon, ground = MuseTheme.colors.background, tint = MuseTheme.colors.textPrimary)
        TitleAndSupporting(title, supporting)
    }
}

/** The square with round corners behind the icon of a banner or footer. */
@Composable
internal fun IconGround(@DrawableRes icon: Int, ground: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(MuseTheme.dimens.iconGround)
            .background(ground, MuseTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(MuseTheme.dimens.icon),
            tint = tint,
        )
    }
}

@Composable
internal fun TitleAndSupporting(title: String, supporting: String?, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(title, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.titleMedium)
        if (supporting != null) {
            Text(supporting, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodyMedium)
        }
    }
}

@ComponentPreviews
@Composable
private fun BannerPreview() = PreviewSurface {
    Banner(
        title = "Offline · showing saved works",
        icon = R.drawable.ic_cloud_off,
        supporting = "New works load when you’re back online",
    )
    Banner(title = "Showing works saved 2 h ago", icon = R.drawable.ic_schedule)
}
