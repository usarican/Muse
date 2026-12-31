# T17 · iOS Search, Favorites, Settings
Images are on disk since T16 (Nuke's `DataCache`). Here they count in the cache size and in Clear cache, without those of favorites. Includes the Demo Guide switch, and a retry on broken images in lists that cannot be refreshed.

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [ ] Every state in `design/screens/` for that screen can be reached and matches
- [ ] The acceptance criteria in the spec are checked off
- [ ] It works in light and dark, with large text and with a screen reader
- [ ] No logic was added to the view
