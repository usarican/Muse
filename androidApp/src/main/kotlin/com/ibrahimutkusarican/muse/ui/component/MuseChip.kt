package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * A tappable word or two: another style of answer, a search to try. [picture] goes in front of the
 * label and may be as large as `iconGround`.
 */
@Composable
fun MuseChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
) {
    val dimens = MuseTheme.dimens
    Surface(
        onClick = onClick,
        modifier = modifier.semantics { role = Role.Button },
        shape = if (picture == null) MuseTheme.shapes.small else MuseTheme.shapes.medium,
        color = Color.Transparent,
        contentColor = MuseTheme.colors.textPrimary,
        border = BorderStroke(dimens.border, MuseTheme.colors.outline),
    ) {
        ChipRow(minHeight = if (picture == null) dimens.chip else dimens.touchTarget) {
            picture?.invoke()
            Text(label, style = MuseTheme.typography.labelLarge)
        }
    }
}

/** One part of a search that the AI understood, such as Color, Blue. Tapping it removes it. */
@Composable
fun UnderstoodChip(
    kind: String,
    value: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val removeLabel = stringResource(R.string.chip_remove, value)
    Surface(
        onClick = onRemove,
        modifier = modifier.semantics {
            role = Role.Button
            contentDescription = "$kind $value. $removeLabel"
        },
        shape = MuseTheme.shapes.small,
        color = MuseTheme.colors.aiContainer,
        contentColor = MuseTheme.colors.onAiContainer,
    ) {
        ChipRow(minHeight = MuseTheme.dimens.chip) {
            Text(
                modifier = Modifier.weight(1f, fill = false), // a long value must not push the icon out
                text = buildAnnotatedString {
                    append(kind)
                    append(" ")
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(value) }
                },
                style = MuseTheme.typography.labelLarge,
            )
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(MuseTheme.dimens.iconSmall),
            )
        }
    }
}

/** Shows the state of the on-device model, such as Ready. Not tappable. */
@Composable
fun AiStatusChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MuseTheme.shapes.small,
        color = MuseTheme.colors.aiContainer,
        contentColor = MuseTheme.colors.onAiContainer,
    ) {
        ChipRow {
            Box(
                Modifier
                    .size(MuseTheme.dimens.space8)
                    .background(MuseTheme.colors.aiText, MuseTheme.shapes.full),
            )
            Text(label, style = MuseTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ChipRow(minHeight: Dp = Dp.Unspecified, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = minHeight)
            .padding(horizontal = MuseTheme.dimens.space12, vertical = MuseTheme.dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@ComponentPreviews
@Composable
private fun MuseChipPreview() = PreviewSurface {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8)) {
        MuseChip("Shorter", onClick = {})
        MuseChip("Go deeper", onClick = {})
        MuseChip("calm blue water", onClick = {}, picture = {
            Box(
                Modifier
                    .size(MuseTheme.dimens.space32)
                    .background(MuseTheme.colors.primary, MuseTheme.shapes.full),
            )
        })
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MuseTheme.dimens.space8)) {
        UnderstoodChip("Color", "Blue", onRemove = {})
        UnderstoodChip("Mood", "Calm", onRemove = {})
    }
    AiStatusChip("Ready")
}
