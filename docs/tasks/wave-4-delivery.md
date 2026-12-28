# Wave 4 · Delivery

## T20 · UI tests
Read: `quality.md`. The first Compose UI test and the first XCUITest are mine.

- [ ] Android: every state of every screen, and the way Discover → Detail → favorite → Favorites
- [ ] iOS: the same way, and a search

The Android half can start as soon as T14 and T15 are done.

## T21 · iOS CI job and coverage
- [ ] The macOS job runs only when iOS or shared code changes
- [ ] SwiftLint and SwiftFormat run in it
- [ ] The Kover report is on the PR, with a badge in the README

## T22 · Motion, accessibility, theme
- [ ] The tile → Detail transition, off with reduced motion
- [ ] TalkBack and VoiceOver through every screen
- [ ] Contrast checked in all four themes
- [ ] No dropped frames while scrolling Discover in a release build

## T23 · README, screenshots, demo video
Replaces the template README.

- [ ] What it is, how to run it, architecture in one picture, links to `docs/`
- [ ] Screenshots of both platforms in both themes, public domain works only
- [ ] A short video that shows the Guide
- [ ] It says what was not tried on a real device
- [ ] A license file

## T24 · Release
- [ ] Tag, release notes, APK on GitHub Releases
- [ ] LinkedIn post: one concrete lesson, "I decided X, the agent did Y, I fixed Z"
