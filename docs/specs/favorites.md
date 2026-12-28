# Favorites

Saved works, always available offline.

Screens: `design/screens/{ios,android}/favorites*.webp`

## Contract

```kotlin
data class FavoritesState(
    val items: List<ArtworkUi>,
    val sort: FavoriteSort,          // Recent, Artist, Date
    val isLoading: Boolean,
)
sealed interface FavoritesIntent { ChangeSort(sort); Remove(id); Undo; OpenArtwork(id); BrowseDiscover }
sealed interface FavoritesEffect { ShowUndo(title); NavigateToDiscover; NavigateToDetail(id) }
```

## Behavior

- Reads Room only. No network, no paging.
- Favorites are never removed by cache cleanup, and their images are kept too.
- **Proposed:** removing one offers Undo.
- Empty: "Start your own gallery", with a button to Discover.
- Sort defaults to Recent and is remembered.
- **Proposed:** Recent is last saved first. Artist is A to Z by the name as the museum writes it, so "Vincent van Gogh" is under V. Date is the year of the work, oldest first. Works without an artist or a year come last.

## Accepted when

- [ ] A work saved on Detail appears here at once.
- [ ] In airplane mode the list, the images and Detail all open.
- [ ] Clearing the cache changes nothing here.
- [ ] Undo puts the work back in the same place.

## Tests

DAO: sort orders, favorites survive cache cleanup. ViewModel: empty, sort, remove and undo.
