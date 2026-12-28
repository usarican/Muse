# Wave 3 · Screens

Each task reads its specs, `design/README.md` and the matching screens. The Android tasks do not wait for iOS.

A screen task is done when:
- [ ] Every state in `design/screens/` for that screen can be reached and matches
- [ ] The acceptance criteria in the spec are checked off
- [ ] It works in light and dark, with large text and with a screen reader
- [ ] No logic was added to the view

## T14 · Android Discover and Detail
Also sets up Navigation 3 and the tab structure, so it merges before T15.

## T15 · Android Search, Favorites, Settings
Includes the Demo Guide switch.

## T16 · iOS Discover and Detail ⏸
Also sets up `TabView`, the wrappers and `initKoin()`, so it merges before T17.

## T17 · iOS Search, Favorites, Settings ⏸

## T18 · Android `ArtGuide` with ML Kit
Read: `on-device-ai.md`

- [ ] `checkStatus()` maps to all four `GuideAvailability` states
- [ ] On the emulator it reports `Unsupported` and does not crash
- [ ] Broken JSON falls back to keywords
- [ ] The PR says that real output was not verified on a phone

## T19 · iOS `ArtGuide` with Foundation Models ⏸
Read: `on-device-ai.md`

- [ ] Availability maps to all four states
- [ ] Text streams in the simulator with the Mac's model
- [ ] `SearchIntent` comes from `@Generable`
- [ ] Cancelling in Kotlin stops the Swift session
