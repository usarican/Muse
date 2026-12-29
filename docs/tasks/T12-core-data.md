# T12 · `core:data`
Read: `data.md`, `api.md`

- `ArtworkRemoteMediator`, `Pager`, repositories, mappers.
- `SettingsRepository` with DataStore: theme, Guide switch, sort.

Done when:
- [x] All required tests in `data.md` that belong to this layer pass
- [x] Cache age is tested with a fake clock
- [x] No Ktor or Room type is visible outside the module

Not checked, because no device or Mac was available:
- [ ] The settings file is written on an Android device and on iOS. Nothing in the app reads it before T13
- [ ] The tests pass on iOS: `./gradlew :core:data:iosSimulatorArm64Test`
