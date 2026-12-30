# Tasks

Goal: two working days. Day 1 ends with frozen contracts, day 2 builds both UIs in parallel. Each task has its own file, named by its number: `T6-core-network.md`. Status: ✅ done · 🔵 in progress · ⬜ ready or waiting · ⏸ postponed

| Task | What | Waits for | Who | Status |
| --- | --- | --- | --- | --- |
| **Base** | | | | |
| [T1](T1-first-commit.md) | First commit | – | me | ✅ |
| [T2](T2-macos-xcode.md) | macOS 26.6 and Xcode 27 | – | me | ⏸ |
| [T3](T3-project-docs.md) | Docs, specs, ADRs, agents, hooks | T1 | agent | ✅ |
| [T4](T4-modules-koin.md) | Modules, version catalog, Koin | T3 | agent | ✅ |
| [T5](T5-lint-ci.md) | detekt, ktlint, first CI job | T4 | me, by hand | ⬜ |
| **Building blocks** | | | | |
| [T6](T6-core-network.md) | `core:network` | T4 | agent | ✅ |
| [T7](T7-core-database.md) | `core:database` | T4 | agent | ✅ |
| [T8](T8-core-ai.md) | `core:ai` | T4 | agent | ✅ |
| [T25](T25-shared-design-tokens.md) | Shared design tokens in `core:design`, thin `MuseTheme` on both platforms | T4 | agent | ✅ |
| [T9](T9-android-theme.md) | Android theme and components | T25 | agent | ✅ |
| [T10](T10-ios-theme.md) | iOS theme and components | T2, T25 | agent | ⏸ |
| **Shared core** | | | | |
| [T11](T11-swift-interop-spike.md) | Swift interop spike | T2, T4 | me + agent | ⏸ |
| [T12](T12-core-data.md) | `core:data` | T6, T7 | agent | ✅ |
| [T13](T13-presentation.md) | `presentation` | T8, T12 | agent | ✅ |
| [T26](T26-guide-download-on-tap.md) | The model downloads when the Guide is first opened. Contract change before the screens | T13 | agent | ✅ |
| [T27](T27-shared-navigator.md) | Shared `Navigator`, native back stacks | T13, frame of T14 | agent | ✅ |
| **Screens** | | | | |
| [T14](T14-android-discover-detail.md) | Android Discover and Detail. The frame is done | T9, T13 | agent | 🔵 |
| [T15](T15-android-search-favorites-settings.md) | Android Search, Favorites, Settings | T9, T13, frame of T14 | agent | ⬜ |
| [T16](T16-ios-discover-detail.md) | iOS Discover and Detail | T10, T11, T13 | agent | ⏸ |
| [T17](T17-ios-search-favorites-settings.md) | iOS Search, Favorites, Settings | T10, T11, T13 | agent | ⏸ |
| [T18](T18-android-artguide.md) | Android `ArtGuide` with ML Kit | T8 | agent | ✅ |
| [T19](T19-ios-artguide.md) | iOS `ArtGuide` with Foundation Models | T8, T11 | agent | ⏸ |
| **Delivery** | | | | |
| [T20](T20-ui-tests.md) | UI tests | T14–T17 | me first, then agent | ⬜ |
| [T21](T21-ios-ci.md) | iOS CI job, coverage | T5, T16 | agent | ⬜ |
| [T22](T22-motion-accessibility.md) | Motion, accessibility, theme check | T14–T17 | me + agent | ⬜ |
| [T23](T23-readme-demo.md) | README, screenshots, demo video | T14–T19 | me + agent | ⬜ |
| [T24](T24-release.md) | Release, APK, LinkedIn | T20–T23 | me | ⬜ |

## What can run at the same time

```mermaid
flowchart LR
  T3 --> T4 --> T5
  T4 --> T6 & T7 & T8 & T25
  T25 --> T9
  T25 --> T10
  T6 & T7 --> T12 --> T13
  T8 --> T13
  T8 --> T18
  T9 & T13 --> T14 & T15
  T2:::wait --> T10:::wait & T11:::wait
  T4 --> T11
  T10 & T11 & T13 --> T16:::wait & T17:::wait
  T8 & T11 --> T19:::wait
  classDef wait stroke-dasharray:4 4
```

Dashed tasks need Xcode 27, so they wait for T2. Everything else can move.

**T25 has a higher number but runs early:** numbers stay as they are, so links to older tasks do not break. Both themes wait for it, so no screen is built on copied values.

**Changed when T2 was postponed:** T13 used to wait for T11, which would have stopped Android too. Now T13 goes first. The price: if the spike shows that a contract does not reach Swift well, that contract changes after Android already uses it. Flat state without generics keeps the risk small, and T11 checks the real contracts from T13 if they exist by then.

**If time runs out:** T20 and T22 move to a third day. A working app ships first.

## Rules

- One task, one branch, one PR. How: [workflow.md](../workflow.md).
- The PR that finishes a task sets it to ✅ here.
- Work that turns up on the way becomes a new row, not a bigger PR.
