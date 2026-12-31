# T16 · iOS Discover and Detail
Also sets up `TabView` and the wrappers, so it merges before T17. The root also gets the overlay for `MessageCenter`: [architecture.md](../architecture.md#messages).

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [x] Every state in `design/screens/` for that screen can be reached and matches. Not seen in the app: the skeleton and errors other than being offline
- [x] The acceptance criteria in the spec are checked off
- [x] It works in light and dark and with large text. Screen reader: T22
- [x] No logic was added to the view

Also here:
- Images load through Nuke 12.8.0 already, because the museum's image server answers iOS with 403 without the `AIC-User-Agent` header, and `AsyncImage` cannot send one. T17 adds the cache size and Clear cache.
- A photo that does not load shows a broken image, and loads again with the next refresh.
- No Guide on iOS until T19, only the Demo Guide. Its switch comes with T17.
- Two gaps of Swift export, with ways around them: `SwiftExportGaps.kt` and [ADR 0003](../adr/0003-swift-interop.md).

Different from the mockups on purpose:
- The tab bar and the bar on Detail are the system's own. They get Liquid Glass with Xcode 26 or later.
- The largest text sizes have one column of works.

Open:
- A screen reader and a real iPhone were not tried: T22.
- The new Swift code has no tests, because the Xcode project has no test target yet: [T29](T29-ios-wrapper-tests.md).
