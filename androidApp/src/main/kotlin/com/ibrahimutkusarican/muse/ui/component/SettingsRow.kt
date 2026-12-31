package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** Place of a row in its group, for the corners. */
@Immutable
data class RowPlace(val index: Int, val count: Int) {
    companion object {
        val Single = RowPlace(index = 0, count = 1)
    }
}

/** Title above a group of rows. */
@Composable
fun SettingsHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(horizontal = MuseTheme.dimens.space16, vertical = MuseTheme.dimens.space8)
            .semantics { heading() },
        color = MuseTheme.colors.primary,
        style = MuseTheme.typography.labelLarge,
    )
}

/**
 * One row of a group. Put `segmentGap` between the rows. Without [onClick] it only shows something.
 *
 * @param button goes at the end, and moves below the title when large text leaves no room.
 */
@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    place: RowPlace = RowPlace.Single,
    supporting: String? = null,
    @DrawableRes icon: Int? = null,
    onClick: (() -> Unit)? = null,
    button: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val click = if (onClick == null) {
        Modifier.semantics(mergeDescendants = true) {} // title and value are read together
    } else {
        Modifier.clickable(onClick = onClick, role = Role.Button)
    }
    val leading = @Composable { if (icon != null) RowIcon(icon) }
    if (button == null) {
        RowLayout(title, supporting, modifier.rowGround(place).then(click), leading, trailing)
    } else {
        FlowRow(
            modifier = modifier.rowGround(place),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            RowLayout(title, supporting, Modifier.weight(1f).readableWidth().then(click), leading, trailing)
            Box(
                Modifier.padding(horizontal = MuseTheme.dimens.space12, vertical = MuseTheme.dimens.space8),
            ) { button() }
        }
    }
}

/** A row that turns something on or off. [isAi] makes the switch amber. */
@Composable
fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    place: RowPlace = RowPlace.Single,
    supporting: String? = null,
    enabled: Boolean = true,
    isAi: Boolean = false,
) {
    val colors = MuseTheme.colors
    val toggle = Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    RowLayout(
        title = title,
        supporting = supporting,
        modifier = modifier.rowGround(place).then(toggle),
        leading = { if (isAi) AiBadge() },
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null, // the whole row is the switch
                enabled = enabled,
                thumbContent = {
                    if (checked) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize),
                        )
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = if (isAi) colors.onTertiary else colors.onPrimary,
                    checkedTrackColor = if (isAi) colors.aiText else colors.primary,
                    checkedIconColor = if (isAi) colors.aiText else colors.primary,
                ),
            )
        },
    )
}

/** Trailing icon of a row that opens another screen, or a web page when [isExternal]. */
@Composable
fun RowArrow(isExternal: Boolean = false) =
    RowIcon(if (isExternal) R.drawable.ic_open_in_new else R.drawable.ic_chevron_right)

/** Short trailing text of a row, such as the version. For text of any length there is [FactRow]. */
@Composable
fun RowValue(text: String) {
    Text(
        text = text,
        color = MuseTheme.colors.textSecondary,
        textAlign = TextAlign.End,
        style = MuseTheme.typography.body,
    )
}

/** One fact about a work on Detail, such as Medium. A long [value] takes more lines. */
@Composable
fun FactRow(label: String, value: String, modifier: Modifier = Modifier, place: RowPlace = RowPlace.Single) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier
            .rowGround(place)
            .heightIn(min = dimens.touchTarget)
            .padding(horizontal = dimens.space16, vertical = dimens.space12)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(dimens.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = MuseTheme.colors.textSecondary,
            style = MuseTheme.typography.bodyMedium,
        )
        Text(
            text = value,
            modifier = Modifier.weight(2f),
            color = MuseTheme.colors.textPrimary,
            textAlign = TextAlign.End,
            style = MuseTheme.typography.body,
        )
    }
}

@Composable
private fun Modifier.rowGround(place: RowPlace) = this
    .fillMaxWidth()
    .clip(MuseTheme.shapes.segment(place.index, place.count))
    .background(MuseTheme.colors.surfaceContainer)

@Composable
private fun RowLayout(
    title: String,
    supporting: String?,
    modifier: Modifier,
    leading: @Composable () -> Unit,
    trailing: @Composable () -> Unit,
) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = modifier
            .heightIn(min = dimens.controlLarge)
            .padding(horizontal = dimens.space16, vertical = dimens.space12),
        horizontalArrangement = Arrangement.spacedBy(dimens.space16),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(title, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.body)
            if (supporting != null) {
                Text(supporting, color = MuseTheme.colors.textSecondary, style = MuseTheme.typography.bodyMedium)
            }
        }
        trailing()
    }
}

@Composable
private fun RowIcon(@DrawableRes icon: Int) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(MuseTheme.dimens.icon),
        tint = MuseTheme.colors.textSecondary,
    )
}

@Composable
private fun AiBadge() {
    Box(
        modifier = Modifier
            .size(MuseTheme.dimens.space32)
            .background(MuseTheme.colors.aiFill, MuseTheme.shapes.full),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_auto_awesome),
            contentDescription = null,
            modifier = Modifier.size(MuseTheme.dimens.iconSmall),
            tint = MuseTheme.colors.onAi,
        )
    }
}

@ComponentPreviews
@Composable
private fun SettingsRowPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.segmentGap)) {
        SettingsHeader("Appearance")
        SettingsRow(
            title = "Theme",
            supporting = "Light · colors from the artwork",
            icon = R.drawable.ic_palette,
            onClick = {},
            trailing = { RowArrow() },
        )
        SettingsHeader("On-device Guide")
        SettingsSwitchRow(
            title = "Guide and smart search",
            checked = true,
            onCheckedChange = {},
            place = RowPlace(0, 2),
            supporting = "Gemini Nano, on this phone",
            isAi = true,
        )
        SettingsRow("Model", place = RowPlace(1, 2), trailing = { AiStatusChip("Ready") })
        SettingsHeader("Storage")
        SettingsRow("Cached artworks", supporting = "42 MB", icon = R.drawable.ic_image, button = {
            MuseButton("Clear cache", onClick = {}, style = MuseButtonStyle.Outlined)
        })
        SettingsHeader("About")
        SettingsRow(
            title = "Source code on GitHub",
            place = RowPlace(0, 2),
            onClick = {},
            trailing = { RowArrow(isExternal = true) },
        )
        SettingsRow("Version", place = RowPlace(1, 2), trailing = { RowValue("1.0.0") })
    }
}

@ComponentPreviews
@Composable
private fun FactRowPreview() = PreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(MuseTheme.dimens.segmentGap)) {
        FactRow("Artist", "Vincent van Gogh", place = RowPlace(0, 3))
        FactRow("Medium", "Oil on canvas, mounted on panel, in the original frame", place = RowPlace(1, 3))
        FactRow("Style", "Post-Impressionism", place = RowPlace(2, 3))
    }
}
