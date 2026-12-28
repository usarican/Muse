# T7 · `core:database`
Read: `data.md`

- Room 3: works, favorites, `page_meta`, recent searches.
- DAOs that return `Flow` and `PagingSource`. Page and meta are written in one transaction.
- Schema export is on and committed.

Done when:
- [x] A Room build with KSP and Kotlin 2.5.0 passes (check this first)
- [x] In-memory tests cover order, transaction, favorite sort orders, and cache cleanup that keeps favorites

Not checked, because no device or Mac was available:
- [ ] The database opens on an Android device and on iOS. Nothing in the app uses it before T12
- [ ] The tests pass on iOS: `./gradlew :core:database:iosSimulatorArm64Test`
