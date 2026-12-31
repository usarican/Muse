package com.ibrahimutkusarican.muse.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.theme.MuseTheme

/** A failed load, so that a broken image can be loaded again when its list is. Goes up with every refresh. */
val LocalImageAttempt = compositionLocalOf { 0 }

/**
 * The photo of a work. If it cannot be loaded, a broken image takes its place. It is tried again with
 * the list around it, and with a button when [canRetry]: not every list can be refreshed.
 *
 * @param url null for a work without a photo, which is not an error.
 * @param placeholderUrl another size of the same photo, shown until [url] is there if it is in memory.
 */
@Composable
fun ArtworkImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    canRetry: Boolean = false,
    placeholderUrl: String? = null,
    onSuccess: ((AsyncImagePainter.State.Success) -> Unit)? = null,
) {
    val attempt = LocalImageAttempt.current
    var isBroken by remember(url) { mutableStateOf(false) }
    val context = LocalContext.current
    val model = remember(context, url, placeholderUrl) {
        ImageRequest.Builder(context).data(url).placeholderMemoryCacheKey(placeholderUrl).build()
    }
    var load by remember(url) { mutableIntStateOf(0) }
    LaunchedEffect(attempt) { if (isBroken) load++ }

    Box(modifier.background(MuseTheme.colors.surfaceContainerLow), contentAlignment = Alignment.Center) {
        key(load) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = Modifier.matchParentSize(),
                onState = { state ->
                    isBroken = state is AsyncImagePainter.State.Error && url != null
                    if (state is AsyncImagePainter.State.Success) onSuccess?.invoke(state)
                },
                contentScale = ContentScale.Crop,
            )
        }
        if (isBroken) BrokenImage(onRetry = if (canRetry) ({ load++ }) else null)
    }
}

@Composable
private fun BrokenImage(onRetry: (() -> Unit)?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(R.drawable.ic_broken_image),
            contentDescription = stringResource(R.string.image_broken),
            modifier = Modifier.size(MuseTheme.dimens.iconLarge),
            tint = MuseTheme.colors.textSecondary,
        )
        if (onRetry != null) {
            MuseButton(stringResource(R.string.try_again), onRetry, style = MuseButtonStyle.Text)
        }
    }
}

@ComponentPreviews
@Composable
private fun BrokenImagePreview() = PreviewSurface {
    BrokenImage(onRetry = null)
    BrokenImage(onRetry = {})
}
