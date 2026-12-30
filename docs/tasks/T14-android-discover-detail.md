# T14 · Android Discover and Detail
Also sets up Navigation 3 and the tab structure, so it merges before T15. The root also gets the `SnackbarHost` for `MessageCenter`: [architecture.md](../architecture.md#messages).

Two PRs. The first is the frame, so that T15 can start before the screens here are done:
- [x] Navigation 3 with one back stack per tab, and a ViewModel per entry (`navigation/`, `museViewModel()`)
- [x] `MessageHost` for `MessageCenter`, and the words for every `UiText`
- [ ] Discover and Detail. Until then every screen shows only its title

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [ ] Every state in `design/screens/` for that screen can be reached and matches
- [ ] The acceptance criteria in the spec are checked off
- [ ] It works in light and dark, with large text and with a screen reader
- [ ] No logic was added to the view
