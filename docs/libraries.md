# Libraries

Versions live in `gradle/libs.versions.toml`. This table says what we chose and why. T4 checked everything in the catalog on 28 Dec 2026 against Maven Central and Google Maven. Rows marked "last seen" are not in the catalog yet: check them again before adding.

## In the project now

| Library | Version |
| --- | --- |
| Kotlin | 2.5.0 |
| Android Gradle Plugin | 9.3.1 |
| Gradle | 9.9.3 |
| compileSdk / targetSdk / minSdk | 37.1 / 37 / 26 |

## Choices

| Need | Choice | Version | Why | Task |
| --- | --- | --- | --- | --- |
| Network | Ktor client + kotlinx.serialization | 3.6.3, serialization 1.13.0 | KMP; `MockEngine` for tests | T6 |
| Database | Room 3 (`androidx.room3`) with `room3-paging` | 3.0.3 | KMP, returns Flow and `PagingSource` | T7 |
| SQLite driver | `androidx.sqlite:sqlite-bundled` | 2.7.1 | Same SQLite on both platforms | T7 |
| Annotation processing | KSP | 2.3.16 | Needed by Room | T4 |
| Paging | Paging 3, `paging-compose` in the Android app | 3.5.3 | [ADR 0005](adr/0005-paging-3.md) | T7, T12 |
| Settings | DataStore Preferences (`datastore-preferences-core`) | 1.3.0 | KMP key-value store | T12 |
| DI | Koin | 4.2.2 | KMP, small setup | T4 |
| ViewModel | `androidx.lifecycle` | 2.11.1 | KMP `ViewModel` | T4 |
| Dates | kotlinx-datetime | 0.9.1 | Shared date code | T4 |
| Logging | Kermit | 2.2.1 | Shared log API | T4 |
| Android UI | Compose BOM, Material 3 | 2026.12.00, 1.5.0 | Material 3 Expressive | T4, T9 |
| Android navigation | Navigation 3 | 1.2.2, `lifecycle-viewmodel-navigation3` 2.11.1 | Back stack is plain state; a ViewModel lives as long as its entry | T14 |
| Android images | Coil 3 | 3.7.0 | Disk cache | T9 |
| Android colors from the artwork | `com.materialkolor:material-color-utilities` | 6.1.0 | Google's color math (HCT, tonal palettes) as a small library. Material 3 keeps its own copy internal | T9 |
| iOS images | Nuke, NukeUI | 12.8.0 | Disk cache, and headers for the image server. 13 needs Xcode 26 and 14 needs Xcode 27 | T16 |
| Android AI | ML Kit GenAI Prompt API | 1.0.0 | Gemini Nano on the device; Google's [GenAI terms](https://developers.google.com/ml-kit/genai-terms) apply | T18 |
| iOS AI | Foundation Models | system | Apple's on-device model | T19 |
| Android UI tests | Compose UI test on Robolectric | BOM, 4.18.1 | The real screens on the JVM: no emulator, and CI runs them with the other tests | T20 |
| UI flows on both platforms | Maestro | 2.14.0 | One YAML file for both apps. A tool on the Mac, not a dependency: [ADR 0011](adr/0011-ui-test-tools.md) | T32 |
| Flow tests | Turbine | 1.2.1 | | T4 |
| Kotlin lint | detekt, ktlint | 2.0.0-alpha.8, 1.8.0 | detekt finds bugs and complexity, ktlint checks the format | T5 |
| Swift lint | SwiftFormat, SwiftLint | 0.64.8, 0.65.1 | Format, and bugs and complexity. Versions and checksums are in `tools/swift_lint.sh` | T21 |
| Coverage | Kover | 0.9.11 | From JetBrains, knows KMP modules with an Android target. JVM tests only | T21 |

## Check these first

- **Swift export.** Part of Kotlin 2.5.0 and still Beta. Build the iOS app before merging a Kotlin upgrade.

## Settled in T4

- **Gradle stays at 9.9.3.** Kotlin 2.5.0's compatibility table stops at 9.8.1, but the build shows no error and no compatibility warning. The deprecation warnings left come from the Android Gradle Plugin (`Configuration.setVisible`). If odd build errors turn up later, try 9.8.1 first.
- **KSP 2.3.16 works with Kotlin 2.5.0.** A throwaway Room 3 database with a `Flow` and a `PagingSource` query compiled for Android, `iosArm64` and `iosSimulatorArm64`, and wrote its schema. `room3-paging` needs `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)` on the DAO.
- **minSdk is 26**, for the ML Kit Prompt API.

## Settled in T5

- **detekt 2.0.0-alpha.8.** Stable 1.23.8 is from early 2025 and older than our Kotlin. The alpha reads the whole repo without a problem. It is a tool of the build and is not in the app, so an alpha is acceptable.
- **One task for the whole repo.** `detekt` and `ktlintCheck` are set up in the root `build.gradle.kts` and read the sources of every module. Modules know nothing about lint.

## Settled in T7

- **Room in host tests.** They run on a computer, so `core:database` swaps `sqlite-bundled` for `sqlite-bundled-jvm` there. Its `androidHostTest` also has its own `android.database.SQLException`, because the one in the test `android.jar` loses the message that Room's `@Upsert` reads. A module that opens Room in its own host tests, such as `core:data` in T12, needs both.

## Adding one

1. Is it really needed? Coroutines and the standard library come first.
2. Shared code: does it publish `iosArm64` and `iosSimulatorArm64`?
3. Add it to the version catalog, never inline in a build file.
4. Add a row here.
