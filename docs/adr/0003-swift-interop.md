# 0003 · Swift interop

Open · decided by the T11 spike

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
To be written.

## Consequences
Only the wrappers, the theme files ([ADR 0008](0008-shared-design-tokens.md)), `iOSApp.swift` and the Swift `ArtGuide` touch Kotlin, so changing our mind later costs those files, not the screens.
