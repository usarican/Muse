package com.ibrahimutkusarican.muse.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.ibrahimutkusarican.muse.core.design.AndroidRadius

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val MuseShapes = Shapes(
    extraSmall = RoundedCornerShape(AndroidRadius.extraSmall.dp),
    small = RoundedCornerShape(AndroidRadius.small.dp),
    medium = RoundedCornerShape(AndroidRadius.medium.dp),
    large = RoundedCornerShape(AndroidRadius.large.dp),
    largeIncreased = RoundedCornerShape(AndroidRadius.largeIncreased.dp),
    extraLarge = RoundedCornerShape(AndroidRadius.extraLarge.dp),
    extraLargeIncreased = RoundedCornerShape(AndroidRadius.extraLargeIncreased.dp),
    extraExtraLarge = RoundedCornerShape(AndroidRadius.extraExtraLarge.dp),
)
