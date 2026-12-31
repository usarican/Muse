# Search

Describe what you want to see, in words.

Screens: `design/screens/{ios,android}/search-*.webp`, `error-search`

## Contract

```kotlin
val results: Flow<PagingData<ArtworkUi>>

data class SearchState(
    val query: String,
    val chips: List<FilterChip>,     // kind, label
    val isSmart: Boolean,            // the model understood the query
    val isSmartSearchAvailable: Boolean,
    val isDemoGuide: Boolean,
    val recent: List<String>,
    val content: SearchContent,      // Start, Loading, Results, Empty(removable: FilterChip?), Error(UiText)
    val footer: Footer,
)
sealed interface SearchAction {
    ListChanged(loadStates, itemCount); ChangeQuery(text); Submit; RemoveChip(chip); UseKeywords; Clear
    ClearRecent; Retry; OpenArtwork(id); BrowseFavorites
}
sealed interface SearchEffect { RetryList }
```

`SearchIntent` is already the domain type for an interpreted query, so this screen's MVI intent is called `SearchAction`, sent with `onAction()`. A tap on a recent search or a suggestion is `ChangeQuery` and then `Submit`.

## Behavior

- Smart search runs on submit, not while typing. Keyword search is debounced by 300 ms.
- The values of the remaining chips are joined into one search. A work must contain all the words: see [api.md](../api.md). Color as a real API filter comes later; the `color` field exists, in HSL.
- Removing a chip searches again. Removing the last one goes back to the start.
- `interpret()` returns null or AI is not available: search by keywords, no chips, no amber.
- No results: name the narrowest chip and offer to remove it, or to search by keywords. The narrowest is a guess, in this order: mood, color, period, keyword, subject. Museum records rarely name a mood, and asking the museum again without each chip would cost a request per chip. With one chip left there is none to name.
- Submitted searches are remembered, typed ones are not. The last 10 are kept on the device.
- The microphone in the mockup is left out. The system keyboard has dictation.
- An error offers Try again, and the favorites, which open without a connection.
- The suggestions at the start have to find works by keywords too, for phones without the model.
- Results follow the same public domain rule as Discover.

## Accepted when

Ticked means seen on Android, on an emulator (T15), and on iOS, in a simulator (T17). Not seen on iOS: a second page of results, and errors other than being offline.

- [x] A sentence becomes chips, and the results match them.
- [x] Everything works with AI turned off.
- [x] An error keeps the query and the chips.
- [x] A slow answer to an old query never replaces a newer one. (Tested in the ViewModel, not by eye.)
- [x] Results page like Discover.

## Tests

ViewModel: chips, removal, null interpretation, error keeps input, old answer dropped. Paging key includes the query.
