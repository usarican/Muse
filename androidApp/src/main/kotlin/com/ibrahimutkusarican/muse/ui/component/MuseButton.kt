package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

enum class MuseButtonStyle {
    /** The main action of a screen. */
    Filled,

    /** An action inside a card or a list, such as Retry. */
    Tonal,

    /** A quiet action in a row, such as Clear cache. */
    Outlined,

    /** The second choice under a filled button. */
    Text,

    /** Amber: only for what the on-device AI does. */
    Guide,
}

/** A button with one short label. [large] is for the one main action of a screen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: MuseButtonStyle = MuseButtonStyle.Filled,
    @DrawableRes icon: Int? = null,
    large: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = MuseTheme.colors
    val dimens = MuseTheme.dimens
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapes(),
        modifier = modifier.heightIn(min = if (large) dimens.controlLarge else dimens.touchTarget),
        enabled = enabled,
        colors = when (style) {
            MuseButtonStyle.Filled -> ButtonDefaults.buttonColors(colors.primary, colors.onPrimary)
            MuseButtonStyle.Tonal -> ButtonDefaults.buttonColors(colors.primaryContainer, colors.onPrimaryContainer)
            MuseButtonStyle.Outlined, MuseButtonStyle.Text -> ButtonDefaults.textButtonColors(
                contentColor = colors.primary,
            )
            MuseButtonStyle.Guide -> ButtonDefaults.buttonColors(colors.aiFill, colors.onAi)
        },
        border = if (style == MuseButtonStyle.Outlined) BorderStroke(dimens.border, colors.outline) else null,
        contentPadding = PaddingValues(
            horizontal = if (style == MuseButtonStyle.Text) dimens.space12 else dimens.space20,
            vertical = dimens.space8,
        ),
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(dimens.iconSmall))
            Spacer(Modifier.size(dimens.space8))
        }
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = if (large) MuseTheme.typography.titleMedium else MuseTheme.typography.labelLarge,
        )
    }
}

@ComponentPreviews
@Composable
private fun MuseButtonPreview() = PreviewSurface {
    MuseButton("Try again", onClick = {}, icon = R.drawable.ic_refresh, large = true)
    MuseButton("Retry", onClick = {}, style = MuseButtonStyle.Tonal)
    MuseButton("Clear cache", onClick = {}, style = MuseButtonStyle.Outlined)
    MuseButton("Search by keywords instead", onClick = {}, style = MuseButtonStyle.Text)
    MuseButton("Guide", onClick = {}, style = MuseButtonStyle.Guide, icon = R.drawable.ic_auto_awesome)
    MuseButton("Not available", onClick = {}, enabled = false)
}
