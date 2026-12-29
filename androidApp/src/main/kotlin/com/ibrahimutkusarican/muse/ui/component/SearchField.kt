package com.ibrahimutkusarican.muse.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/**
 * The search field at the top of Search. The caller owns [state], because typed text has to be
 * there at once: sending it through the ViewModel and back would make the cursor jump.
 *
 * @param onBack shows a back arrow instead of the search icon, once there are results.
 */
@Composable
fun SearchField(
    state: TextFieldState,
    placeholder: String,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val colors = MuseTheme.colors
    val style = MuseTheme.typography.body
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        textStyle = style.copy(color = colors.textPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = {
            keyboard?.hide() // the default action of Search leaves it open
            onSearch()
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(colors.primary),
        decorator = { field ->
            SearchFieldFrame(
                onBack = onBack,
                onClear = if (state.text.isEmpty()) null else onClear,
            ) {
                field()
                if (state.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = style,
                    )
                }
            }
        },
    )
}

@Composable
private fun SearchFieldFrame(
    onBack: (() -> Unit)?,
    onClear: (() -> Unit)?,
    content: @Composable BoxScope.() -> Unit,
) {
    val dimens = MuseTheme.dimens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = dimens.controlLarge)
            .background(MuseTheme.colors.surfaceContainerHigh, MuseTheme.shapes.extraLarge)
            .padding(horizontal = dimens.space4),
        horizontalArrangement = Arrangement.spacedBy(dimens.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack == null) {
            Box(Modifier.size(dimens.touchTarget), contentAlignment = Alignment.Center) {
                FieldIcon(R.drawable.ic_search, label = null)
            }
        } else {
            IconButton(onBack) { FieldIcon(R.drawable.ic_arrow_back, stringResource(R.string.back)) }
        }
        Box(Modifier.weight(1f).padding(vertical = dimens.space12), Alignment.CenterStart, content = content)
        if (onClear == null) {
            Spacer(Modifier.size(dimens.space12))
        } else {
            IconButton(onClear) { FieldIcon(R.drawable.ic_close, stringResource(R.string.search_clear)) }
        }
    }
}

@Composable
private fun FieldIcon(@DrawableRes icon: Int, label: String?) {
    Icon(
        painter = painterResource(icon),
        contentDescription = label,
        modifier = Modifier.size(MuseTheme.dimens.icon),
        tint = MuseTheme.colors.textPrimary,
    )
}

@ComponentPreviews
@Composable
private fun SearchFieldPreview() = PreviewSurface {
    SearchField(rememberTextFieldState(), "Describe a painting…", onSearch = {}, onClear = {})
    SearchField(
        state = rememberTextFieldState("calm blue paintings of water"),
        placeholder = "Describe a painting…",
        onSearch = {},
        onClear = {},
        onBack = {},
    )
}
