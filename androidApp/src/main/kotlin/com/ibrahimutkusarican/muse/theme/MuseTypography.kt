package com.ibrahimutkusarican.muse.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ibrahimutkusarican.muse.core.design.AndroidType
import com.ibrahimutkusarican.muse.core.design.TypeToken

// System fonts until T9 adds the Instrument Serif and Roboto Flex files with their licenses.
private val Serif = FontFamily.Serif
private val Sans = FontFamily.SansSerif

internal val MuseTypography = Typography(
    displayLarge = AndroidType.titleLarge.toTextStyle(Serif),
    headlineLarge = AndroidType.titleArtwork.toTextStyle(Serif),
    headlineMedium = AndroidType.titleSection.toTextStyle(Serif),
    bodyLarge = AndroidType.body.toTextStyle(Sans),
    titleMedium = AndroidType.titleMedium.toTextStyle(Sans),
    labelLarge = AndroidType.labelLarge.toTextStyle(Sans),
    labelMedium = AndroidType.labelMedium.toTextStyle(Sans),
)

private fun TypeToken.toTextStyle(font: FontFamily) = TextStyle(
    fontFamily = font,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)
