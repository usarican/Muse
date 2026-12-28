# Wave 1 · Building blocks

T6, T7, T8 and T9 can run at the same time. They share only the version catalog.

## T6 · `core:network`
Read: `api.md`, `data.md` (Errors)

- Ktor client: timeout, `AIC-User-Agent`, JSON that ignores unknown keys, OkHttp on Android and Darwin on iOS.
- DTOs and calls: list, search, one work.
- Exceptions → `DataError`.

Done when:
- [ ] Real responses are saved as fixtures, and `api.md` is corrected from them
- [ ] `MockEngine` tests cover success, no connection, timeout, 4xx, 5xx, broken JSON and a null `image_id`
- [ ] No contact address is in the repo

## T7 · `core:database`
Read: `data.md`

- Room 3: works, favorites, `page_meta`, recent searches.
- DAOs that return `Flow` and `PagingSource`. Page and meta are written in one transaction.
- Schema export is on and committed.

Done when:
- [ ] A Room build with KSP and Kotlin 2.5.0 passes (check this first)
- [ ] In-memory tests cover order, transaction, favorite sort orders, and cache cleanup that keeps favorites

## T8 · `core:ai`
Read: `on-device-ai.md`

- `ArtGuide`, `GuideAvailability`, `GuideError`, prompts, output checks, fallbacks.
- `FakeArtGuide` that streams saved text and can go through all four states.

Done when:
- [ ] Tests cover each prompt, broken JSON, an empty answer and cancelling a stream
- [ ] Nothing here imports a platform API

## T9 · Android theme and components
Read: `design/README.md`, `design/tokens.md`, `design/theme-code.md`

- `MuseTheme` with light and dark, fonts with their license files.
- Artwork tile, button, chip, banner, empty state, list footer, Guide card, settings row, search field, navigation bar.

Done when:
- [ ] Each component has a light and a dark preview, and one with large text
- [ ] The preview matches `design/screens/android/`
- [ ] `theme-code.md` loses its Kotlin half, because the code is now the source

## T10 · iOS theme and components ⏸
Waits for T2. Read: the same as T9.

- The same set in SwiftUI. Glass comes from the system APIs, not from drawn blur.

Done when:
- [ ] Previews in light, dark and a large Dynamic Type size
- [ ] They match `design/screens/ios/`
- [ ] `theme-code.md` is deleted
