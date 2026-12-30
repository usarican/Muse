# T26 · The model downloads when the Guide is first opened
Read: `on-device-ai.md`

T13 downloaded the model as soon as Discover opened. The download is large, so now the user starts it by opening the Guide. The contract gets `check()` and `Downloadable`, before the screens are built on it.

Done when:
- [x] Discover, Search and Settings only call `check()`, which never downloads
- [x] Opening the Guide tab, or coming through a Guide button, starts the download
- [x] A failed download is tried again only when the user asks
- [x] The demo shows the same way
- [ ] The merge commit has the tag `contracts-v1`
