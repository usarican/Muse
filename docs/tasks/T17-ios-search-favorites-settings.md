# T17 · iOS Search, Favorites, Settings
Images are on disk since T16 (Nuke's `DataCache`). Here they count in the cache size and in Clear cache, without those of favorites. Includes the Demo Guide switch, and a retry on broken images in lists that cannot be refreshed.

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [x] Every state in `design/screens/` for that screen can be reached and matches
- [x] The acceptance criteria in the spec are checked off. What was not seen is written there
- [x] It works in light and dark and with large text. Screen reader: T22
- [x] No logic was added to the view

Different from the mockups on purpose:
- The search field is the system's own, on top. iOS 26 moves it to the bottom, once the app is built with Xcode 26 or later.
- The suggestions are the ones of Android, without a color swatch.

Open:
- See the launch with Light saved on a dark phone, and Dark on a light one. The tabs wait for the saved theme, but this was not seen yet, so the criterion in [settings.md](../specs/settings.md) is not ticked.
- A screen reader and a real iPhone: T22.
- No tests for the new Swift code yet: [T29](T29-ios-wrapper-tests.md), which now also has `SearchModel`, `FavoritesModel`, `SettingsModel` and `MuseumImages`.
