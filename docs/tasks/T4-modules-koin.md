# T4 · Modules, version catalog, Koin
Read: `architecture.md`, `libraries.md`

- Create the modules from the table, empty but compiling. Put the shared build setup in convention plugins, so each module's build file stays short.
- Turn `sharedLogic` into the umbrella framework. Remove `sharedUI`; `androidApp` gets Jetpack Compose from the BOM.
- Raise minSdk to 26. Add the libraries T6–T9 and T25 need, each checked for its current version.
- `sharedModules()` and `initKoin()`, with one test that the graph resolves.
- Remove the template's greeting code and example tests.

Done when:
- [x] `./gradlew :androidApp:assembleDebug testAndroidHostTest` passes
- [x] The app starts on the emulator and shows an empty screen
- [x] No module depends on something the table does not allow
- [x] The Gradle and KSP points in `libraries.md` are settled

Merged on 28 Dec 2026 with these checks still open. All were done on 30 Dec 2026, the iOS ones with Xcode 16.4:
- [x] The iOS app builds in Xcode, starts, and shows an empty screen (`iOSApp.swift` starts Koin)
- [x] `./gradlew :sharedLogic:iosSimulatorArm64Test` passes on a Mac
