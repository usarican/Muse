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

/** [AndroidType] as Compose text styles. What each one is for is written there. */
object ThemeTypography {
    val titleLarge = AndroidType.titleLarge.toTextStyle(Serif)
    val titleArtwork = AndroidType.titleArtwork.toTextStyle(Serif)
    val titleSection = AndroidType.titleSection.toTextStyle(Serif)
    val body = AndroidType.body.toTextStyle(Sans)
    val titleMedium = AndroidType.titleMedium.toTextStyle(Sans)
    val labelLarge = AndroidType.labelLarge.toTextStyle(Sans)
    val labelMedium = AndroidType.labelMedium.toTextStyle(Sans)
}

/** The same styles for Material's own components. Material's names differ: our `titleLarge` is its `displayLarge`. */
internal val MaterialTypography = Typography(
    displayLarge = ThemeTypography.titleLarge,
    headlineLarge = ThemeTypography.titleArtwork,
    headlineMedium = ThemeTypography.titleSection,
    bodyLarge = ThemeTypography.body,
    titleMedium = ThemeTypography.titleMedium,
    labelLarge = ThemeTypography.labelLarge,
    labelMedium = ThemeTypography.labelMedium,
)

private fun TypeToken.toTextStyle(font: FontFamily) = TextStyle(
    fontFamily = font,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)
