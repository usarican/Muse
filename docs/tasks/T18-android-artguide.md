# T18 · Android `ArtGuide` with ML Kit
Read: `on-device-ai.md`

- [x] `checkStatus()` maps to all four `GuideAvailability` states
- [ ] On the emulator it reports `Unsupported` and does not crash (seen with the real ML Kit under Robolectric, not on an emulator yet)
- [x] Broken JSON falls back to keywords
- [x] The PR says that real output was not verified on a phone
- [x] Koin provides it wrapped in `CheckedArtGuide`, and `prepare()` starts the download
