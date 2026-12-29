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

Settings are not in Room: they are in a DataStore file, `settings.preferences_pb`. If it cannot be read, the defaults apply.

## Tables

| Table | One row per | Notes |
| --- | --- | --- |
| `works` | work | Stored once, however many lists it is in |
| `page_meta` | query | See the paging rules. Deleting it empties the list |
| `page_works` | work in a list | Keeps the order. A work is in a list once |
| `favorites` | favorite | SQLite refuses to delete a work that is in here |
| `recent_searches` | search text | Not part of the cache |

- **Every call asks the API for the same fields.** Saving a work replaces the whole row, so a list that asked for less would erase the description that Detail needs offline.
- **Descriptions are saved in HTML**, as the museum sends them. `core:data` turns them into plain text on the way out, so a fix there also reaches saved works.
- `dateStart` is there for sorting, because `dateDisplay` is free text such as "c. 1890".
- Schemas are in `core/database/schemas/`, committed. Until the first release the version stays 1. After it, a change to a table needs a new version and a migration. Never use a destructive migration: it deletes the favorites.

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

1. A page of works and its `page_meta` row are written in one transaction. `page_meta` holds `nextPage`, `totalPages` and `cachedAt`; the key is the query (empty for Discover). `cachedAt` is the time of the first page: later pages do not make the list younger.
2. `prefetchDistance` is 6. It counts works that are already saved. Paging asks the museum for the next page as soon as it has read the last saved one, so requests start earlier than 6 works before the end: a new list loads three pages at once.
3. In SwiftUI each item's `.onAppear` calls `onItemVisible(index)`. That must read `presenter[index]`, which triggers loading. `peek()` does not.
4. `LoadState.Error` carries a `Throwable`, so the mediator wraps `DataError` in `DataErrorException` and `toFooter()` unwraps it.
5. `RemoteMediator.initialize()` refreshes only when the data is past its cache age.
6. The end is reached at `totalPages` **or** at the API's 1,000-record search limit, whichever comes first.
7. The key of a search is its words in lower case, without extra spaces. Blank words find nothing and send no request.
8. Clearing the cache restarts the lists that are open. Without that, a list that had reached its end would stay empty.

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

`core:network` maps Ktor exceptions, `core:database` maps SQLite ones with `toLocalDataError()`. `presentation` maps `DataError` to `UiText`. `CancellationException` is always rethrown.

Every connection problem that is not a timeout is `NoInternet`, also when the museum's server cannot be reached. An answer that is not JSON, such as a Wi-Fi login page, is `Serialization`.

| Situation | What the user sees |
| --- | --- |
| No saved data, load fails | Full-screen error with Try again |
| Saved data, refresh fails | Data stays, banner or snackbar with Retry |
| Saved data, no connection | Data stays, "Offline · showing saved works" |
| Next page fails | Footer error with Retry, scroll position kept |
| Search fails | Query and chips kept, Try again |

## Required tests

- Mediator returns `endOfPaginationReached` on the last page and at the 1,000 limit (a fake `ArtworkApi` + in-memory Room; `MockEngine` tests the real one in `core:network`).
- `toFooter()` produces all five states.
- No network with saved data gives `Offline`.
- `PagedArtworks` asks for page 2 when the last item becomes visible.
- Clearing the cache keeps favorites.
