package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** [isAi] turns the segment amber when it is selected: the Guide tab on Detail. */
data class Segment(
    val label: String,
    val isAi: Boolean = false,
)

/**
 * Pick one of a few: the sort order in Favorites, Guide or Details on Detail.
 *
 * @param tonal a lighter selection, for Detail, where the primary button is right below.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedButtons(
    segments: List<Segment>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tonal: Boolean = false,
) {
    val colors = MuseTheme.colors
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(dimens.segmentGap),
    ) {
        segments.forEachIndexed { index, segment ->
            val selected = index == selectedIndex
            ToggleButton(
                checked = selected,
                onCheckedChange = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = dimens.touchTarget)
                    .semantics { role = Role.RadioButton },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    segments.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.textPrimary,
                    checkedContainerColor = when {
                        segment.isAi -> colors.aiFill
                        tonal -> colors.primaryContainer
                        else -> colors.primary
                    },
                    checkedContentColor = when {
                        segment.isAi -> colors.onAi
                        tonal -> colors.onPrimaryContainer
                        else -> colors.onPrimary
                    },
                ),
                contentPadding = PaddingValues(horizontal = dimens.space8, vertical = dimens.space8),
            ) {
                val icon = when {
                    segment.isAi -> R.drawable.ic_auto_awesome
                    selected -> R.drawable.ic_check
                    else -> null
                }
                if (icon != null) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(dimens.iconSmall),
                        tint = if (segment.isAi && !selected) colors.aiText else LocalContentColor.current,
                    )
                    Spacer(Modifier.size(dimens.space8))
                }
                OneLineLabel(segment.label, MuseTheme.typography.labelLarge)
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun SegmentedButtonsPreview() = PreviewSurface {
    val tabs = listOf(Segment("Guide", isAi = true), Segment("Details"))
    SegmentedButtons(listOf(Segment("Recent"), Segment("Artist"), Segment("Date")), selectedIndex = 0, onSelect = {})
    SegmentedButtons(tabs, selectedIndex = 0, onSelect = {}, tonal = true)
    SegmentedButtons(tabs, selectedIndex = 1, onSelect = {}, tonal = true)
}
