# Quality

## Tests

| Layer | Tools | What |
| --- | --- | --- |
| Shared | kotlin.test, Turbine, Ktor `MockEngine`, in-memory Room | Repositories, cache age, paging, ViewModels, AI fallbacks |
| Android app logic | kotlin.test on JUnit | ML Kit `ArtGuide` with a fake model |
| iOS wrappers | Swift Testing, `iosApp/iosAppTests` | State arrives, `deinit` closes the ViewModel, the root follows the `Navigator` |
| Android UI | Compose UI test on Robolectric, `androidApp/src/test` | Every state of every screen and what it sends (`…ScreenTest`), the main ways through the app (`MuseAppTest`) |
| iOS UI | XCUITest, `iosApp/iosAppUITests` | The same main ways through the app |
| Both apps | Maestro, `.maestro/` | One flow for both platforms, run by hand |

- Fakes, not mocks. They live next to the interface they replace, in test sources. Two are exceptions, in `commonMain`, so release builds compile them too: `FakeArtGuide`, for the demo Guide of debug builds (and in place of the iOS Guide until T19), and the Kotlin `FakeMuseum`, because debug builds need it for Maestro.
- Name a test after the behavior: `refresh failure keeps saved works on screen`.
- Inject the clock and the dispatcher. No `delay` or `sleep` in a test. The Swift tests are the exception: they run the real shared code on its own threads, so they wait with `eventually`. A check that something does not happen waits a fixed `aMoment` instead, which can miss a failure that comes later.
- The Swift tests run inside the app, which then starts nothing itself. They have their own empty home folder, and `FakeMuseum` answers every request.
- The Android UI tests need no emulator. `TestApplication` starts the real app with `FakeMuseum`, without a model, and with empty storage for each test. They wait with `waitUntil`, because Room and paging work on their own threads.
- XCUITest runs the app in its own process, so the iOS `FakeMuseum` is part of debug builds. The launch argument `fakeMuseum` turns it on.
- A Maestro flow runs with `tools/flow.sh DEVICE`, on the debug build that is installed there. **It deletes the data of Muse on that device.** Which tool tests what: [ADR 0011](adr/0011-ui-test-tools.md).
- A bug fix starts with a test that fails.

## Lint

```bash
./gradlew detekt ktlintCheck   # what CI runs
./gradlew ktlintFormat         # fixes most of the format
tools/swift_lint.sh            # the same for Swift, macOS only
tools/swift_lint.sh --fix
```

detekt (`config/detekt.yml`) and ktlint (`.editorconfig`) for Kotlin. SwiftFormat (`iosApp/.swiftformat`) checks the format of the Swift code, SwiftLint (`iosApp/.swiftlint.yml`) the rest, and also that no view imports the shared framework. The script downloads both at a fixed version. Suppressing a rule needs a reason in the same line.

## Coverage

```bash
./gradlew :koverHtmlReport                                   # build/reports/kover/html
./gradlew :koverXmlReport && python3 tools/coverage.py       # the table of the pull request
```

Kover measures the shared modules, with the tests that run on the JVM. Code written by Room is left out. The Android app and iOS code are not counted: the number is about the shared code. There is no minimum: the number shows what has no test, it is not a goal. The badge in the README reads `coverage.json` on the branch `badges`, which CI replaces after each push to `main`.

## CI (GitHub Actions)

| When | Runner | Steps |
| --- | --- | --- |
| Every PR, and `main` | Ubuntu, `ci.yml` | detekt + ktlint → shared tests → `:androidApp:testDebugUnitTest` → coverage → `assembleDebug` |
| The same, if iOS or shared code changes | macOS, `ios.yml` | SwiftFormat + SwiftLint → shared tests in the simulator → `xcodebuild test` |
| Release tag | Ubuntu | APK on GitHub Releases |

Actions are pinned to a commit, because a tag can be moved. The token can only read, except in two small jobs that run no code of the project: one writes the coverage on the pull request, one updates the badge. A red PR is not merged. Dependabot or Renovate keeps dependencies current.
