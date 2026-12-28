# 0002 · Shared ViewModels with MVI

Accepted · 28 Dec 2026

## Context
Two UIs need the same behavior. Presentation logic written twice drifts apart.

## Decision
ViewModels are shared. Every screen has one `State`, one `Intent` and one `Effect` type. On iOS an `@Observable` wrapper holds the ViewModel.

## Why
- Screen logic is written and tested once.
- One pattern for all screens. No mix of MVVM and MVI.
- With flat state and no generics, little is lost on the way to Swift.

## Consequences
- The wrapper must cancel its task and clear the ViewModel in `deinit`. Forgetting this leaks.
- Paged lists stay outside `State`: [0005](0005-paging-3.md).
