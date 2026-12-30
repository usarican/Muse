package com.ibrahimutkusarican.muse.core.design

// Sizes are dp on Android and pt on iOS.

/** Gaps, the same on both platforms. */
object Spacing {
    /** Icon-to-label gap inside chips. */
    val space4 = 4.0

    /** Chip gaps, gap between stacked title and meta. */
    val space8 = 8.0

    /** Grid gutter between artwork tiles, list row vertical padding. */
    val space12 = 12.0

    /** Card inner padding, Android screen margin. */
    val space16 = 16.0

    /** iOS screen margin. */
    val space20 = 20.0

    /** Guide card padding, gap between sections. */
    val space24 = 24.0

    /** Gap above section headers. */
    val space32 = 32.0

    /** Empty-state top inset, end-of-list breathing room. */
    val space48 = 48.0
}

/** Sizes that both platforms have, each with its own value. */
interface MuseDimens {
    /** Space between the screen edge and the content. */
    val screenMargin: Double

    /** Smallest hit area. */
    val touchTarget: Double
}

object IosDimens : MuseDimens {
    override val screenMargin = Spacing.space20
    override val touchTarget = 44.0

    /** Colored ground behind an icon: the heart on a tile, the stop button of the Guide. */
    val iconGround = 32.0

    /** Visible height of a chip. Its hit area is still [touchTarget]. */
    val chip = 36.0

    /** Height of the main button of a screen. */
    val controlLarge = 48.0

    /** The empty-state illustration. */
    val illustration = 120.0

    /** Edges of glass, chips and the Guide card, and lines between rows. */
    val hairline = 1.0

    /** Width of the caret behind streaming Guide text. */
    val caret = 2.0

    /** Height of a text line in a loading skeleton. */
    val skeletonLine = 12.0

    /** Ground behind the selected part of a segmented control: its distance to the edge. */
    val segmentInset = 3.0
}

object AndroidDimens : MuseDimens {
    override val screenMargin = Spacing.space16
    override val touchTarget = 48.0

    /** Icon next to a label: buttons, chips, provenance. */
    val iconSmall = 18.0

    /** Icon that stands alone: navigation bar, search field, rows. */
    val icon = 24.0

    /** Icon in the empty-state illustration. */
    val iconLarge = 48.0

    /** Colored ground behind an icon: banners, footers, the heart on a tile. */
    val iconGround = 40.0

    /** Visible height of a chip. Its hit area is still [touchTarget]. */
    val chip = 36.0

    /** Height of the search field and of the main button of a screen. */
    val controlLarge = 56.0

    /** Loading indicator in a list footer. */
    val loadingIndicator = 40.0

    /** The empty-state illustration. */
    val illustration = 152.0

    /** Borders of outlined chips and buttons. */
    val border = 1.0

    /** Gap between the parts of a connected group: settings rows, segmented buttons. */
    val segmentGap = 2.0

    /** Width of the caret behind streaming Guide text. */
    val caret = 2.0

    /** Height of a text line in a loading skeleton. */
    val skeletonLine = 14.0
}

object IosRadius {
    /** iOS artwork tiles and settings groups. */
    val tile = 20.0

    /** iOS Guide card, banners, AI status cards. */
    val card = 24.0

    /** iOS Today's pick hero. */
    val hero = 30.0

    /** iOS sheets and the tab bar capsule's outer container. */
    val sheet = 34.0

    /** iOS capsules: chips, search field, glass buttons, tab bar (.capsule). */
    val pill = 9999.0
}

object AndroidRadius {
    /** Shapes.extraSmall: tooltips, inner corners of a settings group. */
    val extraSmall = 4.0

    /** Shapes.small: filter chips, inner corners of a connected button group. */
    val small = 8.0

    /** Shapes.medium: small corners of the asymmetric artwork tile, chips with a picture, icon grounds. */
    val medium = 12.0

    /** Shapes.large: cards without a role of their own. */
    val large = 16.0

    /** Shapes.largeIncreased: settings groups, banners, AI status cards. */
    val largeIncreased = 20.0

    /** Shapes.extraLarge: Guide card, search bar, list footers, Today's pick hero. */
    val extraLarge = 28.0

    /** Shapes.extraLargeIncreased: bottom sheets. */
    val extraLargeIncreased = 32.0

    /** Large corners of the asymmetric artwork tile; the small ones use [medium]. Not a Material shape role. */
    val artworkTile = 40.0

    /** Shapes.extraExtraLarge: the expressive empty-state illustration frame. */
    val extraExtraLarge = 48.0

    /** CircleShape / full: buttons, nav pill indicator, FAB-like round buttons. */
    val full = 9999.0
}
