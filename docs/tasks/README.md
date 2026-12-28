# Tasks

Goal: two working days. Day 1 ends with frozen contracts, day 2 builds both UIs in parallel. Status: ✅ done · 🔵 in progress · ⬜ ready or waiting · ⏸ postponed

| Task | What | Waits for | Who | Status |
| --- | --- | --- | --- | --- |
| **[Wave 0 · Base](wave-0-base.md)** | | | | |
| T1 | First commit | – | me | ✅ |
| T2 | macOS 26.6 and Xcode 27 | – | me | ⏸ |
| T3 | Docs, specs, ADRs, agents, hooks | T1 | agent | ✅ |
| T4 | Modules, version catalog, Koin | T3 | agent | ⬜ |
| T5 | detekt, ktlint, first CI job | T4 | me, by hand | ⬜ |
| **[Wave 1 · Building blocks](wave-1-blocks.md)** | | | | |
| T6 | `core:network` | T4 | agent | ⬜ |
| T7 | `core:database` | T4 | agent | ⬜ |
| T8 | `core:ai` | T4 | agent | ⬜ |
| T9 | Android theme and components | T4 | agent | ⬜ |
| T10 | iOS theme and components | T2 | agent | ⏸ |
| **[Wave 2 · Shared core](wave-2-core.md)** | | | | |
| T11 | Swift interop spike | T2, T4 | me + agent | ⏸ |
| T12 | `core:data` | T6, T7 | agent | ⬜ |
| T13 | `presentation` | T8, T12 | agent | ⬜ |
| **[Wave 3 · Screens](wave-3-screens.md)** | | | | |
| T14 | Android Discover and Detail | T9, T13 | agent | ⬜ |
| T15 | Android Search, Favorites, Settings | T9, T13 | agent | ⬜ |
| T16 | iOS Discover and Detail | T10, T11, T13 | agent | ⏸ |
| T17 | iOS Search, Favorites, Settings | T10, T11, T13 | agent | ⏸ |
| T18 | Android `ArtGuide` with ML Kit | T8 | agent | ⬜ |
| T19 | iOS `ArtGuide` with Foundation Models | T8, T11 | agent | ⏸ |
| **[Wave 4 · Delivery](wave-4-delivery.md)** | | | | |
| T20 | UI tests | T14–T17 | me first, then agent | ⬜ |
| T21 | iOS CI job, coverage | T5, T16 | agent | ⬜ |
| T22 | Motion, accessibility, theme check | T14–T17 | me + agent | ⬜ |
| T23 | README, screenshots, demo video | T14–T19 | me + agent | ⬜ |
| T24 | Release, APK, LinkedIn | T20–T23 | me | ⬜ |

## What can run at the same time

```mermaid
flowchart LR
  T3 --> T4 --> T5
  T4 --> T6 & T7 & T8 & T9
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

**Changed when T2 was postponed:** T13 used to wait for T11, which would have stopped Android too. Now T13 goes first. The price: if the spike shows that a contract does not reach Swift well, that contract changes after Android already uses it. Flat state without generics keeps the risk small, and T11 checks the real contracts from T13 if they exist by then.

**If time runs out:** T20 and T22 move to a third day. A working app ships first.

## Rules

- One task, one branch, one PR. How: [workflow.md](../workflow.md).
- The PR that finishes a task sets it to ✅ here.
- Work that turns up on the way becomes a new row, not a bigger PR.
