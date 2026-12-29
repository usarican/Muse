# 0009 · One MessageCenter for messages that outlive a screen

Accepted · 29 Dec 2026

## Context
Some messages belong to no screen. "Removed · Undo" has to stay when the user moves on to the next tab. An `Effect` cannot do that: it ends with its ViewModel. A second, global way to show things can also turn into a mess, where the same message arrives twice.

## Decision
`presentation` has one `MessageCenter`, a Koin singleton with a `SharedFlow`. A message is a `UiText` and at most one action. The root of each UI shows it with a native component: `SnackbarHost` on Android, an overlay on iOS.

It is only for messages that outlive their screen. What one screen cares about stays in its `Effect` or `State`, and a message never goes both ways.

## Why
- When to show a message is decided and tested once. How it looks stays native: [0007](0007-platform-native-design.md).
- The action runs in the scope of the app, so Undo works after the screen is gone.
- No replay, so a message does not come back after a rotation.

## Consequences
- `FavoritesEffect.ShowUndo` and `FavoritesIntent.Undo` from the draft spec are gone.
- A message sent while no UI collects is lost. Errors the user must see go into `State`.
- A used up AI quota is shown in the Guide card, not here: the user is looking at that card.
- Each root UI has to collect `messages` once: T14 and T16.
