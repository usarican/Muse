# T29 · Tests for the iOS wrappers
Left open by T16 and T17. `ios.yml` runs them.

Read: `quality.md`, `architecture.md`.

- [x] A Swift Testing target in `iosApp.xcodeproj` that runs with `xcodebuild test`
- [x] `AppModel`: open, back and select from the `Navigator`; a double tap opens a work once; messages are shown one after the other, and their action is performed
- [x] `DetailModel` and `DiscoverModel`: state arrives, `deinit` cancels and closes the ViewModel
- [x] `ArtworkImage`: a work without a photo is not shown as a broken image
- [x] `SearchModel`: the field follows the ViewModel when a filter or Clear changes the search. `FavoritesModel` and `SettingsModel`: state arrives, `deinit` closes
- [x] `MuseumImages`: size and clear leave the images of favorites alone, save loads only what is missing

Found on the way: Undo does not bring a favorite back after the cache was cleared. That is [T31](T31-undo-after-clear-cache.md).
