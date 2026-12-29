# T25 · Shared design tokens
Read: `design/README.md`, `design/tokens.md`, `design/theme-code.md`, `adr/0007-platform-native-design.md`

One source for every token, turned into Kotlin and Swift by a build step, so T9 and T10 never copy a value by hand and the two platforms cannot drift.

- `design-tokens/muse.tokens.json` at the repo root holds every token in `tokens.md`. Shared values (spacing, touch targets, font families, the type scale's sizes) appear once. Platform values stay under `ios` and `md`, because ADR 0007 keeps two colour and shape sets.
- Two layers in that file. **Semantic** tokens name a meaning once for both platforms: `ai-text`, `ai-fill`, `on-ai`, `background`, `text-primary`, `text-secondary`, `screen-margin`, `title-large`. Each one maps to a platform value, such as `ai-text` → `ios-ai` and `md-tertiary`. **Platform** tokens are the raw values in `tokens.md`. A platform-only token, like glass, has no semantic name. `favorite` is one too: only iOS has a favourite colour, and the Android heart follows `primary`, which changes with the artwork on Detail.
- Clean up the AI amber: iOS uses `#7A5200` / `#F2C46D`, Android `#7A5900` / `#F1C06A`. Make them one value per theme, checking contrast again, or write down why they differ. Change the Muse Design System first, as `tokens.md` asks.
- A Gradle task in `build-logic`, `generateDesignTokens`, writes `MuseTokens.kt` for `androidApp` and `MuseTokens.swift` for `iosApp`. Plain constants only: colours as ARGB with light and dark, sizes as numbers. Building `MuseTheme` from them stays in T9 and T10.
- The generated files are committed, so Xcode builds without running Gradle. `checkDesignTokens` fails when they are out of date, and the CI job from T5 runs it.
- `tokens.md` is generated from the same file.
- The tokens do not go through the `SharedLogic` framework: `theme-code.md` keeps colours out of shared KMP code, and rule 6 does not let theme code import the framework.

Done when:
- [x] Changing one value in the JSON and running the task changes the Kotlin file, the Swift file and `tokens.md`, and nothing else
- [ ] `MuseTokens.swift` passes `swiftc -typecheck` with the Xcode on this Mac (it needs no Liquid Glass, so it does not wait for T2): `swiftc -typecheck iosApp/iosApp/Theme/MuseTokens.swift`
- [x] Theme code uses semantic names where one exists; platform names only for platform-only roles
- [x] A semantic token that is missing on one platform fails the build
- [x] The amber is one value per theme, or `tokens.md` says why it is not
- [x] Generator tests cover a colour with alpha, a light and dark pair, and a token with a missing dark value, which fails the build
- [x] ADR 0008 records the choice: generated files, not tokens exported through `SharedLogic`
- [x] `theme-code.md` uses the generated constants instead of colour literals
