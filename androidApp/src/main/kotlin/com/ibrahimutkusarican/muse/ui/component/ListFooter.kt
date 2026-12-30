package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** The end of a paged list. There is one for each state of `Footer` that shows something. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingFooter(label: String, modifier: Modifier = Modifier) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimens.space16)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(dimens.space12, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val size = Modifier.size(dimens.loadingIndicator)
        if (MuseTheme.reduceMotion) {
            // A still shape. Its "0 percent" would be wrong, and the label says enough.
            LoadingIndicator({ 0f }, size.clearAndSetSemantics {}, color = MuseTheme.colors.primary)
        } else {
            LoadingIndicator(size, color = MuseTheme.colors.primary)
        }
        Text(label, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodyMedium)
    }
}

/** The next page failed. The works above stay where they are. */
@Composable
fun ErrorFooter(
    title: String,
    supporting: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FooterCard(ground = MuseTheme.colors.surfaceContainer, retryLabel, onRetry, modifier) {
        IconGround(
            icon = R.drawable.ic_warning,
            ground = MuseTheme.colors.errorContainer,
            tint = MuseTheme.colors.error,
        )
        TitleAndSupporting(title, supporting, Modifier.weight(1f))
    }
}

/** Everything saved on the phone has been shown, and there is no connection for more. */
@Composable
fun OfflineFooter(
    title: String,
    supporting: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FooterCard(ground = MuseTheme.colors.surfaceContainerLow, retryLabel, onRetry, modifier) {
        Column(Modifier.weight(1f)) {
            Text(title, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.titleSection)
            Text(supporting, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodyMedium)
        }
    }
}

/** The last work of the collection. */
@Composable
fun EndFooter(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        modifier = modifier.fillMaxWidth().padding(MuseTheme.dimens.space24),
        color = MuseTheme.colors.textSecondary,
        textAlign = TextAlign.Center,
        style = MuseTheme.typography.bodyMedium,
    )
}

@Composable
private fun FooterCard(
    ground: Color,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier,
    message: @Composable RowScope.() -> Unit,
) {
    val dimens = MuseTheme.dimens
    // The button moves below the message when large text leaves no room beside it.
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .background(ground, MuseTheme.shapes.extraLarge)
            .padding(dimens.space16),
        horizontalArrangement = Arrangement.spacedBy(dimens.space12),
        verticalArrangement = Arrangement.spacedBy(dimens.space12),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).readableWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.space12),
            verticalAlignment = Alignment.CenterVertically,
            content = message,
        )
        MuseButton(retryLabel, onRetry, style = MuseButtonStyle.Tonal)
    }
}

@ComponentPreviews
@Composable
private fun ListFooterPreview() = PreviewSurface {
    LoadingFooter("Loading page 2")
    ErrorFooter("Page 3 timed out", "Your place in the list is kept.", retryLabel = "Retry", onRetry = {})
    OfflineFooter(
        "Connect to load more",
        "That’s everything saved on this phone.",
        retryLabel = "Try again",
        onRetry = {},
    )
    EndFooter("You’ve seen it all")
}
