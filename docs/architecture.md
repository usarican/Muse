# Architecture

Shared: domain, data, AI rules and ViewModels. Native: everything the user sees. Why: [ADR 0001](adr/0001-kmp-native-ui.md), [ADR 0002](adr/0002-shared-viewmodel-mvi.md).

## Modules

T4 turned the template into these modules. Gradle paths match the names: `core:domain` is `:core:domain`.

| Module | Holds | May depend on |
| --- | --- | --- |
| `core:domain` | Models, repository interfaces, use cases, `DataError`, `DomainResult`, `ThemeMode` | nothing but coroutines, kotlinx-datetime and `paging-common` |
| `core:network` | Ktor client, DTOs, exception → `DataError` | `core:domain` |
| `core:database` | Room 3, DAOs, `page_meta` | `core:domain` |
| `core:data` | Repositories, `RemoteMediator`, mappers, cache age, settings | `core:domain`, `core:network`, `core:database` |
| `core:ai` | `ArtGuide`, prompts, output checks, fallbacks, `FakeArtGuide` | `core:domain` |
| `core:design` | Design tokens as plain numbers: colors, type, sizes. No UI types. Why: [ADR 0008](adr/0008-shared-design-tokens.md) | nothing |
| `presentation` | ViewModels, State / Intent / Effect, `UiText`, `toFooter()` | `core:domain`, `core:ai` |
| `sharedLogic` | The one framework iOS imports. `sharedModules()` for Koin; in `iosMain`: `initKoin()`, `ViewModelProvider`, `PagedArtworks` | all of the above |
| `androidApp` | Compose UI, Navigation 3, ML Kit `ArtGuide` | `sharedLogic`, `presentation`, `core:domain`, `core:ai`, `core:design` |
| `iosApp` | SwiftUI, `@Observable` wrappers, Foundation Models `ArtGuide` | the `SharedLogic` framework |

- **`sharedLogic` stays.** Xcode already imports `SharedLogic`, so keeping it as the umbrella means no Xcode project change.
- **`sharedUI` is gone.** It was the Compose Multiplatform module. `androidApp` uses Jetpack Compose.
- **Build setup is in `build-logic`.** Shared modules apply `muse.kmp.library`, the app applies `muse.android.application`. A module's own build file lists only its dependencies.
- **`sharedLogic` hides what the apps must not use.** `core:ai`, `core:design`, `core:domain` and `presentation` are `api` and exported to Swift. `core:data`, `core:database` and `core:network` are `implementation`, so importing them in `androidApp` does not compile.
- **Each module has one Koin module**, such as `networkModule`. `core:domain` has none, because it may not depend on Koin, and `core:design` has nothing to inject.
- **`paging-common` in the domain is the one exception to "plain Kotlin".** A repository has to return `Flow<PagingData<Artwork>>`, and hiding that type would mean rebuilding it.

## A screen, end to end

```
Compose / SwiftUI ──Intent──▶ ViewModel ──▶ use case or repository ──▶ Room ◀── RemoteMediator ◀── Ktor
        ▲                        │
        └────── State, Effect ───┘
```

```kotlin
data class DetailState(
    val artwork: ArtworkUi?,
    val content: Content,        // sealed: Loading, Ready, Error(UiText)
    val guide: GuideState,
    val isFavorite: Boolean,
)
sealed interface DetailIntent { /* ToggleFavorite, Retry, … */ }
sealed interface DetailEffect { /* one-off: Share, … */ }
```

- `State` is a flat `data class`. Variants are `sealed interface`.
- `Effect` is for one-off events only. Anything that must survive rotation is state.
- Paged lists are a separate `Flow<PagingData<ArtworkUi>>` next to `state`, not a field in it.
- Text for the user is `UiText`, resolved by each platform.

## iOS side

- One `@Observable` wrapper per ViewModel. It reads state with `for await`, sends intents, cancels its task and clears the ViewModel in `deinit`.
- Swift cannot call reified generics, so ViewModels come from `ViewModelProvider`, not from `get<T>()`.
- `initKoin()` runs once at launch, in the `init()` of `iOSApp.swift`. T19 makes it receive the Swift `ArtGuide`.
- How Kotlin reaches Swift is decided by the T11 spike: [ADR 0003](adr/0003-swift-interop.md).

## What Views may import

A SwiftUI View never imports `SharedLogic`. It uses its wrapper's plain Swift properties and the theme's `Color.muse…`, `Font.muse…`, `MuseSpacing` and `MuseRadius`. This keeps Kotlin types out of the screens, and a change of interop method (T11) out of them too.

## Navigation

Each platform owns its own: Navigation 3 on Android, `TabView` and `NavigationStack` on iOS. Shared code never knows about routes. ViewModels take an artwork `id`.
