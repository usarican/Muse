# Libraries

Versions live in `gradle/libs.versions.toml`. This table says what we chose and why. Versions were looked up on 28 Dec 2026; some pages were cached copies a few weeks old, so T4 checks each one again before adding it.

## In the project now

| Library | Version |
| --- | --- |
| Kotlin | 2.5.0 |
| Android Gradle Plugin | 9.3.1 |
| Gradle | 9.9.3 |
| compileSdk / targetSdk / minSdk | 37.1 / 37 / 24 |

## To add

| Need | Choice | Last seen | Why | Task |
| --- | --- | --- | --- | --- |
| Network | Ktor client + kotlinx.serialization | 3.6.1 | KMP; `MockEngine` for tests | T6 |
| Database | Room 3 (`androidx.room3`) with `room3-paging` | 3.0.3 | KMP, returns Flow and `PagingSource` | T7 |
| SQLite driver | `androidx.sqlite:sqlite-bundled` | 2.7.1 | Same SQLite on both platforms | T7 |
| Annotation processing | KSP | 2.3.13 | Needed by Room | T4 |
| Paging | Paging 3 | 3.5.3 | [ADR 0005](adr/0005-paging-3.md) | T7, T12 |
| Settings | DataStore Preferences | 1.3.0 | KMP key-value store | T12 |
| DI | Koin | 4.2.2 | KMP, small setup | T4 |
| ViewModel | `androidx.lifecycle` | 2.11.1 | KMP `ViewModel` | T4 |
| Dates | kotlinx-datetime | check | Shared date code | T4 |
| Logging | Kermit | check | Shared log API | T4 |
| Android UI | Compose BOM, Material 3 | 2026.12.00, 1.5.0 | Material 3 Expressive | T4, T9 |
| Android navigation | Navigation 3 | 1.2.2 | Back stack is plain state | T14 |
| Android images | Coil 3 | 3.6.3 | Disk cache | T9 |
| iOS images | Nuke | 14.0 | Disk cache; its notes ask for Xcode 27 | T10 |
| Android AI | ML Kit GenAI Prompt API | 1.0.0 | Gemini Nano on the device | T18 |
| iOS AI | Foundation Models | system | Apple's on-device model | T19 |
| Flow tests | Turbine | 1.2.1 | | T4 |
| Kotlin lint | detekt, ktlint | see below | | T5 |
| Coverage | Kover | check | | T21 |

## Check these first

- **Gradle 9.9.3.** Kotlin 2.5.0's compatibility table goes up to Gradle 9.8.1. If T4 meets odd build errors or warnings, go down to 9.8.1 before looking elsewhere.
- **minSdk 24 → 26.** The ML Kit Prompt API needs 26. T4 raises it.
- **KSP with Kotlin 2.5.0.** Not confirmed. Take the newest KSP and run one Room build before anything else in T7.
- **detekt.** Stable is 1.23.8, from early 2025. The 2.0 line is still alpha; alpha.7 was built with Kotlin 2.4.10. T5 tries both on this repo and writes down the choice.
- **SKIE.** 0.10.17 supports Kotlin 2.5.0. If we end up on SKIE, upgrade Kotlin only after SKIE supports it.

## Adding one

1. Is it really needed? Coroutines and the standard library come first.
2. Shared code: does it publish `iosArm64` and `iosSimulatorArm64`?
3. Add it to the version catalog, never inline in a build file.
4. Add a row here.
