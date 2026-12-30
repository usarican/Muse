# T29 · Tests for the iOS wrappers
Left open by T16. The Xcode project has no test target yet, and T21 needs one for `xcodebuild test`.

Read: `quality.md`, `architecture.md`.

- [ ] A Swift Testing target in `iosApp.xcodeproj` that runs with `xcodebuild test`
- [ ] `AppModel`: open, back and select from the `Navigator`; a double tap opens a work once; messages are shown one after the other, and their action is performed
- [ ] `DetailModel` and `DiscoverModel`: state arrives, `deinit` cancels and closes the ViewModel
- [ ] `ArtworkImage`: a work without a photo is not shown as a broken image
- [ ] `SearchModel`: the field follows the ViewModel when a filter or Clear changes the search. `FavoritesModel` and `SettingsModel`: state arrives, `deinit` closes
- [ ] `MuseumImages`: size and clear leave the images of favorites alone, save loads only what is missing
