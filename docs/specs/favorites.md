# Favorites

Saved works, always available offline.

Screens: `design/screens/{ios,android}/favorites*.webp`

## Contract

```kotlin
data class FavoritesState(
    val items: List<ArtworkUi>,
    val sort: FavoriteSort,          // Recent, Artist, Date
    val content: Content,            // Loading, Ready, Error(UiText)
)
sealed interface FavoritesIntent { ChangeSort(sort); Remove(id); OpenArtwork(id); BrowseDiscover; Retry }
```

No `Effect`: opening a work and browsing Discover go through the [`Navigator`](../architecture.md#navigation).

## Behavior

- Reads Room only. No network, no paging.
- Favorites are never removed by cache cleanup, and their images are kept too. `keepFavoriteImages()` loads both sizes as soon as a work is saved, and tries missing ones again at the next start.
- Removing one offers Undo, through the [`MessageCenter`](../architecture.md#messages). It still works after the user has left the screen, and after the cache was cleared.
- Empty (`Ready` without items): "Start your own gallery", with a button to Discover.
- Sort defaults to Recent and is remembered.
- Recent is last saved first. Artist is A to Z by the name as the museum writes it, so "Vincent van Gogh" is under V. Date is the year of the work, oldest first. Works without an artist or a year come last.

## Accepted when

Ticked means seen on Android, on an emulator (T15), and on iOS, in a simulator (T17).

- [x] A work saved on Detail appears here at once.
- [x] In airplane mode the list, the images and Detail all open.
- [x] Clearing the cache changes nothing here.
- [x] Undo puts the work back in the same place. (Seen with one work. The order is tested.)

## Tests

DAO: sort orders, favorites survive cache cleanup. ViewModel: empty, sort, remove and undo.
