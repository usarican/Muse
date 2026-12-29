# Design tokens

<!-- Generated from design-tokens/muse.tokens.json by ./gradlew generateDesignTokens. Do not edit. -->

Generated from [`muse.tokens.json`](../../design-tokens/muse.tokens.json). Change a value there, run `./gradlew generateDesignTokens`, then bring the Muse Design System in line. Why: [ADR 0008](../adr/0008-generated-design-tokens.md).

Rules that hold everywhere are in [README.md](README.md). How themes use these: [theme-code.md](theme-code.md).

## Semantic names

| Name | iOS | Android | Use |
| --- | --- | --- | --- |
| `background` | `ios-bg` | `md-background` | Screen ground. |
| `text-primary` | `ios-text` | `md-on-surface` | Titles and body text. |
| `text-secondary` | `ios-secondary` | `md-on-surface-variant` | Artist names, metadata, inactive tabs. |
| `ai-text` | `ios-ai` | `md-tertiary` | AI amber for text and icons: provenance, sparkle, streaming caret. |
| `ai-fill` | `ios-ai-fill` | `md-tertiary-container` | Fill of the Guide button. |
| `on-ai` | `ios-on-ai` | `md-on-tertiary-container` | Label and icon on ai-fill. |
| `ai-container` | `ios-ai-tint-fill` | `md-tertiary-container` | Ground of 'Understood as' chips and AI status rows. |
| `on-ai-container` | `ios-ai` | `md-on-tertiary-container` | Text and icons on ai-container. |
| `title-large` | `ios-large-title` | `md-display` | Screen titles. |
| `title-artwork` | `ios-detail-title` | `md-hero-title` | Artwork title on Detail. |
| `title-section` | `ios-section` | `md-headline` | Section headers and empty-state titles. |
| `body` | `ios-body` | `md-body` | Guide text and descriptions. |
| `screen-margin` | `space-20` | `space-16` | Space between the screen edge and the content. |
| `touch-target` | `target-ios` | `target-md` | Smallest hit area. |

Code uses these names. A platform token that has a semantic name is not generated under its own name.

## iOS colors

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| `ios-bg` | `#F7F7F5` | `#0A0A0B` | Gallery ground behind every screen: near-black wall in dark, plaster white in light. SwiftUI Color.museBackground. |
| `ios-text` | `#161618` | `#F5F3EF` | Primary text, glass button labels, focus ring, on ios-bg, ios-fill and glass (15:1 or more in both themes). |
| `ios-secondary` | `#5C5A55` | `#A3A09A` | Artist names, metadata, inactive tab labels, on ios-bg and ios-fill (5.8:1 or more). |
| `ios-tertiary` | `#686660` | `#8E8B85` | Dates, source lines, footers, on ios-bg (5.4:1 or more) and ios-fill (4.8:1 or more). Not on glass over bright art. |
| `ios-hairline` | `rgba(0,0,0,0.12)` | `rgba(255,255,255,0.12)` | List separators and the Guide card frame. Decorative only. |
| `ios-fill` | `rgba(0,0,0,0.05)` | `rgba(255,255,255,0.08)` | Settings groups, idle chips, skeleton tiles, the search field when not over art. |
| `ios-favorite` | `#C9264A` | `#FF6B81` | The filled heart on ios-bg and ios-fill (7.2:1 dark, 5.1:1 light). On artwork use ios-favorite-on-art. |
| `ios-favorite-on-art` | `#FF6B81` | `#FF6B81` | The filled heart on ios-glass-over-art-bg, in both themes. |
| `ios-on-art` | `#F5F3EF` | `#F5F3EF` | Icons and text on artwork, its scrim or ios-glass-over-art-bg, in both themes. |
| `ios-ai` | `#7A5200` | `#F2C46D` | AI amber for text and icons: caret, provenance, interpreted-chip text (12.2:1 dark, 6.5:1 light on ios-bg). For fills use ios-ai-fill. |
| `ios-ai-fill` | `#F2C46D` | `#F2C46D` | Fill of the Guide button and progress bars (.glassProminent tint). Same amber in both themes; label is ios-on-ai. |
| `ios-on-ai` | `#1A1406` | `#1A1406` | Label on an ios-ai-fill button, same in both themes (11.2:1). Never white on amber. |
| `ios-ai-tint-fill` | `rgba(242,196,109,0.28)` | `rgba(242,196,109,0.10)` | Fill of the interpreted 'Understood as' chip and AI status rows. |
| `ios-ai-tint-border` | `rgba(122,82,0,0.35)` | `rgba(242,196,109,0.35)` | 1px edge of AI-tinted chips and the Guide card. Decorative (2.4:1): the amber text carries the meaning. |
| `ios-glass-bg` | `rgba(255,255,255,0.60)` | `rgba(36,36,40,0.40)` | Liquid Glass stand-in fill for the controls layer: tab bar, search field, glass buttons. In code use .glassEffect(); this is for mocks. |
| `ios-glass-border` | `rgba(0,0,0,0.10)` | `rgba(255,255,255,0.22)` | 1px rim of glass controls. |
| `ios-glass-over-art-bg` | `rgba(20,20,24,0.30)` | `rgba(20,20,24,0.30)` | Glass that floats directly on artwork. Stays dark in both themes; its icons use ios-on-art. Pair with blur-glass-over-art. |

## Android colors

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| `md-background` | `#F8F9FF` | `#101418` | ColorScheme.background and surface: screen ground. |
| `md-surface-container-low` | `#F2F3FA` | `#191C20` | surfaceContainerLow: artwork tiles' placeholder, settings group cards. |
| `md-surface-container` | `#ECEEF4` | `#1D2024` | surfaceContainer: navigation bar, idle filter chips. |
| `md-surface-container-high` | `#E6E8EE` | `#272A2F` | surfaceContainerHigh: search bar container, list footers. |
| `md-on-surface` | `#191C20` | `#E1E2E8` | onSurface: titles and body on background and every surfaceContainer (14:1+). Dark: 14.3:1 on background. |
| `md-on-surface-variant` | `#42474E` | `#C2C7CF` | onSurfaceVariant: metadata, inactive nav labels, supporting text (7.6:1+ on all containers). Dark: 10.9:1 on background. |
| `md-outline` | `#72777F` | `#8C9199` | outline: outlined chip and button borders (3.9:1+, meets 3:1 for controls). Not for body text (4.3:1 on background). Dark: 5.8:1 on background. |
| `md-outline-variant` | `#C2C7CF` | `#42474E` | outlineVariant: decorative dividers only. |
| `md-primary` | `#2F628C` | `#9ACBFA` | primary (seed #2F628C): filled buttons, nav indicator icon, selected chips, focus ring (6.2:1 on background). Re-seeded from artwork on Detail. Dark: 10.8:1 on background. |
| `md-on-primary` | `#FFFFFF` | `#003353` | onPrimary: labels on md-primary (6.5:1). Dark: 7.7:1. |
| `md-primary-container` | `#CEE5FF` | `#0D4A73` | primaryContainer: tonal buttons, nav pill indicator, selected filter chips. |
| `md-on-primary-container` | `#001D33` | `#CEE5FF` | onPrimaryContainer: labels and icons on md-primary-container (13.3:1). Dark: 7.3:1. |
| `md-tertiary` | `#7A5200` | `#F2C46D` | tertiary = AI amber role: caret, provenance icon, AI text on md-guide-surface (6.4:1). Same amber as ios-ai. Locked: never re-seeded. Dark: 9.6:1 on md-guide-surface. |
| `md-on-tertiary` | `#FFFFFF` | `#402D00` | onTertiary: label on a md-tertiary fill (6.9:1). M3 default for tone 40, not in the screen spec. Dark: 8.1:1. |
| `md-tertiary-container` | `#FFDEA6` | `#5C4300` | tertiaryContainer: interpreted 'Understood as' chips, AI ready rows, the Guide button. |
| `md-on-tertiary-container` | `#261900` | `#FFDEA6` | onTertiaryContainer: text and icons on md-tertiary-container (13.3:1). Dark: 7.2:1. |
| `md-guide-surface` | `#FFF4E2` | `#2A2314` | Custom role: Guide card ground. Text on it: md-on-surface (15.7:1), md-on-surface-variant (8.6:1), md-tertiary (6.4:1). |
| `md-error` | `#BA1A1A` | `#FFB4AB` | error: failed states' icon and Retry text (5.0:1 on md-error-container, 6.2:1 on background). Dark: 5.5:1 on md-error-container. |
| `md-error-container` | `#FFDAD6` | `#93000A` | errorContainer: error footer and failed-model rows; text md-on-surface on it (13.2:1). |

## Type

| Style | Family | Size / line | Weight | Tracking | Use |
| --- | --- | --- | --- | --- | --- |
| `ios-large-title` | Instrument Serif | 44 / 48 | 400 | 0.0 | Screen titles (Discover, Favorites, Settings). Font.museLargeTitle. |
| `ios-detail-title` | Instrument Serif | 38 / 42 | 400 | 0.0 | Artwork title on Detail. |
| `ios-section` | Instrument Serif | 26 / 30 | 400 | 0.0 | Section headers, empty-state titles, Guide card title. |
| `ios-body` | SF Pro | 16 / 24 | 400 | 0.0 | Guide text, descriptions. SF Pro in code (Inter in mocks). |
| `ios-subhead` | SF Pro | 14 / 20 | 400 | 0.0 | Artist and date lines, row values, chip labels (600 for chips). |
| `ios-caption` | SF Pro | 12 / 16 | 400 | 0.0 | Source lines, footers, tab labels (500). |
| `ios-eyebrow` | SF Pro | 11 / 14 | 600 | 1.4 | Uppercase labels above titles and the AI provenance label. Line height 14px is a design-system choice. |
| `md-display` | Instrument Serif | 50 / 52 | 400 | 0.0 | Typography.displayLarge: screen titles in the large top app bar. |
| `md-hero-title` | Instrument Serif | 30 / 34 | 400 | 0.0 | Typography.headlineLarge: Today's pick and Detail title. |
| `md-headline` | Instrument Serif | 28 / 32 | 400 | 0.0 | Typography.headlineMedium: section headers, empty-state titles. |
| `md-body` | Roboto Flex | 16 / 24 | 400 | 0.0 | Typography.bodyLarge: Guide text, descriptions. |
| `md-title-medium` | Roboto Flex | 16 / 24 | 600 | 0.0 | Typography.titleMedium: tile titles, list rows, card titles. |
| `md-label-large` | Roboto Flex | 14 / 20 | 500 | 0.0 | Typography.labelLarge: buttons, chips (600 when selected). |
| `md-label-medium` | Roboto Flex | 12 / 16 | 600 | 0.0 | Typography.labelMedium: nav labels (500), provenance, metadata. |

## Spacing (pt / dp)

| Token | Value | Use |
| --- | --- | --- |
| `space-4` | 4 | Icon-to-label gap inside chips. |
| `space-8` | 8 | Chip gaps, gap between stacked title and meta. |
| `space-12` | 12 | Grid gutter between artwork tiles, list row vertical padding. |
| `space-16` | 16 | Card inner padding, Android screen margin. |
| `space-20` | 20 | iOS screen margin. |
| `space-24` | 24 | Guide card padding, gap between sections. |
| `space-32` | 32 | Gap above section headers. |
| `space-48` | 48 | Empty-state top inset, end-of-list breathing room. |

## Radius (pt / dp)

| Token | Value | Use |
| --- | --- | --- |
| `ios-radius-tile` | 20 | iOS artwork tiles and settings groups. |
| `ios-radius-card` | 24 | iOS Guide card, banners, AI status cards. |
| `ios-radius-hero` | 30 | iOS Today's pick hero. |
| `ios-radius-sheet` | 34 | iOS sheets and the tab bar capsule's outer container. |
| `ios-radius-pill` | 9999 | iOS capsules: chips, search field, glass buttons, tab bar (.capsule). |
| `md-shape-extra-small` | 4 | Shapes.extraSmall: tooltips, inner tags. |
| `md-shape-small` | 8 | Shapes.small: filter chips, inner corners of a connected button group. |
| `md-shape-medium` | 12 | Shapes.medium: small corners of the asymmetric artwork tile, footers. |
| `md-shape-large` | 16 | Shapes.large: settings cards, banners. |
| `md-shape-large-increased` | 20 | Shapes.largeIncreased: AI status cards. |
| `md-shape-extra-large` | 28 | Shapes.extraLarge: Guide card, search bar, Today's pick hero. |
| `md-shape-extra-large-increased` | 32 | Shapes.extraLargeIncreased: bottom sheets. |
| `md-shape-artwork-tile` | 40 | Large corners of the asymmetric artwork tile; the small ones use md-shape-medium. Not a Material shape role. |
| `md-shape-extra-extra-large` | 48 | Shapes.extraExtraLarge: the expressive empty-state illustration frame. |
| `md-shape-full` | 9999 | CircleShape / full: buttons, nav pill indicator, FAB-like round buttons. |

## Touch targets (pt / dp)

| Token | Value | Use |
| --- | --- | --- |
| `target-ios` | 44 | Minimum iOS hit area (HIG). |
| `target-md` | 48 | Minimum Android touch target (M3). |
