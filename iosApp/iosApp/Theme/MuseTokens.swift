// Generated from design-tokens/muse.tokens.json by ./gradlew generateDesignTokens. Do not edit.

/// Raw values. Colors are 0xAARRGGBB, sizes are points. MuseTheme turns them into SwiftUI types.
enum MuseTokens {
    enum Light {
        /// Screen ground.
        static let background: UInt32 = 0xFFF7F7F5
        /// Titles and body text.
        static let textPrimary: UInt32 = 0xFF161618
        /// Artist names, metadata, inactive tabs.
        static let textSecondary: UInt32 = 0xFF5C5A55
        /// AI amber for text and icons: provenance, sparkle, streaming caret.
        static let aiText: UInt32 = 0xFF7A5200
        /// Fill of the Guide button.
        static let aiFill: UInt32 = 0xFFF2C46D
        /// Label and icon on ai-fill.
        static let onAi: UInt32 = 0xFF1A1406
        /// Ground of 'Understood as' chips and AI status rows.
        static let aiContainer: UInt32 = 0x47F2C46D
        /// Text and icons on ai-container.
        static let onAiContainer: UInt32 = 0xFF7A5200
        /// Dates, source lines, footers, on ios-bg (5.4:1 or more) and ios-fill (4.8:1 or more). Not on glass over bright art.
        static let tertiary: UInt32 = 0xFF686660
        /// List separators and the Guide card frame. Decorative only.
        static let hairline: UInt32 = 0x1F000000
        /// Settings groups, idle chips, skeleton tiles, the search field when not over art.
        static let fill: UInt32 = 0x0D000000
        /// The filled heart on ios-bg and ios-fill (7.2:1 dark, 5.1:1 light). On artwork use ios-favorite-on-art.
        static let favorite: UInt32 = 0xFFC9264A
        /// The filled heart on ios-glass-over-art-bg, in both themes.
        static let favoriteOnArt: UInt32 = 0xFFFF6B81
        /// Icons and text on artwork, its scrim or ios-glass-over-art-bg, in both themes.
        static let onArt: UInt32 = 0xFFF5F3EF
        /// 1px edge of AI-tinted chips and the Guide card. Decorative (2.4:1): the amber text carries the meaning.
        static let aiTintBorder: UInt32 = 0x597A5200
        /// Liquid Glass stand-in fill for the controls layer: tab bar, search field, glass buttons. In code use .glassEffect(); this is for mocks.
        static let glassBg: UInt32 = 0x99FFFFFF
        /// 1px rim of glass controls.
        static let glassBorder: UInt32 = 0x1A000000
        /// Glass that floats directly on artwork. Stays dark in both themes; its icons use ios-on-art. Pair with blur-glass-over-art.
        static let glassOverArtBg: UInt32 = 0x4D141418
    }

    enum Dark {
        /// Screen ground.
        static let background: UInt32 = 0xFF0A0A0B
        /// Titles and body text.
        static let textPrimary: UInt32 = 0xFFF5F3EF
        /// Artist names, metadata, inactive tabs.
        static let textSecondary: UInt32 = 0xFFA3A09A
        /// AI amber for text and icons: provenance, sparkle, streaming caret.
        static let aiText: UInt32 = 0xFFF2C46D
        /// Fill of the Guide button.
        static let aiFill: UInt32 = 0xFFF2C46D
        /// Label and icon on ai-fill.
        static let onAi: UInt32 = 0xFF1A1406
        /// Ground of 'Understood as' chips and AI status rows.
        static let aiContainer: UInt32 = 0x1AF2C46D
        /// Text and icons on ai-container.
        static let onAiContainer: UInt32 = 0xFFF2C46D
        /// Dates, source lines, footers, on ios-bg (5.4:1 or more) and ios-fill (4.8:1 or more). Not on glass over bright art.
        static let tertiary: UInt32 = 0xFF8E8B85
        /// List separators and the Guide card frame. Decorative only.
        static let hairline: UInt32 = 0x1FFFFFFF
        /// Settings groups, idle chips, skeleton tiles, the search field when not over art.
        static let fill: UInt32 = 0x14FFFFFF
        /// The filled heart on ios-bg and ios-fill (7.2:1 dark, 5.1:1 light). On artwork use ios-favorite-on-art.
        static let favorite: UInt32 = 0xFFFF6B81
        /// The filled heart on ios-glass-over-art-bg, in both themes.
        static let favoriteOnArt: UInt32 = 0xFFFF6B81
        /// Icons and text on artwork, its scrim or ios-glass-over-art-bg, in both themes.
        static let onArt: UInt32 = 0xFFF5F3EF
        /// 1px edge of AI-tinted chips and the Guide card. Decorative (2.4:1): the amber text carries the meaning.
        static let aiTintBorder: UInt32 = 0x59F2C46D
        /// Liquid Glass stand-in fill for the controls layer: tab bar, search field, glass buttons. In code use .glassEffect(); this is for mocks.
        static let glassBg: UInt32 = 0x66242428
        /// 1px rim of glass controls.
        static let glassBorder: UInt32 = 0x38FFFFFF
        /// Glass that floats directly on artwork. Stays dark in both themes; its icons use ios-on-art. Pair with blur-glass-over-art.
        static let glassOverArtBg: UInt32 = 0x4D141418
    }

    enum Typography {
        /// Screen titles.
        enum TitleLarge {
            static let family = "Instrument Serif"
            static let size: Double = 44
            static let lineHeight: Double = 48
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Artwork title on Detail.
        enum TitleArtwork {
            static let family = "Instrument Serif"
            static let size: Double = 38
            static let lineHeight: Double = 42
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Section headers and empty-state titles.
        enum TitleSection {
            static let family = "Instrument Serif"
            static let size: Double = 26
            static let lineHeight: Double = 30
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Guide text and descriptions.
        enum Body {
            static let family = "SF Pro"
            static let size: Double = 16
            static let lineHeight: Double = 24
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Artist and date lines, row values, chip labels (600 for chips).
        enum Subhead {
            static let family = "SF Pro"
            static let size: Double = 14
            static let lineHeight: Double = 20
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Source lines, footers, tab labels (500).
        enum Caption {
            static let family = "SF Pro"
            static let size: Double = 12
            static let lineHeight: Double = 16
            static let weight = 400
            static let tracking: Double = 0.0
        }

        /// Uppercase labels above titles and the AI provenance label. Line height 14px is a design-system choice.
        enum Eyebrow {
            static let family = "SF Pro"
            static let size: Double = 11
            static let lineHeight: Double = 14
            static let weight = 600
            static let tracking: Double = 1.4
        }
    }

    enum Spacing {
        /// Space between the screen edge and the content.
        static let screenMargin: Double = 20
        /// Icon-to-label gap inside chips.
        static let space4: Double = 4
        /// Chip gaps, gap between stacked title and meta.
        static let space8: Double = 8
        /// Grid gutter between artwork tiles, list row vertical padding.
        static let space12: Double = 12
        /// Card inner padding, Android screen margin.
        static let space16: Double = 16
        /// iOS screen margin.
        static let space20: Double = 20
        /// Guide card padding, gap between sections.
        static let space24: Double = 24
        /// Gap above section headers.
        static let space32: Double = 32
        /// Empty-state top inset, end-of-list breathing room.
        static let space48: Double = 48
    }

    enum Radius {
        /// iOS artwork tiles and settings groups.
        static let radiusTile: Double = 20
        /// iOS Guide card, banners, AI status cards.
        static let radiusCard: Double = 24
        /// iOS Today's pick hero.
        static let radiusHero: Double = 30
        /// iOS sheets and the tab bar capsule's outer container.
        static let radiusSheet: Double = 34
        /// iOS capsules: chips, search field, glass buttons, tab bar (.capsule).
        static let radiusPill: Double = 9999
    }

    enum Size {
        /// Smallest hit area.
        static let touchTarget: Double = 44
    }
}
