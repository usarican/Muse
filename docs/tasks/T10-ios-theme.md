# T10 · iOS theme and components ⏸
Waits for T2 and T25. Read: the same as T9.

- The theme files exist since T25 and compile in Xcode. Check the two previews in `MuseTheme.swift`, then add the Instrument Serif file with its license, the 14 pt style and line heights.
- The same components as T9 in SwiftUI. Only the theme files import `SharedLogic`. Glass comes from the system APIs, not from drawn blur.

Done when:
- [ ] No colour, size or radius literal outside `core:design`
- [ ] Previews in light, dark and a large Dynamic Type size
- [ ] They match `design/screens/ios/`
- [ ] `theme-code.md` is deleted
