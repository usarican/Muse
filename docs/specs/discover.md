# Discover

Browse the collection: today's pick on top, an endless grid below.

Screens: `design/screens/{ios,android}/discover*.webp`, `error-no-connection`, `error-refresh`, `error-next-page`

## Contract

```kotlin
val artworks: Flow<PagingData<ArtworkUi>>

data class DiscoverState(
    val todaysPick: ArtworkUi?,
    val isTodaysPickFavorite: Boolean,
    val isGuideAvailable: Boolean,
    val content: Content,            // Loading, Ready, Error(UiText)
    val banner: Banner?,             // Offline, RefreshFailed(savedAgo)
    val footer: Footer,
    val isRefreshing: Boolean,
)
sealed interface DiscoverIntent {
    ListChanged(loadStates, itemCount); Refresh; Retry; ToggleTodaysPickFavorite; OpenArtwork(id); OpenGuide(id)
}
sealed interface DiscoverEffect { RefreshList; RetryList }
```

## Behavior

- Works come from `/artworks/search`, filtered to public domain works with an image. The plain listing cannot filter and is sorted by last update.
- Today's pick is chosen once per local day from the first page and saved, so it stays the same all day, also offline. It changes at midnight, also while the screen is open, and is never the same two days in a row.
- The Guide button on today's pick is hidden when the Guide is `Unsupported`. Opening Discover only checks the device and never downloads the model.
- The filter button in the header is left out of the first version. The design does not say what it opens.
- A failed refresh sends a message with Retry. Being offline sends one only if the user pulled to refresh, because the banner already says it.
- The offline banner needs a request that failed. With works younger than 24 hours that is the next page, not the launch.
- `ListChanged`, `RefreshList` and `RetryList`: see "How a screen and its list talk" in [data.md](../data.md).
- Footer states and paging rules: [data.md](../data.md).

## Accepted when

Ticked means seen on Android, on an emulator (T14), and on iOS, in a simulator (T16). Not seen on iOS: the skeleton, and a failure other than being offline.

- [x] First launch online shows a skeleton, then content.
- [x] First launch offline shows the full-screen error, and Try again works once the network is back.
- [x] A later launch offline shows saved works at once, with the offline banner.
- [x] A failed refresh keeps the works and says how old they are.
- [x] A failed next page shows Retry in the footer and keeps the scroll position.
- [x] The next page starts loading 6 items before the end. (Set in `core:data`, not measured on screen.)
- [x] Coming back from Detail returns to the same position.

## Tests

ViewModel: loading, ready, error without cache, banner with cache, a message once per failure. Repository: today's pick stable within a day and different after midnight. UI: each state above.
