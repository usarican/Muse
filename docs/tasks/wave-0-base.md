# Wave 0 · Base

## T1 · First commit ✅
The Kotlin Multiplatform template, with native iOS UI.

## T2 · macOS 26.6 and Xcode 27 ⏸
Waits for a better connection. Until then no iOS UI work: macOS 15.3 stops at Xcode 16.4, which has no Liquid Glass.

Done when:
- [ ] Xcode 27 opens `iosApp` and runs it in the simulator
- [ ] Apple Intelligence is on, so the simulator can use the real model
- [ ] `./gradlew :sharedLogic:iosSimulatorArm64Test` passes

## T3 · Project docs ✅
`CLAUDE.md`, `docs/`, `.claude/`.

Done when:
- [x] The PR is reviewed and merged

Still open, and checked in T13: the **Proposed** lines in the specs.

## T4 · Modules, version catalog, Koin
Read: `architecture.md`, `libraries.md`

- Create the modules from the table, empty but compiling. Put the shared build setup in convention plugins, so each module's build file stays short.
- Turn `sharedLogic` into the umbrella framework. Remove `sharedUI`; `androidApp` gets Jetpack Compose from the BOM.
- Raise minSdk to 26. Add the libraries this wave needs, each checked for its current version.
- `sharedModules()` and `initKoin()`, with one test that the graph resolves.
- Remove the template's greeting code and example tests.

Done when:
- [ ] `./gradlew :androidApp:assembleDebug testAndroidHostTest` passes
- [ ] The app starts on the emulator and shows an empty screen
- [ ] No module depends on something the table does not allow
- [ ] The Gradle and KSP points in `libraries.md` are settled

Note: the iOS targets need a Mac to compile. If this is done elsewhere, say so in the PR.

## T5 · detekt, ktlint, first CI job, by hand
Read: `quality.md`

Done when:
- [ ] `./gradlew detekt` runs over all modules, and the detekt version choice is in `libraries.md`
- [ ] ktlint runs locally and in CI
- [ ] A workflow runs lint, shared tests and `assembleDebug` on every PR
- [ ] I broke a lint rule, a test and the cache key once each, and fixed them without help
- [ ] `main` only takes PRs with a green check
