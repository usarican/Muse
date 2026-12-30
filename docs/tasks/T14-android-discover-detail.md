# T14 · Android Discover and Detail
Also sets up Navigation 3 and the tab structure, so it merges before T15. The root also gets the `SnackbarHost` for `MessageCenter`: [architecture.md](../architecture.md#messages).

Two PRs. The first is the frame, so that T15 can start before the screens here are done:
- [x] Navigation 3 with one back stack per tab, and a ViewModel per entry (`navigation/`, `museViewModel()`)
- [x] `MessageHost` for `MessageCenter`, and the words for every `UiText`
- [x] Discover and Detail

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [x] Every state in `design/screens/` for that screen can be reached and matches
- [ ] The acceptance criteria in the spec are checked off
- [ ] It works in light and dark, with large text and with a screen reader
- [x] No logic was added to the view

Seen on an emulator with the museum's real data. Open:
- The "Accepted when" boxes in `specs/discover.md` and `specs/detail.md` are all still empty. Each one has to be checked on Android and then ticked there.
- A screen reader and a real phone were not tried (T22). So "Screen readers announce the Guide politely" in `specs/detail.md` is not verified.
- "A failed refresh says how old the works are" and "a failed next page shows Retry" come from tests of the ViewModel and from previews. On the emulator only the offline versions were seen.
- "Guide text can be stopped" and the failed Guide are tested in the ViewModel. The demo switch that shows every state by hand comes with Settings (T15).

Different from the mockups on purpose:
- Today's pick stays when the phone is offline, as the spec says. It fills the width, because there is only one.
- The gallery row also names the room.
- The main color of the image is taken from the loaded bitmap (`ArtworkSeed.kt`), so nothing new is saved in the database.
