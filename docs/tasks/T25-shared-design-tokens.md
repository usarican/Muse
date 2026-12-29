# T25 · Shared design tokens
Read: `design/README.md`, `design/tokens.md`, `design/theme-code.md`, `adr/0007-platform-native-design.md`

One source for every token, in shared Kotlin, so T9 and T10 never copy a value by hand and the two platforms cannot drift.

- `core:design` holds every token as a plain number or string: colours as ARGB with light and dark, sizes as numbers. No Compose, UIKit or SwiftUI type.
- Interfaces name the roles both platforms have (`aiText`, `background`, `screenMargin`, `titleLarge`). Each platform's object gives its values, because ADR 0007 keeps two colour and shape sets. A platform-only token, like glass or `favorite`, is only in its own object.
- One AI amber per theme for both platforms: `#7A5200` and `#F2C46D`. The Muse Design System has the same change.
- A thin `MuseTheme` on each platform turns the tokens into native types and wraps the app. Both are read the same way: `MuseTheme.colors`, `.typography`, `.dimens`, `.shapes`. On iOS the theme files import `SharedLogic` for this; rule 6 says so. Fonts, artwork colours, motion and components stay in T9 and T10.

Done when:
- [x] No token value is written twice for the same meaning
- [x] A shared role that is missing on one platform does not compile
- [x] The module compiles for Android and iOS and is exported in `SharedLogic`
- [x] Tests check text contrast in both themes on both platforms
- [x] ADR 0008 records the choice: shared Kotlin, not generated files or `expect`/`actual`
- [x] Rule 6 allows the iOS theme files, and still not the Views
- [x] The Android app runs inside `MuseTheme`, and no Material role a component reads keeps its default purple
- [ ] The iOS theme files compile in Xcode and both previews look right
- [x] `theme-code.md` keeps only what is not code yet
