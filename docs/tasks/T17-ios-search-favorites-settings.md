# T17 · iOS Search, Favorites, Settings
Includes the disk cache for images: `ArtworkImage` loads through Nuke instead of `AsyncImage`, and its images count in the cache size and in Clear cache, without those of favorites. Nuke 14 asks for Xcode 27, so this part waits for T2 or takes an older Nuke.

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [ ] Every state in `design/screens/` for that screen can be reached and matches
- [ ] The acceptance criteria in the spec are checked off
- [ ] It works in light and dark, with large text and with a screen reader
- [ ] No logic was added to the view
