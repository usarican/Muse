package com.ibrahimutkusarican.muse.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ibrahimutkusarican.muse.R
import com.ibrahimutkusarican.muse.core.design.AndroidType
import com.ibrahimutkusarican.muse.core.design.TypeToken

// The licenses of both fonts ship with the app, in assets/licenses.
private val Serif = FontFamily(Font(R.font.instrument_serif_regular))

/** One variable file. Each weight that [AndroidType] uses needs its own entry, or Android fakes it. */
private val Sans = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold).map(::robotoFlex),
)

@OptIn(ExperimentalTextApi::class)
private fun robotoFlex(weight: FontWeight) = Font(
    resId = R.font.roboto_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** [AndroidType] as Compose text styles. What each one is for is written there. */
object ThemeTypography {
    val titleLarge = AndroidType.titleLarge.toTextStyle(Serif)
    val titleArtwork = AndroidType.titleArtwork.toTextStyle(Serif)
    val titleSection = AndroidType.titleSection.toTextStyle(Serif)
    val body = AndroidType.body.toTextStyle(Sans)
    val bodyMedium = AndroidType.bodyMedium.toTextStyle(Sans)
    val bodySmall = AndroidType.bodySmall.toTextStyle(Sans)
    val titleMedium = AndroidType.titleMedium.toTextStyle(Sans)
    val labelLarge = AndroidType.labelLarge.toTextStyle(Sans)
    val labelMedium = AndroidType.labelMedium.toTextStyle(Sans)
}

/**
 * The same styles for Material's own components, in every slot, so that its default font never shows.
 * Material's names differ: our `titleLarge` is its `displayLarge`.
 */
internal val MaterialTypography = Typography(
    displayLarge = ThemeTypography.titleLarge,
    displayMedium = ThemeTypography.titleLarge,
    displaySmall = ThemeTypography.titleArtwork,
    headlineLarge = ThemeTypography.titleArtwork,
    headlineMedium = ThemeTypography.titleSection,
    headlineSmall = ThemeTypography.titleSection,
    titleLarge = ThemeTypography.titleSection,
    bodyLarge = ThemeTypography.body,
    bodyMedium = ThemeTypography.bodyMedium,
    bodySmall = ThemeTypography.bodySmall,
    titleMedium = ThemeTypography.titleMedium,
    titleSmall = ThemeTypography.labelLarge,
    labelLarge = ThemeTypography.labelLarge,
    labelMedium = ThemeTypography.labelMedium,
    labelSmall = ThemeTypography.labelMedium,
)

private fun TypeToken.toTextStyle(font: FontFamily) = TextStyle(
    fontFamily = font,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)
