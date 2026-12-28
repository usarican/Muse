# Data layer

Offline-first: [ADR 0004](adr/0004-offline-first.md). Paging: [ADR 0005](adr/0005-paging-3.md). API rules: [api.md](api.md).

## Flow

1. The UI observes Room, so saved works show at once.
2. If they are older than the cache age, a refresh starts in the background.
3. The network result is written to Room, and the UI updates from there.
4. If the refresh fails, the data stays on screen and the screen says how old it is.

| Data | Cache age (starting value) |
| --- | --- |
| Discover list, artwork detail | 24 h |
| Search results | 1 h |
| Favorites | never expire, never cleared with the cache |

## Paging

| Part | Module | Job |
| --- | --- | --- |
| `ArtworkRemoteMediator` | `core:data` | Loads a page, writes it to Room |
| `PagingSource` | `core:database` | Reads saved works |
| `Pager` | `core:data` | Joins both into `Flow<PagingData<Artwork>>` |
| `toFooter()` | `presentation` | `CombinedLoadStates` → `Footer` |
| `collectAsLazyPagingItems()` | `androidApp` | Feeds the Compose list |
| `PagedArtworks` | `sharedLogic`, `iosMain` | `PagingDataPresenter` → a plain list and `Footer` for SwiftUI |

```kotlin
sealed interface Footer {
    data object Idle : Footer
    data object LoadingMore : Footer
    data class Error(val error: UiText) : Footer
    data object EndReached : Footer
    data class Offline(val savedAgo: UiText) : Footer
}

fun CombinedLoadStates.toFooter(savedAgo: UiText?): Footer

class PagedArtworks(paging: Flow<PagingData<ArtworkUi>>, scope: CoroutineScope) {
    val items: StateFlow<List<ArtworkUi>>
    val footer: StateFlow<Footer>
    fun onItemVisible(index: Int)
    fun retry()
    fun refresh()
}
```

Rules:

1. A page of works and its `page_meta` row are written in one transaction. `page_meta` holds `nextPage`, `totalPages` and `cachedAt`; the key is the query (empty for Discover).
2. `prefetchDistance` is 6.
3. In SwiftUI each item's `.onAppear` calls `onItemVisible(index)`. That must read `presenter[index]`, which triggers loading. `peek()` does not.
4. `LoadState.Error` carries a `Throwable`, so the mediator wraps `DataError` in `DataErrorException` and `toFooter()` unwraps it.
5. `RemoteMediator.initialize()` refreshes only when the data is past its cache age.
6. The end is reached at `totalPages` **or** at the API's 1,000-record search limit, whichever comes first.

Fallback: if the iOS bridge does not work in the T11 spike, paging becomes a small state machine in the shared ViewModel. `Footer` and the screens stay the same.

## Errors

```kotlin
sealed interface DataError {
    sealed interface Remote : DataError {
        data object NoInternet : Remote
        data object Timeout : Remote
        data class Server(val code: Int) : Remote
        data object Serialization : Remote
    }
    sealed interface Local : DataError {
        data object DiskFull : Local
        data object Unknown : Local
    }
}
```

`core:network` maps Ktor exceptions, `core:database` maps SQLite ones. `presentation` maps `DataError` to `UiText`. `CancellationException` is always rethrown.

Every connection problem that is not a timeout is `NoInternet`, also when the museum's server cannot be reached. An answer that is not JSON, such as a Wi-Fi login page, is `Serialization`.

| Situation | What the user sees |
| --- | --- |
| No saved data, load fails | Full-screen error with Try again |
| Saved data, refresh fails | Data stays, banner or snackbar with Retry |
| Saved data, no connection | Data stays, "Offline · showing saved works" |
| Next page fails | Footer error with Retry, scroll position kept |
| Search fails | Query and chips kept, Try again |

## Required tests

- Mediator returns `endOfPaginationReached` on the last page and at the 1,000 limit (`MockEngine` + in-memory Room).
- `toFooter()` produces all five states.
- No network with saved data gives `Offline`.
- `PagedArtworks` asks for page 2 when the last item becomes visible.
- Clearing the cache keeps favorites.
