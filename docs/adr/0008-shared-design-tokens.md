# 0008 · Design tokens in shared Kotlin

Accepted · 29 Dec 2026

## Context
Both platforms need the same tokens, but not the same values: ADR 0007 keeps two colour and shape sets. Copying values by hand already let the AI amber drift apart. The Muse Design System was the source, and it lives outside the repo.

## Decision
The tokens are plain Kotlin values in `core:design`: colours as ARGB numbers with light and dark, sizes as numbers. This module is the source, and the Muse Design System follows it.

Each platform's theme turns them into its own types: `Color` and `TextStyle` in Compose, `Color` and `Font` in SwiftUI. On iOS the theme files may import `SharedLogic` for this. Views still may not.

## Why
- One language and no build step. A generator that wrote Kotlin and Swift from a JSON file worked, but it was 440 lines to maintain.
- The compiler does the checking. Both platforms implement `MuseColors`, `MuseType` and `MuseDimens`, so a missing token does not compile.
- No `expect`/`actual`: shared code never uses a color, and Kotlin cannot see SwiftUI's `Color` or `Font`. It could only make a `UIColor`, which Swift would convert again.

## Consequences
- The iOS theme, and previews that use it, need the Kotlin framework to be built first.
- Tokens are numbers and strings only, so the choice in ADR 0003 does not affect them.
- A design change is made in `core:design` first, then in the Muse Design System by hand. Nothing checks that second step.
- Contrast is a test: a color that makes text unreadable fails `testAndroidHostTest`.
- The AI amber is one value per theme on both platforms. Android's is no longer the exact tone Material derives from its seed.
