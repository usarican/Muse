# T10 · iOS theme and components
Waits for T25. Read: the same as T9.

- The theme files exist since T25 and compile in Xcode. Check the two previews in `MuseTheme.swift`, then add the Instrument Serif file with its license, the 14 pt style and line heights.
- The same components as T9 in SwiftUI. Only the theme files import `CoreDesign`. Glass comes from the system APIs, not from drawn blur. Xcode 16.4 does not have them: put them behind `#if compiler(>=6.2)` with a plain look as the fallback, and list here what was not tried until T2 is done.

Done when:
- [x] No colour, size or radius literal outside `core:design`
- [x] Previews in light, dark and a large Dynamic Type size
- [x] They match `design/screens/ios/`, except for what is listed below
- [x] `theme-code.md` is deleted

For T16 and T17:
- The tab bar and the search field are the system's own (`TabView`, `.searchable`), so there is no component for them.
- The empty state shows an SF Symbol. The hanging frame of the mockups is a drawing that we do not have.
- A selected switch keeps the system's white thumb. The mockup has a dark one, which SwiftUI cannot do.
- The track of the Guide's switch is amber, because the switch is for AI. The mockup has an off-white one, on which the white thumb would be hard to see.
- The sparkle in a settings row is a bare icon. The mockup has a framed amber ground behind it.
- `ArtworkImage` uses `AsyncImage`, not Nuke: the notes of Nuke 14 ask for Xcode 27. So images have no disk cache of their own yet and can be missing offline. T17 adds it. An image that fails to load shows the same plain ground as one that is loading.

Not tried until T2 is done: `museGlass` with the real `glassEffect`. Xcode 16.4 skips that code, so it is not even compiled. Everywhere else the plain fallback was looked at. Check then that the heart is easy to see on a bright artwork in light mode: `glassOverArtBg` is only a tint there.
