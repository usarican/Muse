package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Marks AI content: a sparkle and where the text comes from, such as "On device · Gemini Nano". */
@Composable
fun AiProvenance(label: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_auto_awesome),
            contentDescription = null,
            modifier = Modifier.size(MuseTheme.dimens.iconSmall),
            tint = MuseTheme.colors.aiText,
        )
        Text(label, color = MuseTheme.colors.aiText, style = MuseTheme.typography.labelMedium)
    }
}

/**
 * The amber card around everything the Guide says. What is inside depends on its state:
 * [GuideAnswer], [GuidePreparing] or [GuideFailed].
 *
 * @param onStop shows the stop button. Set it only while an answer is being written.
 */
@Composable
fun GuideCard(
    provenance: String,
    modifier: Modifier = Modifier,
    onStop: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimens = MuseTheme.dimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MuseTheme.colors.guideSurface, MuseTheme.shapes.extraLarge)
            .padding(dimens.space20),
        verticalArrangement = Arrangement.spacedBy(dimens.space12),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimens.space8),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AiProvenance(provenance, Modifier.weight(1f))
            if (onStop != null) StopButton(onStop)
        }
        content()
    }
}

@Composable
private fun StopButton(onStop: () -> Unit) {
    IconButton(onClick = onStop, modifier = Modifier.size(MuseTheme.dimens.touchTarget)) {
        Box(
            modifier = Modifier
                .size(MuseTheme.dimens.iconGround)
                .background(MuseTheme.colors.aiFill, MuseTheme.shapes.full),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_stop_filled),
                contentDescription = stringResource(R.string.guide_stop),
                modifier = Modifier.size(MuseTheme.dimens.iconSmall),
                tint = MuseTheme.colors.onAi,
            )
        }
    }
}

/**
 * The answer, while it is written and after.
 *
 * @param basedOn which facts of the museum's record were used.
 * @param styles other ways to answer, such as Shorter. [onStyle] gets the index.
 */
@Composable
fun ColumnScope.GuideAnswer(
    text: String,
    isStreaming: Boolean,
    basedOn: String,
    styles: List<String>,
    onStyle: (Int) -> Unit,
) {
    StreamingText(text, isStreaming)
    Text(basedOn, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodySmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8)) {
        styles.forEachIndexed { index, style -> MuseChip(style, onClick = { onStyle(index) }) }
    }
}

/** Text with a caret behind the last letter while [isStreaming]. */
@Composable
private fun StreamingText(text: String, isStreaming: Boolean) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val caretColor = MuseTheme.colors.aiText
    val caretWidth = MuseTheme.dimens.caret
    val caretAlpha = if (isStreaming) caretAlpha() else null
    Text(
        text = text,
        modifier = Modifier
            // Announced once, when it is complete: not at every new word.
            .semantics { if (!isStreaming) liveRegion = LiveRegionMode.Polite }
            .drawWithContent {
                drawContent()
                val end = layout ?: return@drawWithContent
                if (caretAlpha == null) return@drawWithContent
                val line = end.getCursorRect(end.layoutInput.text.length)
                drawRect(
                    color = caretColor,
                    topLeft = Offset(line.left + caretWidth.toPx(), line.top),
                    size = Size(caretWidth.toPx(), line.height),
                    alpha = caretAlpha.value,
                )
            },
        color = MuseTheme.colors.textPrimary,
        onTextLayout = { layout = it },
        style = MuseTheme.typography.body,
    )
}

/** Blinks, or stays on under reduced motion. */
@Composable
private fun caretAlpha(): State<Float> {
    if (MuseTheme.reduceMotion) return remember { mutableFloatStateOf(1f) }
    return rememberInfiniteTransition(label = "caret").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(CARET_MILLIS), RepeatMode.Reverse),
        label = "caret",
    )
}

/** The model is being downloaded. [progress] goes from 0 to 1, or is null when it is not known. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ColumnScope.GuidePreparing(message: String, progress: Float?) {
    Text(message, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.body)
    val color = MuseTheme.colors.aiText
    val track = MuseTheme.colors.aiFill
    val wave = if (MuseTheme.reduceMotion) 0f else 1f // a flat line does not move
    if (progress == null) {
        LinearWavyProgressIndicator(Modifier.fillMaxWidth(), color = color, trackColor = track, amplitude = wave)
    } else {
        LinearWavyProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = track,
            amplitude = { wave },
        )
    }
}

/** The Guide could not answer. The rest of the screen still works. */
@Composable
fun ColumnScope.GuideFailed(title: String, body: String, retryLabel: String, onRetry: () -> Unit) {
    Text(
        text = title,
        modifier = Modifier.semantics { heading() },
        color = MuseTheme.colors.textPrimary,
        style = MuseTheme.typography.titleSection,
    )
    Text(body, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.body)
    MuseButton(retryLabel, onRetry, style = MuseButtonStyle.Guide, icon = R.drawable.ic_refresh)
}

private const val CARET_MILLIS = 500

@ComponentPreviews
@Composable
private fun GuideCardPreview() = PreviewSurface {
    GuideCard("On device · Gemini Nano", onStop = {}) {
        GuideAnswer(
            text = "Van Gogh painted his bedroom in the Yellow House in Arles three times. " +
                "This 1889 version keeps the flat, bright color of the first: blue-violet walls, " +
                "a red blanket, a floor that tilts toward you",
            isStreaming = true,
            basedOn = "Based on the museum’s record: title, date, medium, description.",
            styles = listOf("Shorter", "Go deeper", "For kids"),
            onStyle = {},
        )
    }
}

@ComponentPreviews
@Composable
private fun GuideCardOtherStatesPreview() = PreviewSurface {
    GuideCard("On device · Gemini Nano") {
        GuidePreparing("Getting the Guide ready. This happens once.", progress = 0.4f)
    }
    GuideCard("On device · Gemini Nano") {
        GuideFailed(
            title = "The Guide lost its thread",
            body = "It couldn’t finish this answer on your phone. Nothing is wrong with your connection.",
            retryLabel = "Try again",
            onRetry = {},
        )
    }
}
