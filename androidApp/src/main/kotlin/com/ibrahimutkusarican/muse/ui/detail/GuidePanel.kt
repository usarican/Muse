package com.ibrahimutkusarican.muse.ui.detail

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.ai.GuideStyle
import com.ibrahimutkusarican.muse.presentation.detail.DetailIntent
import com.ibrahimutkusarican.muse.presentation.detail.DetailState
import com.ibrahimutkusarican.muse.presentation.detail.GuideSource
import com.ibrahimutkusarican.muse.presentation.detail.GuideState
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.GuideAnswer
import com.ibrahimutkusarican.muse.ui.component.GuideCard
import com.ibrahimutkusarican.muse.ui.component.GuideFailed
import com.ibrahimutkusarican.muse.ui.component.GuidePreparing
import com.ibrahimutkusarican.muse.ui.component.MuseButton
import com.ibrahimutkusarican.muse.ui.component.MuseButtonStyle
import com.ibrahimutkusarican.muse.ui.component.RowArrow
import com.ibrahimutkusarican.muse.ui.component.SettingsRow
import com.ibrahimutkusarican.muse.ui.resolve

/** What the Guide tab shows. */
@Composable
internal fun ColumnScope.GuidePanel(state: DetailState, onIntent: (DetailIntent) -> Unit) {
    val guide = state.guide
    GuideCard(
        provenance = stringResource(
            if (state.isDemoGuide) R.string.guide_provenance_demo else R.string.guide_provenance,
        ),
        onStop = if (guide is GuideState.Streaming) ({ onIntent(DetailIntent.StopGuide) }) else null,
    ) {
        when (guide) {
            GuideState.Hidden -> Unit // there is no Guide tab then
            GuideState.Idle -> {
                Text(
                    text = stringResource(R.string.guide_idle),
                    color = MuseTheme.colors.textPrimary,
                    style = MuseTheme.typography.body,
                )
                MuseButton(
                    text = stringResource(R.string.guide_start),
                    onClick = { onIntent(DetailIntent.RetryGuide) },
                    style = MuseButtonStyle.Guide,
                )
            }
            is GuideState.Preparing -> GuidePreparing(stringResource(R.string.guide_preparing), guide.progress)
            is GuideState.Streaming -> Answer(guide.text, isStreaming = true, state.guideSources, onIntent)
            is GuideState.Done -> Answer(guide.text, isStreaming = false, state.guideSources, onIntent)
            is GuideState.Failed -> GuideFailed(
                title = stringResource(R.string.guide_failed_title),
                body = guide.error.resolve(),
                retryLabel = stringResource(R.string.try_again),
                onRetry = { onIntent(DetailIntent.RetryGuide) },
            )
        }
    }
    if (guide is GuideState.Failed && state.artwork?.description != null) {
        SettingsRow(
            title = stringResource(R.string.description_read),
            icon = R.drawable.ic_description,
            onClick = { onIntent(DetailIntent.OpenDescription) },
            trailing = { RowArrow() },
        )
    }
}

@Composable
private fun ColumnScope.Answer(
    text: String,
    isStreaming: Boolean,
    sources: List<GuideSource>,
    onIntent: (DetailIntent) -> Unit,
) {
    val sourceNames = sources.map { stringResource(it.label) }
    GuideAnswer(
        text = text,
        isStreaming = isStreaming,
        basedOn = stringResource(R.string.guide_based_on, sourceNames.joinToString()),
        styles = offeredStyles.map { (_, label) -> stringResource(label) },
        onStyle = { onIntent(DetailIntent.ChangeStyle(offeredStyles[it].first)) },
    )
}

private val offeredStyles = listOf(
    GuideStyle.Shorter to R.string.style_shorter,
    GuideStyle.Deeper to R.string.style_deeper,
    GuideStyle.Kids to R.string.style_kids,
)

private val GuideSource.label: Int
    get() = when (this) {
        GuideSource.Title -> R.string.source_title
        GuideSource.Artist -> R.string.source_artist
        GuideSource.Date -> R.string.source_date
        GuideSource.Medium -> R.string.source_medium
        GuideSource.Style -> R.string.source_style
        GuideSource.Description -> R.string.source_description
    }
