package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.ibrahimutkusarican.muse.core.design.AndroidDimens
import com.ibrahimutkusarican.muse.core.design.AndroidRadius
import com.ibrahimutkusarican.muse.core.design.Spacing

/** Gaps and sizes in dp. What each one is for is written in `core:design`. */
object ThemeDimens {
    val screenMargin = AndroidDimens.screenMargin.dp
    val touchTarget = AndroidDimens.touchTarget.dp

    val space4 = Spacing.space4.dp
    val space8 = Spacing.space8.dp
    val space12 = Spacing.space12.dp
    val space16 = Spacing.space16.dp
    val space20 = Spacing.space20.dp
    val space24 = Spacing.space24.dp
    val space32 = Spacing.space32.dp
    val space48 = Spacing.space48.dp
}

/** Material's shape scale with our corners, for our components and for Material's. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val ThemeShapes = Shapes(
    extraSmall = RoundedCornerShape(AndroidRadius.extraSmall.dp),
    small = RoundedCornerShape(AndroidRadius.small.dp),
    medium = RoundedCornerShape(AndroidRadius.medium.dp),
    large = RoundedCornerShape(AndroidRadius.large.dp),
    largeIncreased = RoundedCornerShape(AndroidRadius.largeIncreased.dp),
    extraLarge = RoundedCornerShape(AndroidRadius.extraLarge.dp),
    extraLargeIncreased = RoundedCornerShape(AndroidRadius.extraLargeIncreased.dp),
    extraExtraLarge = RoundedCornerShape(AndroidRadius.extraExtraLarge.dp),
)
