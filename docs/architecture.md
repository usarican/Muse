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
| `core:ai` | `ArtGuide`, prompts, output checks, fallbacks, `FakeArtGuide`, `SwitchedArtGuide` | `core:domain` |
| `core:design` | Design tokens as plain numbers: colors, type, sizes. No UI types. Why: [ADR 0008](adr/0008-shared-design-tokens.md) | nothing |
| `presentation` | ViewModels, State / Intent / Effect, `UiText`, `toFooter()`, `MessageCenter` | `core:domain`, `core:ai` |
| `sharedLogic` | What iOS builds from. `sharedModules()` for Koin; in `iosMain`: `initKoin()`, `ViewModelProvider`, `PagedArtworks` and the flows for the Swift `ArtGuide` | all of the above |
| `androidApp` | Compose UI, Navigation 3, ML Kit `ArtGuide` | `sharedLogic`, `presentation`, `core:domain`, `core:ai`, `core:design` |
| `iosApp` | SwiftUI, `@Observable` wrappers, Foundation Models `ArtGuide` | `SharedLogic`, and the Swift modules it exports |

- **`sharedLogic` stays.** Xcode already imports `SharedLogic`, so keeping it as the umbrella means no Xcode project change.
- **`sharedUI` is gone.** It was the Compose Multiplatform module. `androidApp` uses Jetpack Compose.
- **Build setup is in `build-logic`.** Shared modules apply `muse.kmp.library`, the app applies `muse.android.application`. A module's own build file lists only its dependencies.
- **`sharedLogic` hides what the apps must not use.** `core:ai`, `core:design`, `core:domain` and `presentation` are `api` and exported to Swift. `core:data`, `core:database` and `core:network` are `implementation`, so importing them in the main sources of `androidApp` does not compile. Only its tests also depend on `core:network`, because `FakeMuseum` implements `ArtworkApi`.
- **Each module has one Koin module**, such as `networkModule`. Each app adds what only the platform knows: its `ArtGuide`, its `ImageCache`, and an `AppInfo` with the version and whether it is a debug build. `core:domain` has none, because it may not depend on Koin, and `core:design` has nothing to inject.
- **`paging-common` in the domain is the one exception to "plain Kotlin".** A repository has to return `Flow<PagingData<Artwork>>`, and hiding that type would mean rebuilding it.

## A screen, end to end

```
Compose / SwiftUI ──Intent──▶ ViewModel ──▶ use case or repository ──▶ Room ◀── RemoteMediator ◀── Ktor
        ▲                        │
        └────── State, Effect ───┘
```

```kotlin
data class FavoritesState(
    val items: List<ArtworkUi>,
    val sort: FavoriteSort,
    val content: Content,        // sealed: Loading, Ready, Error(UiText)
)
sealed interface FavoritesIntent { /* ChangeSort, Remove, Retry, … */ }
sealed interface DetailEffect { /* one-off: ShareArtwork, … */ } // only if the screen has any
```

- `State` is a flat `data class`. Variants are `sealed interface`.
- `Effect` is for one-off events only. Anything that must survive rotation is state.
- Paged lists are a separate `Flow<PagingData<ArtworkUi>>` next to `state`, not a field in it. How the two talk: [data.md](data.md#paging).
- Text for the user is `UiText`, resolved by each platform. It is a sealed type, so a missing text does not compile in Kotlin.
- ViewModels are Koin factories. `DetailViewModel` needs `parametersOf(id, openGuide)`.

## Messages

Short messages that must outlive the screen that caused them go through one `MessageCenter`, a singleton in `presentation`. Why: [ADR 0009](adr/0009-message-center.md).

| Goes through `MessageCenter` | Stays in the screen |
| --- | --- |
| "Removed · Undo" | Share, `RefreshList`: `Effect` |
| A refresh that failed, with Retry | Full-screen errors, banners, footers: `State` |
| Something could not be saved | A used up AI quota: the Guide card |
| "Cache cleared" | |

- The root of each UI collects `messages` and shows them one after the other with its own component: `SnackbarHost` on Android (T14), an overlay on iOS (T16).
- When the user taps the button, call `perform(action)`. It runs even if the screen is gone.
- There is no replay: a message sent while nobody collects is lost. So nothing the user must not miss belongs here.

## iOS side

- One `@Observable` wrapper per ViewModel. It reads state with `for await`, sends intents, cancels its task and clears the ViewModel in `deinit`.
- Swift cannot call reified generics, so ViewModels come from `ViewModelProvider`, not from `get<T>()`.
- `initKoin(imageCache)` runs once at launch, in the `init()` of `iOSApp.swift`. T19 makes it receive the Swift `ArtGuide` too.
- Kotlin reaches Swift through Swift export: [ADR 0003](adr/0003-swift-interop.md). Read a flow with `asAsyncSequence()` and a sealed type with `sealedType()`.
- Swift export has gaps that the compiler does not report. Before you read a list of enums or a property called `description`, see `SwiftExportGaps.kt`.
- `AppModel` follows the `Navigator` and the `MessageCenter`. There is one, made in `iOSApp.swift`.
- A wrapper ends its ViewModel with `ViewModelProvider.close()`. A paged list comes from `pagedArtworks(viewModel)` and ends with it.

## What Views may import

A SwiftUI View never imports `SharedLogic` or a module that comes with it (`Presentation`, `CoreDesign`, `CoreAi`, `CoreDomain`). It uses its wrapper's plain Swift properties and `MuseTheme.colors`, `.typography`, `.dimens` and `.shapes`. This keeps Kotlin types out of the screens, and a change of interop method out of them too.

## Navigation

ViewModels decide where to go, each platform owns how. Why: [ADR 0010](adr/0010-shared-navigator.md).

- `Navigator` is a singleton in `presentation`. A ViewModel calls `open(Route)`, `back()` or `select(Tab)`. No screen passes navigation callbacks around.
- The root of each UI collects `commands`, in one place only, and applies them to its own back stacks: `BackStacks` with Navigation 3 on Android, `TabView` and `NavigationStack` on iOS (T16).
- **Stays native:** the stacks and saving them, the system's Back and swipe back, taps on the tab bar, animations.
- A new screen on top of a tab is a new `Route`. Then the `when` in both roots has to handle it.
