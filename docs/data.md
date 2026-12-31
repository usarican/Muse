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
| `todays_pick` | – | At most one: the day and the work on top of Discover |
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
| `toFooter()` | `presentation` | `CombinedLoadStates` → `Footer`, which is part of the screen's state |
| `collectAsLazyPagingItems()` | `androidApp` | Feeds the Compose list |
| `PagedArtworks` | `sharedLogic`, `iosMain` | `PagingDataPresenter` → a plain list for SwiftUI, and its load states for the ViewModel |

```kotlin
sealed interface Footer {
    data object Idle : Footer
    data object LoadingMore : Footer
    data class Error(val error: UiText) : Footer
    data object EndReached : Footer
    data class Offline(val savedAgo: UiText) : Footer
}

fun CombinedLoadStates.toFooter(savedAgo: UiText?): Footer

class PagedArtworks(
    paging: Flow<PagingData<ArtworkUi>>,
    scope: CoroutineScope,
    onListChanged: (CombinedLoadStates, itemCount: Int) -> Unit,
) {
    val items: StateFlow<List<ArtworkUi>>
    fun onItemVisible(index: Int)
    fun retry()
    fun refresh()
}
```

**How a screen and its list talk.** Only the list on screen knows its load states, and only the ViewModel may decide what they mean:

- Whenever the load states or the item count change, the screen sends them as `ListChanged`. The ViewModel turns them into `content`, `banner` and `footer`.
- `RefreshList` and `RetryList` are effects. The screen answers them with `refresh()` and `retry()` on the list.
- An empty list is "No results" only when the database says that the museum's answer was empty (`observeSavedList()`). Right after a load the list is empty for a moment too, because it has not read the new works yet.

Rules:

1. A page of works and its `page_meta` row are written in one transaction. `page_meta` holds `nextPage`, `totalPages` and `cachedAt`; the key is the query (empty for Discover). `cachedAt` is the time of the first page: later pages do not make the list younger.
2. `prefetchDistance` is 6. It counts works that are already saved. Paging asks the museum for the next page as soon as it has read the last saved one, so requests start earlier than 6 works before the end: a new list loads three pages at once.
3. In SwiftUI each item's `.onAppear` calls `onItemVisible(index)`. That must read `presenter[index]`, which triggers loading. `peek()` does not.
4. `LoadState.Error` carries a `Throwable`, so the mediator wraps `DataError` in `DataErrorException` and `toFooter()` unwraps it.
5. `RemoteMediator.initialize()` refreshes only when the data is past its cache age.
6. The end is reached at `totalPages` **or** at the API's 1,000-record search limit, whichever comes first.
7. The key of a search is its words in lower case, without extra spaces. Blank words find nothing and send no request.
8. Clearing the cache restarts the lists that are open. Without that, a list that had reached its end would stay empty.
9. **Placeholders are on.** After every new page Paging reads the list again around the visible works and forgets those far above. Placeholders keep their place, so the list does not jump. On Android an item can be null for a moment: show the skeleton tile. On iOS `PagedArtworks` keeps the works it had, and they are never null.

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

**Reading can fail too.** Every flow of a repository is a `Flow<DomainResult<…, DataError.Local>>`. A `Failure` is its last item, so a retry collects the flow again. In a paged list it is a `LoadState.Error`, as in rule 4. `MuseDatabase` also has a handler for the errors that Room throws in its own coroutines: without it, a damaged file crashes the app.

Every connection problem that is not a timeout is `NoInternet`, also when the museum's server cannot be reached. An answer that is not JSON, such as a Wi-Fi login page, is `Serialization`.

| Situation | What the user sees |
| --- | --- |
| No saved data, load fails | Full-screen error with Try again |
| Saved data, refresh fails | Data stays, banner or snackbar with Retry |
| Saved data, no connection | Data stays, "Offline · showing saved works" |
| Next page fails | Footer error with Retry, scroll position kept |
| Search fails | Query and chips kept, Try again |
| The database cannot be read | Full-screen error with Try again |
| Saving something fails | A message, and the screen shows what is really saved |

## Required tests

- Mediator returns `endOfPaginationReached` on the last page and at the 1,000 limit (a fake `ArtworkApi` + in-memory Room; `MockEngine` tests the real one in `core:network`).
- `toFooter()` produces all five states.
- No network with saved data gives `Offline`.
- A database that cannot be read is a `Failure`, not an exception.
- `PagedArtworks` asks for page 2 when the last item becomes visible.
- Clearing the cache keeps favorites.

## Images

Images are not in Room. Each platform's image library loads them and keeps them on disk, and `ImageCache` in `core:domain` is what the shared code knows of it: `size`, `clear` and `save`, each told which URLs belong to favorites. Android has `CoilImageCache`, iOS has `MuseumImages`, in Swift with Nuke.

- `ArtworkRepository` adds the images to the cache size and to Clear cache.
- `keepFavoriteImages()` runs as long as the app and saves the images of favorites, so they open offline.
- Nothing in `ImageCache` fails. An image that is missing is only a picture less.
