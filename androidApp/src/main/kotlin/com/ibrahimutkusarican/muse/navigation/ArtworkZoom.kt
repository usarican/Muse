package com.ibrahimutkusarican.muse.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.ibrahimutkusarican.muse.theme.MuseTheme
import com.ibrahimutkusarican.muse.ui.component.MuseTab

/** Where a work can be opened. Today's pick can also be in the grid below it, and only the one that was tapped grows. */
enum class ZoomSource { Tile, TodaysPick }

/** Lets the image of a work grow into its Detail screen, and shrink on the way back. One for each tab. */
@OptIn(ExperimentalSharedTransitionApi::class)
class ArtworkZoom(internal val scope: SharedTransitionScope, private val tab: MuseTab) {

    internal var source by mutableStateOf(ZoomSource.Tile)
        private set

    internal fun openedFrom(source: ZoomSource) {
        this.source = source
    }

    /** Detail is always an end. A work that shows twice has one more: where it was tapped. */
    internal fun isEnd(source: ZoomSource?) = source == null || source == this.source

    // The same work can be in two tabs, and it must not fly between them.
    internal fun key(id: Long) = "artwork-$tab-$id"
}

/** Null in previews, where nothing zooms. */
val LocalArtworkZoom = compositionLocalOf<ArtworkZoom?> { null }

/** Calls [onOpen], after noting that the zoom starts at [source]. */
@Composable
fun openFrom(source: ZoomSource, onOpen: () -> Unit): () -> Unit {
    val zoom = LocalArtworkZoom.current
    return {
        zoom?.openedFrom(source)
        onOpen()
    }
}

/**
 * One end of the zoom of the work [id]. [source] is null on Detail.
 * Does nothing when the person turned animations off.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.artworkZoom(id: Long, shape: Shape, source: ZoomSource? = null): Modifier {
    val zoom = LocalArtworkZoom.current
    if (zoom == null || MuseTheme.reduceMotion || !zoom.isEnd(source)) return this
    return with(zoom.scope) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(zoom.key(id)),
            animatedVisibilityScope = LocalNavAnimatedContentScope.current,
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}

/** For the controls on the image of Detail: the growing image is drawn over the screen, and they stay above it. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.aboveArtworkZoom(): Modifier {
    val zoom = LocalArtworkZoom.current
    if (zoom == null || MuseTheme.reduceMotion) return this
    return with(zoom.scope) {
        with(LocalNavAnimatedContentScope.current) {
            renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f).animateEnterExit(fadeIn(), fadeOut())
        }
    }
}
