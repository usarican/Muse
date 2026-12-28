# 0005 · Paging 3 on both platforms

Accepted · 28 Dec 2026

## Context
Discover and Search are long lists. Paging needs prefetch, retry, end detection and an offline state on both platforms.

## Decision
Use Paging 3 with a `RemoteMediator` in shared code. Compose uses `collectAsLazyPagingItems()`. SwiftUI uses `PagedArtworks`, a small bridge over `PagingDataPresenter`.

## Why
- `paging-common` and `room3-paging` support iOS targets.
- Loading rules, retry and Room integration already exist and are tested.
- Only the SwiftUI layer is missing, and it is small.

## Consequences
- `core:domain` depends on `paging-common`.
- We own and test the bridge.
- If the bridge fails in the T11 spike, a small state machine in the shared ViewModel replaces it. `Footer` and the screens do not change.
