// Generated from design-tokens/muse.tokens.json by ./gradlew generateDesignTokens. Do not edit.
package com.ibrahimutkusarican.muse.theme

/** Raw values. Colors are 0xAARRGGBB, sizes are dp, or sp for type. MuseTheme turns them into Compose types. */
object MuseTokens {
    object Light {
        /** Screen ground. */
        const val BACKGROUND: Long = 0xFFF8F9FF
        /** Titles and body text. */
        const val TEXT_PRIMARY: Long = 0xFF191C20
        /** Artist names, metadata, inactive tabs. */
        const val TEXT_SECONDARY: Long = 0xFF42474E
        /** AI amber for text and icons: provenance, sparkle, streaming caret. */
        const val AI_TEXT: Long = 0xFF7A5200
        /** Fill of the Guide button. */
        const val AI_FILL: Long = 0xFFFFDEA6
        /** Label and icon on ai-fill. */
        const val ON_AI: Long = 0xFF261900
        /** Ground of 'Understood as' chips and AI status rows. */
        const val AI_CONTAINER: Long = 0xFFFFDEA6
        /** Text and icons on ai-container. */
        const val ON_AI_CONTAINER: Long = 0xFF261900
        /** surfaceContainerLow: artwork tiles' placeholder, settings group cards. */
        const val SURFACE_CONTAINER_LOW: Long = 0xFFF2F3FA
        /** surfaceContainer: navigation bar, idle filter chips. */
        const val SURFACE_CONTAINER: Long = 0xFFECEEF4
        /** surfaceContainerHigh: search bar container, list footers. */
        const val SURFACE_CONTAINER_HIGH: Long = 0xFFE6E8EE
        /** outline: outlined chip and button borders (3.9:1+, meets 3:1 for controls). Not for body text (4.3:1 on background). Dark: 5.8:1 on background. */
        const val OUTLINE: Long = 0xFF72777F
        /** outlineVariant: decorative dividers only. */
        const val OUTLINE_VARIANT: Long = 0xFFC2C7CF
        /** primary (seed #2F628C): filled buttons, nav indicator icon, selected chips, focus ring (6.2:1 on background). Re-seeded from artwork on Detail. Dark: 10.8:1 on background. */
        const val PRIMARY: Long = 0xFF2F628C
        /** onPrimary: labels on md-primary (6.5:1). Dark: 7.7:1. */
        const val ON_PRIMARY: Long = 0xFFFFFFFF
        /** primaryContainer: tonal buttons, nav pill indicator, selected filter chips. */
        const val PRIMARY_CONTAINER: Long = 0xFFCEE5FF
        /** onPrimaryContainer: labels and icons on md-primary-container (13.3:1). Dark: 7.3:1. */
        const val ON_PRIMARY_CONTAINER: Long = 0xFF001D33
        /** onTertiary: label on a md-tertiary fill (6.9:1). M3 default for tone 40, not in the screen spec. Dark: 8.1:1. */
        const val ON_TERTIARY: Long = 0xFFFFFFFF
        /** Custom role: Guide card ground. Text on it: md-on-surface (15.7:1), md-on-surface-variant (8.6:1), md-tertiary (6.4:1). */
        const val GUIDE_SURFACE: Long = 0xFFFFF4E2
        /** error: failed states' icon and Retry text (5.0:1 on md-error-container, 6.2:1 on background). Dark: 5.5:1 on md-error-container. */
        const val ERROR: Long = 0xFFBA1A1A
        /** errorContainer: error footer and failed-model rows; text md-on-surface on it (13.2:1). */
        const val ERROR_CONTAINER: Long = 0xFFFFDAD6
    }

    object Dark {
        /** Screen ground. */
        const val BACKGROUND: Long = 0xFF101418
        /** Titles and body text. */
        const val TEXT_PRIMARY: Long = 0xFFE1E2E8
        /** Artist names, metadata, inactive tabs. */
        const val TEXT_SECONDARY: Long = 0xFFC2C7CF
        /** AI amber for text and icons: provenance, sparkle, streaming caret. */
        const val AI_TEXT: Long = 0xFFF2C46D
        /** Fill of the Guide button. */
        const val AI_FILL: Long = 0xFF5C4300
        /** Label and icon on ai-fill. */
        const val ON_AI: Long = 0xFFFFDEA6
        /** Ground of 'Understood as' chips and AI status rows. */
        const val AI_CONTAINER: Long = 0xFF5C4300
        /** Text and icons on ai-container. */
        const val ON_AI_CONTAINER: Long = 0xFFFFDEA6
        /** surfaceContainerLow: artwork tiles' placeholder, settings group cards. */
        const val SURFACE_CONTAINER_LOW: Long = 0xFF191C20
        /** surfaceContainer: navigation bar, idle filter chips. */
        const val SURFACE_CONTAINER: Long = 0xFF1D2024
        /** surfaceContainerHigh: search bar container, list footers. */
        const val SURFACE_CONTAINER_HIGH: Long = 0xFF272A2F
        /** outline: outlined chip and button borders (3.9:1+, meets 3:1 for controls). Not for body text (4.3:1 on background). Dark: 5.8:1 on background. */
        const val OUTLINE: Long = 0xFF8C9199
        /** outlineVariant: decorative dividers only. */
        const val OUTLINE_VARIANT: Long = 0xFF42474E
        /** primary (seed #2F628C): filled buttons, nav indicator icon, selected chips, focus ring (6.2:1 on background). Re-seeded from artwork on Detail. Dark: 10.8:1 on background. */
        const val PRIMARY: Long = 0xFF9ACBFA
        /** onPrimary: labels on md-primary (6.5:1). Dark: 7.7:1. */
        const val ON_PRIMARY: Long = 0xFF003353
        /** primaryContainer: tonal buttons, nav pill indicator, selected filter chips. */
        const val PRIMARY_CONTAINER: Long = 0xFF0D4A73
        /** onPrimaryContainer: labels and icons on md-primary-container (13.3:1). Dark: 7.3:1. */
        const val ON_PRIMARY_CONTAINER: Long = 0xFFCEE5FF
        /** onTertiary: label on a md-tertiary fill (6.9:1). M3 default for tone 40, not in the screen spec. Dark: 8.1:1. */
        const val ON_TERTIARY: Long = 0xFF402D00
        /** Custom role: Guide card ground. Text on it: md-on-surface (15.7:1), md-on-surface-variant (8.6:1), md-tertiary (6.4:1). */
        const val GUIDE_SURFACE: Long = 0xFF2A2314
        /** error: failed states' icon and Retry text (5.0:1 on md-error-container, 6.2:1 on background). Dark: 5.5:1 on md-error-container. */
        const val ERROR: Long = 0xFFFFB4AB
        /** errorContainer: error footer and failed-model rows; text md-on-surface on it (13.2:1). */
        const val ERROR_CONTAINER: Long = 0xFF93000A
    }

    object Type {
        /** Screen titles. */
        object TitleLarge {
            const val FAMILY = "Instrument Serif"
            const val SIZE = 50
            const val LINE_HEIGHT = 52
            const val WEIGHT = 400
            const val TRACKING = 0.0
        }

        /** Artwork title on Detail. */
        object TitleArtwork {
            const val FAMILY = "Instrument Serif"
            const val SIZE = 30
            const val LINE_HEIGHT = 34
            const val WEIGHT = 400
            const val TRACKING = 0.0
        }

        /** Section headers and empty-state titles. */
        object TitleSection {
            const val FAMILY = "Instrument Serif"
            const val SIZE = 28
            const val LINE_HEIGHT = 32
            const val WEIGHT = 400
            const val TRACKING = 0.0
        }

        /** Guide text and descriptions. */
        object Body {
            const val FAMILY = "Roboto Flex"
            const val SIZE = 16
            const val LINE_HEIGHT = 24
            const val WEIGHT = 400
            const val TRACKING = 0.0
        }

        /** Typography.titleMedium: tile titles, list rows, card titles. */
        object TitleMedium {
            const val FAMILY = "Roboto Flex"
            const val SIZE = 16
            const val LINE_HEIGHT = 24
            const val WEIGHT = 600
            const val TRACKING = 0.0
        }

        /** Typography.labelLarge: buttons, chips (600 when selected). */
        object LabelLarge {
            const val FAMILY = "Roboto Flex"
            const val SIZE = 14
            const val LINE_HEIGHT = 20
            const val WEIGHT = 500
            const val TRACKING = 0.0
        }

        /** Typography.labelMedium: nav labels (500), provenance, metadata. */
        object LabelMedium {
            const val FAMILY = "Roboto Flex"
            const val SIZE = 12
            const val LINE_HEIGHT = 16
            const val WEIGHT = 600
            const val TRACKING = 0.0
        }
    }

    object Spacing {
        /** Space between the screen edge and the content. */
        const val SCREEN_MARGIN = 16
        /** Icon-to-label gap inside chips. */
        const val SPACE_4 = 4
        /** Chip gaps, gap between stacked title and meta. */
        const val SPACE_8 = 8
        /** Grid gutter between artwork tiles, list row vertical padding. */
        const val SPACE_12 = 12
        /** Card inner padding, Android screen margin. */
        const val SPACE_16 = 16
        /** iOS screen margin. */
        const val SPACE_20 = 20
        /** Guide card padding, gap between sections. */
        const val SPACE_24 = 24
        /** Gap above section headers. */
        const val SPACE_32 = 32
        /** Empty-state top inset, end-of-list breathing room. */
        const val SPACE_48 = 48
    }

    object Radius {
        /** Shapes.extraSmall: tooltips, inner tags. */
        const val SHAPE_EXTRA_SMALL = 4
        /** Shapes.small: filter chips, inner corners of a connected button group. */
        const val SHAPE_SMALL = 8
        /** Shapes.medium: small corners of the asymmetric artwork tile, footers. */
        const val SHAPE_MEDIUM = 12
        /** Shapes.large: settings cards, banners. */
        const val SHAPE_LARGE = 16
        /** Shapes.largeIncreased: AI status cards. */
        const val SHAPE_LARGE_INCREASED = 20
        /** Shapes.extraLarge: Guide card, search bar, Today's pick hero. */
        const val SHAPE_EXTRA_LARGE = 28
        /** Shapes.extraLargeIncreased: bottom sheets. */
        const val SHAPE_EXTRA_LARGE_INCREASED = 32
        /** Large corners of the asymmetric artwork tile; the small ones use md-shape-medium. Not a Material shape role. */
        const val SHAPE_ARTWORK_TILE = 40
        /** Shapes.extraExtraLarge: the expressive empty-state illustration frame. */
        const val SHAPE_EXTRA_EXTRA_LARGE = 48
        /** CircleShape / full: buttons, nav pill indicator, FAB-like round buttons. */
        const val SHAPE_FULL = 9999
    }

    object Size {
        /** Smallest hit area. */
        const val TOUCH_TARGET = 48
    }
}
