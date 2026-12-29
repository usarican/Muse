# Design

- [tokens.md](tokens.md): colors, type, spacing, shapes. Generated from `design-tokens/muse.tokens.json`: edit that file, not this one
- [theme-code.md](theme-code.md): first draft of `MuseTheme` for Compose and SwiftUI
- [screens/](screens): every state of every screen, `ios/` and `android/`

The screens show iOS in dark and Android in light. Both platforms ship both themes; take the other one from the tokens. Artwork is replaced by plain color, and the works named in the mockups are sample text.

## Rules

1. Titles use Instrument Serif. Everything else uses SF Pro on iOS and Roboto Flex on Android.
2. Amber means AI, and nothing else is amber. It is never re-seeded from the artwork.
3. Glass is for navigation and controls on iOS, never for content. No glass on Android.
4. Text contrast is at least 4.5:1.
5. Touch targets: 44 pt on iOS, 48 dp on Android.
6. Text scales with the system font size.
7. Reduced motion turns off the zoom transition, shimmer and blinking caret.
8. Every image has a label: title and artist.

## Where the screens differ from the specs

The spec wins. Known differences:

- Settings shows a single theme value. The app offers System / Light / Dark.
- "42 MB" of cache is a sample value.
