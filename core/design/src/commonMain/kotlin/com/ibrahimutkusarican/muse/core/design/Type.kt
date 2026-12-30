package com.ibrahimutkusarican.muse.core.design

/** One text style: sizes in sp or pt, weight from 100 to 900. */
data class TypeToken(
    val family: String,
    val size: Double,
    val lineHeight: Double,
    val weight: Int,
    val tracking: Double = 0.0,
)

/** Styles that both platforms have, each with its own size. */
interface MuseType {
    /** Screen titles. */
    val titleLarge: TypeToken

    /** Artwork title on Detail. */
    val titleArtwork: TypeToken

    /** Section headers and empty-state titles. */
    val titleSection: TypeToken

    /** Guide text and descriptions. */
    val body: TypeToken
}

private const val SERIF = "Instrument Serif"
private const val SF_PRO = "SF Pro"
private const val ROBOTO_FLEX = "Roboto Flex"

object IosType : MuseType {
    /** Screen titles (Discover, Favorites, Settings). Font.museLargeTitle. */
    override val titleLarge = TypeToken(SERIF, size = 44.0, lineHeight = 48.0, weight = 400)

    /** Artwork title on Detail. */
    override val titleArtwork = TypeToken(SERIF, size = 38.0, lineHeight = 42.0, weight = 400)

    /** Section headers, empty-state titles, Guide card title. */
    override val titleSection = TypeToken(SERIF, size = 26.0, lineHeight = 30.0, weight = 400)

    /** Guide text, descriptions. SF Pro in code (Inter in mocks). */
    override val body = TypeToken(SF_PRO, size = 16.0, lineHeight = 24.0, weight = 400)

    /** Artist and date lines, row values, chip labels (600 for chips). */
    val subhead = TypeToken(SF_PRO, size = 14.0, lineHeight = 20.0, weight = 400)

    /** Source lines, footers, tab labels (500). */
    val caption = TypeToken(SF_PRO, size = 12.0, lineHeight = 16.0, weight = 400)

    /** Uppercase labels above titles and the AI provenance label. */
    val eyebrow = TypeToken(SF_PRO, size = 11.0, lineHeight = 14.0, weight = 600, tracking = 1.4)
}

object AndroidType : MuseType {
    /** Typography.displayLarge: screen titles in the large top app bar. */
    override val titleLarge = TypeToken(SERIF, size = 50.0, lineHeight = 52.0, weight = 400)

    /** Typography.headlineLarge: Today's pick and Detail title. */
    override val titleArtwork = TypeToken(SERIF, size = 30.0, lineHeight = 34.0, weight = 400)

    /** Typography.headlineMedium: section headers, empty-state titles. */
    override val titleSection = TypeToken(SERIF, size = 28.0, lineHeight = 32.0, weight = 400)

    /** Typography.bodyLarge: Guide text, descriptions. */
    override val body = TypeToken(ROBOTO_FLEX, size = 16.0, lineHeight = 24.0, weight = 400)

    /** Typography.titleMedium: tile titles, list rows, card titles. */
    val titleMedium = TypeToken(ROBOTO_FLEX, size = 16.0, lineHeight = 24.0, weight = 600)

    /** Typography.bodyMedium: the second line of rows, banners and Guide errors. */
    val bodyMedium = TypeToken(ROBOTO_FLEX, size = 14.0, lineHeight = 20.0, weight = 400)

    /** Typography.bodySmall: artist and date under a tile, what a Guide answer is based on. */
    val bodySmall = TypeToken(ROBOTO_FLEX, size = 13.0, lineHeight = 18.0, weight = 400)

    /** Typography.labelLarge: buttons, chips (600 when selected). */
    val labelLarge = TypeToken(ROBOTO_FLEX, size = 14.0, lineHeight = 20.0, weight = 500)

    /** Typography.labelMedium: nav labels, provenance. */
    val labelMedium = TypeToken(ROBOTO_FLEX, size = 12.0, lineHeight = 16.0, weight = 600)
}
