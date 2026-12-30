# T14 · Android Discover and Detail
Also sets up Navigation 3 and the tab structure, so it merges before T15. The root also gets the `SnackbarHost` for `MessageCenter`: [architecture.md](../architecture.md#messages).

Two PRs. The first is the frame, so that T15 can start before the screens here are done:
- [x] Navigation 3 with one back stack per tab, and a ViewModel per entry (`navigation/`, `museViewModel()`)
- [x] `MessageHost` for `MessageCenter`, and the words for every `UiText`
- [x] Discover and Detail

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [x] Every state in `design/screens/` for that screen can be reached and matches
- [x] The acceptance criteria in the spec are checked off, except for the two that T15 and T22 own
- [x] It works in light and dark and with large text. Screen reader: T22
- [x] No logic was added to the view

Seen on an emulator with the museum's real data. Open:
- A screen reader and a real phone were not tried: T22.
- The failed Guide is tested in the ViewModel and has a preview. It can be seen by hand once Settings has the demo switch: T15.

Different from the mockups on purpose:
- Today's pick stays when the phone is offline, as the spec says. It fills the width, because there is only one.
- The gallery row also names the room.
- The main color of the image is taken from the loaded bitmap (`ArtworkSeed.kt`), so nothing new is saved in the database.
