package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * A label in a place of fixed width, such as a tab. It grows with the text size of the system until
 * the place is full. After that it stays as large as fits, instead of losing its last letters.
 */
@Composable
internal fun OneLineLabel(text: String, style: TextStyle) {
    Text(
        text = text,
        autoSize = TextAutoSize.StepBased(minFontSize = style.fontSize / 2, maxFontSize = style.fontSize),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = style,
    )
}

/**
 * For text beside a button in a `FlowRow`: the least width that is still nice to read. It grows
 * with the text size, so that with large text the button moves below.
 */
@Composable
internal fun Modifier.readableWidth(): Modifier =
    widthIn(min = MuseTheme.dimens.illustration * LocalDensity.current.fontScale)
