# Quality

## Tests

| Layer | Tools | What |
| --- | --- | --- |
| Shared | kotlin.test, Turbine, Ktor `MockEngine`, in-memory Room | Repositories, cache age, paging, ViewModels, AI fallbacks |
| Android app logic | kotlin.test on JUnit | ML Kit `ArtGuide` with a fake model |
| iOS wrappers | Swift Testing, `iosApp/iosAppTests` | State arrives, `deinit` closes the ViewModel, the root follows the `Navigator` |
| Android UI | Compose UI test | Screen states, navigation |
| iOS UI | XCUITest | Main flows |

- Fakes, not mocks. They live next to the interface they replace, in test sources. `FakeArtGuide` is the exception: it ships in debug builds.
- Name a test after the behavior: `refresh failure keeps saved works on screen`.
- Inject the clock and the dispatcher. No `delay` or `sleep` in a test. The Swift tests are the exception: they run the real shared code on its own threads, so they wait with `eventually`. A check that something does not happen waits a fixed `aMoment` instead, which can miss a failure that comes later.
- The Swift tests run inside the app, which then starts nothing itself. They have their own empty home folder, and `FakeMuseum` answers every request.
- A bug fix starts with a test that fails.

## Lint

```bash
./gradlew detekt ktlintCheck   # what CI runs
./gradlew ktlintFormat         # fixes most of the format
```

detekt (`config/detekt.yml`) and ktlint (`.editorconfig`) for Kotlin. SwiftLint and SwiftFormat for Swift come with T21. Suppressing a rule needs a reason in the same line.

## CI (GitHub Actions)

| When | Runner | Steps |
| --- | --- | --- |
| Every PR, and `main` | Ubuntu, `ci.yml` | detekt + ktlint → shared tests → `:androidApp:testDebugUnitTest` → `assembleDebug`. Coverage comes with T21 |
| The same, if iOS or shared code changes | macOS, `ios.yml` | Shared tests in the simulator → `xcodebuild test`. SwiftLint comes with T21 |
| Release tag | Ubuntu | APK on GitHub Releases |

Actions are pinned to a commit, because a tag can be moved. The token can only read. A red PR is not merged. Dependabot or Renovate keeps dependencies current.
