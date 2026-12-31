# T20 · UI tests
Read: `quality.md`. The first Compose UI test and the first XCUITest were to be mine. I gave them to the agent on 31 Dec 2026.

- [x] Android: every state of every screen, and the way Discover → Detail → favorite → Favorites
- [x] Android: the animation setting of the phone changes while a work is open, and the app stays open (a crash fixed in T22)
- [x] iOS: the same way, and a search

The Android tests run on the JVM with Robolectric, so CI needs no emulator. They do not show how a screen looks, and nothing that only a real device does, such as ML Kit.
