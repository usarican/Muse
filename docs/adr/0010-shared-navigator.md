# 0010 · A shared Navigator, native back stacks

Accepted · 30 Dec 2026

## Context
Every screen had its own `NavigateTo…` effect, and each platform would have collected each of them and written the same rules again. We want one place that says where the app goes.

## Decision
`presentation` has one `Navigator`, a Koin singleton that ViewModels get injected. It sends commands: open a `Route`, go back, select a `Tab`. The root of each UI collects them and applies them to its own back stacks.

The `Navigator` holds no back stack. The system's Back, swipe back and the tab bar change the native stack directly.

## Why
- What happens after a tap is decided and tested once. How it looks stays native: [0007](0007-platform-native-design.md).
- A shared copy of the stack would drift: iOS changes its own on a swipe, Android on predictive back and after process death.
- A deep link or a notification can use the same way in later.

## Consequences
- `NavigateToDetail` and `NavigateToDiscover` are gone. `FavoritesEffect` had nothing else in it, so Favorites has no `Effect`. [0002](0002-shared-viewmodel-mvi.md) stays as it is for screens that have one-off events.
- Shared code knows the routes now. It still does not know the stack, so a ViewModel cannot ask where the app is.
- Commands wait for the UI, unlike messages in the [`MessageCenter`](0009-message-center.md): a tap must not get lost in a rotation. Only one collector may exist.
