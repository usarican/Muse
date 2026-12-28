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
    val recent: List<String>,
    val content: SearchContent,      // Start, Loading, Results, Empty(removable: FilterChip?), Error(UiText)
)
sealed interface SearchAction {
    ChangeQuery(text); Submit; RemoveChip(chip); UseKeywords; Clear; ClearRecent; Retry; OpenArtwork(id)
}
```

`SearchIntent` is already the domain type for an interpreted query, so this screen's MVI intent is called `SearchAction`.

## Behavior

- Smart search runs on submit, not while typing. Keyword search is debounced by 300 ms.
- **Proposed:** the values of the remaining chips are joined into one search. A work must contain all the words: see [api.md](../api.md). Color as a real API filter comes later; the `color` field exists, in HSL.
- Removing a chip searches again. Removing the last one goes back to the start.
- `interpret()` returns null or AI is not available: search by keywords, no chips, no amber.
- No results: name the narrowest chip and offer to remove it, or to search by keywords.
- **Proposed:** the last 10 searches are kept on the device.
- **Proposed:** the microphone in the mockup is left out. The system keyboard has dictation.
- Results follow the same public domain rule as Discover.

## Accepted when

- [ ] A sentence becomes chips, and the results match them.
- [ ] Everything works with AI turned off.
- [ ] An error keeps the query and the chips.
- [ ] A slow answer to an old query never replaces a newer one.
- [ ] Results page like Discover.

## Tests

ViewModel: chips, removal, null interpretation, error keeps input, old answer dropped. Paging key includes the query.
