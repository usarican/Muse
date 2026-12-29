# Muse

Open-source Kotlin Multiplatform app for browsing the Art Institute of Chicago collection. Shared logic in Kotlin, native UI on each side: Jetpack Compose on Android, SwiftUI on iOS. Works offline. AI runs on the device.

This file holds only what applies to every task. Details are in `docs/`: open the file that matches your task, not all of them.

## Where to look

| When you | Read |
| --- | --- |
| pick up a task | `docs/tasks/README.md`, then its file, `docs/tasks/T<n>-….md` |
| add or move a module, or touch a ViewModel | `docs/architecture.md` |
| add or upgrade a dependency | `docs/libraries.md` |
| touch network, cache, paging or errors | `docs/data.md` |
| call the museum API | `docs/api.md` |
| touch the Guide or smart search | `docs/on-device-ai.md` |
| write a test, change lint or CI | `docs/quality.md` |
| build or change a screen | `docs/specs/<screen>.md`, `docs/design/README.md` |
| add or change a color, text style or size | `docs/design/tokens.md` |
| wonder why something is the way it is | `docs/adr/README.md` |
| work with agents, branches and PRs | `docs/workflow.md` |

## Commands

```bash
./gradlew :androidApp:assembleDebug            # Android app
./gradlew testAndroidHostTest                  # shared tests, every module
./gradlew :sharedLogic:iosSimulatorArm64Test   # iOS side of shared code, macOS only
```

The iOS app is built from `iosApp/` in Xcode.

## Rules that never change

1. `core:domain` imports no Ktor, Room, Android or Apple API.
2. Network results go to Room first. The UI only observes the database.
3. Exceptions become `DataError` in the module where they happen. They never reach a ViewModel.
4. Screens use MVI: one `State`, one `Intent`, one `Effect` type. No generics in `State`.
5. Views draw `State` and send `Intent`. No business logic in Compose or SwiftUI.
6. On iOS only the `@Observable` wrappers, the theme files, `iOSApp.swift` (for `initKoin()`) and the Swift `ArtGuide` import the shared framework. Views never do.
7. Every feature works without AI. Amber marks AI content and nothing else.
8. Every error state offers a retry.
9. Tests use fakes, not a mocking library.
10. The repo is public: no keys, tokens or personal contact details in code, docs or logs.
11. UI code reads colors, text styles, sizes and corners only from `MuseTheme`, on both platforms. No literals, and no `MaterialTheme.colorScheme` or `.typography` outside the theme files. A missing value is added first: `docs/design/tokens.md`.

## Done means

- The acceptance criteria in the task and the spec are met.
- New logic has tests, and the commands above pass. Say which ones you ran and which you could not run.
- The PR covers one task, and its status is updated in `docs/tasks/`.
- If a decision changed, there is a new ADR, and the doc it affects is updated in the same PR.

If a doc and the code disagree, say so. Do not silently follow either one.
