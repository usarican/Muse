# T22 · Motion, accessibility, theme
- [x] The tile → Detail transition, off with reduced motion
- [ ] TalkBack and VoiceOver through every screen. The Guide is announced once, when its answer is complete. (Skipped for now, my decision on 31 Dec 2026. The code asks for the announcement on both platforms.)
- [x] Contrast checked in all four themes
- [ ] No dropped frames while scrolling Discover in a release build. (Needs a real phone.)

Found on the way:
- Android crashed when the phone's animation setting changed while Muse was open: two `NavDisplay`s showed the same screens for a moment. Now there is one. Tried by hand on an emulator. A UI test for it belongs to [T20](T20-ui-tests.md).
- On iOS, text on glass over a pale work had a contrast of 3.5:1, and the filled heart 1.4:1. `glassOverArtBg` and the dark `glassBg` are darker now, and `GlassContrastTests` measures them. The same change is still to be made in the Muse Design System. The system's own glass of iOS 26 has to be measured after [T2](T2-macos-xcode.md).
