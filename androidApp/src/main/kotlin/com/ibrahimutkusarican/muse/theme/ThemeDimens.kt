package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.Shapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.ibrahimutkusarican.muse.core.design.AndroidDimens
import com.ibrahimutkusarican.muse.core.design.AndroidRadius
import com.ibrahimutkusarican.muse.core.design.Spacing

/** Gaps and sizes in dp. What each one is for is written in `core:design`. */
object ThemeDimens {
    val screenMargin = AndroidDimens.screenMargin.dp
    val touchTarget = AndroidDimens.touchTarget.dp

    val iconSmall = AndroidDimens.iconSmall.dp
    val icon = AndroidDimens.icon.dp
    val iconLarge = AndroidDimens.iconLarge.dp
    val iconGround = AndroidDimens.iconGround.dp
    val chip = AndroidDimens.chip.dp
    val controlLarge = AndroidDimens.controlLarge.dp
    val loadingIndicator = AndroidDimens.loadingIndicator.dp
    val illustration = AndroidDimens.illustration.dp
    val border = AndroidDimens.border.dp
    val segmentGap = AndroidDimens.segmentGap.dp
    val caret = AndroidDimens.caret.dp
    val skeletonLine = AndroidDimens.skeletonLine.dp

    val space4 = Spacing.space4.dp
    val space8 = Spacing.space8.dp
    val space12 = Spacing.space12.dp
    val space16 = Spacing.space16.dp
    val space20 = Spacing.space20.dp
    val space24 = Spacing.space24.dp
    val space32 = Spacing.space32.dp
    val space48 = Spacing.space48.dp
}

/** Corners from `core:design`, and the two Material shapes the design uses. */
object ThemeShapes {
    val extraSmall = rounded(AndroidRadius.extraSmall)
    val small = rounded(AndroidRadius.small)
    val medium = rounded(AndroidRadius.medium)
    val large = rounded(AndroidRadius.large)
    val largeIncreased = rounded(AndroidRadius.largeIncreased)
    val extraLarge = rounded(AndroidRadius.extraLarge)
    val extraLargeIncreased = rounded(AndroidRadius.extraLargeIncreased)
    val extraExtraLarge = rounded(AndroidRadius.extraExtraLarge)
    val full = rounded(AndroidRadius.full)

    /** Left column of the grid: large corners at the top start and the bottom end. */
    val artworkTile = artworkTile(topStart = AndroidRadius.artworkTile, topEnd = AndroidRadius.medium)

    /** Right column of the grid. */
    val artworkTileMirrored = artworkTile(topStart = AndroidRadius.medium, topEnd = AndroidRadius.artworkTile)

    /** Ground of the heart. */
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    val favorite: Shape
        @Composable get() = MaterialShapes.Cookie12Sided.toShape()

    /** Ground of the empty-state icon. */
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    val illustration: Shape
        @Composable get() = MaterialShapes.Flower.toShape()

    /** One part of a vertical group: round at the ends of the group, almost square between parts. */
    fun segment(index: Int, count: Int): Shape {
        val outer = AndroidRadius.largeIncreased.dp
        val inner = AndroidRadius.extraSmall.dp
        val top = if (index == 0) outer else inner
        val bottom = if (index == count - 1) outer else inner
        return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
    }
}

/** The same corners for Material's own components. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MaterialShapeScale = Shapes(
    extraSmall = ThemeShapes.extraSmall,
    small = ThemeShapes.small,
    medium = ThemeShapes.medium,
    large = ThemeShapes.large,
    largeIncreased = ThemeShapes.largeIncreased,
    extraLarge = ThemeShapes.extraLarge,
    extraLargeIncreased = ThemeShapes.extraLargeIncreased,
    extraExtraLarge = ThemeShapes.extraExtraLarge,
)

private fun rounded(radius: Double) = RoundedCornerShape(radius.dp)

private fun artworkTile(topStart: Double, topEnd: Double) = RoundedCornerShape(
    topStart = topStart.dp,
    topEnd = topEnd.dp,
    bottomEnd = topStart.dp,
    bottomStart = topEnd.dp,
)
