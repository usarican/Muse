# T9 · Android theme and components
Waits for T25. Read: `design/README.md`, `design/tokens.md`, `design/theme-code.md`

- `MuseTheme` exists since T25: light and dark from `core:design`. Add the font files with their licenses, colours from the artwork with locked AI roles, and reduced motion.
- Artwork tile, button, chip, banner, empty state, list footer, Guide card, settings row, search field, navigation bar.

Done when:
- [x] No colour, size or radius literal outside `core:design`
- [x] Each component has a light and a dark preview, and one with large text
- [x] The preview matches `design/screens/android/`
- [x] `theme-code.md` loses its Kotlin half, because the code is now the source

For T14 and T15:
- `ArtworkTheme` needs the main color of the image. The museum sends one (`color`, in HSL), but `core:data` drops it: either save it with the work, or take it from the loaded bitmap.
- Where the mockups and the token notes disagreed about corners, the mockups won: banners and settings groups use `largeIncreased`, list footers use `extraLarge`.
- Icons are Material Symbols, so some differ a little from the mockups.
- Open: does TalkBack announce a finished Guide answer once? The code asks for it, but only a device can show it (T22).
