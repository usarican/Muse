# T15 · Android Search, Favorites, Settings
Includes the Demo Guide switch, and Coil's images in the cache size and in Clear cache, without those of favorites.

Read: the specs for these screens, `design/README.md` and the matching screens in `design/screens/`.

A screen task is done when:
- [x] Every state in `design/screens/` for that screen can be reached and matches
- [x] The acceptance criteria in the spec are checked off
- [x] It works in light and dark and with large text. Screen reader: T22
- [x] No logic was added to the view
- [x] A failed Guide on Detail was seen. The demo switch cannot make it fail, so this took a temporary change

Also here:
- A photo that does not load shows a broken image. It loads again with the next refresh of its list, and in the grids and on Detail also with a button. Coil saves a failed answer such as "503" too, so `museImageLoader()` forgets it.
- Brown and gold works give a real warm gray on Detail (`MUTED_CHROMA`). Before, the light tones still looked peach.

Different from the mockups on purpose:
- The suggestions have no color swatch, and three have other words: "stormy skies" found nothing without the model.
- The texts for no results name no reason, because the museum does not give one.
- The theme is picked in a dialog.

Open: a screen reader and a real phone were not tried: T22.
