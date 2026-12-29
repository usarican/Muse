# Quality

## Tests

| Layer | Tools | What |
| --- | --- | --- |
| Shared | kotlin.test, Turbine, Ktor `MockEngine`, in-memory Room | Repositories, cache age, paging, ViewModels, AI fallbacks |
| Android app logic | kotlin.test on JUnit | ML Kit `ArtGuide` with a fake model |
| iOS wrappers | Swift Testing | State arrives, `deinit` cancels |
| Android UI | Compose UI test | Screen states, navigation |
| iOS UI | XCUITest | Main flows |

- Fakes, not mocks. They live next to the interface they replace, in test sources. `FakeArtGuide` is the exception: it ships in debug builds.
- Name a test after the behavior: `refresh failure keeps saved works on screen`.
- Inject the clock and the dispatcher. No `delay` or `sleep` in a test.
- A bug fix starts with a test that fails.

## Lint

detekt and ktlint for Kotlin, SwiftLint and SwiftFormat for Swift. Set up in T5 and T21. Suppressing a rule needs a reason in the same line.

## CI (GitHub Actions)

| When | Runner | Steps |
| --- | --- | --- |
| Every PR | Ubuntu | detekt + ktlint → shared tests → `:androidApp:testDebugUnitTest` → `assembleDebug` → coverage |
| PR that changes iOS or shared code | macOS | SwiftLint → `xcodebuild test` |
| `main` | macOS | iOS build |
| Release tag | Ubuntu | APK on GitHub Releases |

A red PR is not merged. Dependabot or Renovate keeps dependencies current.
