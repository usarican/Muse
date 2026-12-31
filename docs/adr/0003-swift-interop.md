# 0003 · Swift interop

Accepted · 30 Dec 2026, after the T11 spike

## Context
SwiftUI has to read Kotlin flows and sealed types, and Swift has to implement `ArtGuide`.

| | Swift export | SKIE |
| --- | --- | --- |
| Status | Beta. Needs Kotlin 2.5 and iOS 18 | Mature, works on top of the Objective-C export |
| Flow → `AsyncSequence` | Yes | Yes |
| Sealed type → Swift enum | Yes | Yes |
| Swift implements a Kotlin interface | Documented | Yes, through Objective-C |
| Risk | Build and tooling problems | Follows new Kotlin versions with a delay |

## Spike (2 hours)
1. Turn on Swift export with Kotlin 2.5.0.
2. Read a `StateFlow<DiscoverState>` in Swift with `for await`.
3. Handle `Footer` with an exhaustive `switch`.
4. Implement `ArtGuide` in Swift, including the method that returns a Flow.
5. Show two pages with `PagedArtworks`.

If all five work, use Swift export. If not, use SKIE 0.10.17. If only step 4 fails, streaming becomes an `onToken` callback.

## Decision
Swift export. All five steps worked in the iOS 18.5 simulator with Xcode 16.4, with the real `DiscoverViewModel` and works from the museum.

| Step | Result |
| --- | --- |
| Turn it on | One `export { swift { … } }` block in `sharedLogic`, and `embedSwiftExportForXcode` in the Xcode build phase |
| `StateFlow` | `for try await state in viewModel.state.asAsyncSequence()`, fully typed, no casts |
| `Footer` | `switch state.footer.sealedType()` without a `default` |
| `ArtGuide` in Swift | Works. The class inherits from `KotlinBase`. Swift cannot create a flow, so `guideAnswers()` and `GuideAvailabilityHolder` do it. Cancelling in Kotlin cancels the Swift `Task` |
| `PagedArtworks` | Pages load while scrolling |

## Consequences
- Every Kotlin module is its own Swift module: `CoreDesign`, `CoreAi`, `CoreDomain`, `Presentation` and `SharedLogic`. A file imports the ones it uses.
- Swift export is Beta. SKIE stays the way back.
- It needs iOS 18, which is our minimum anyway.
- Two gaps found in T16, both only at run time. Properties with the name `description` are left out, and in Swift that name is then the text of the whole object. Reading a list of enums crashes. `SwiftExportGaps.kt` has functions for both. `ArtworkRecord` has a `description` too, which T19 needs.
- Not tried: a real device, and Xcode 27.

Only the wrappers, the theme files ([ADR 0008](0008-shared-design-tokens.md)), `iOSApp.swift` and the Swift `ArtGuide` touch Kotlin, so changing our mind later costs those files, not the screens.
