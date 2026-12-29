# 0008 · Design tokens generated from one file

Accepted · 29 Dec 2026

## Context
Both platforms need the same tokens, but not the same values: ADR 0007 keeps two colour and shape sets. Copying values by hand already let the AI amber drift apart. The Muse Design System was the source, and it lives outside the repo.

## Decision
`design-tokens/muse.tokens.json` is the source. A Gradle task writes `MuseTokens.kt`, `MuseTokens.swift` and `docs/design/tokens.md` from it, and the results are committed. The Muse Design System follows this file.

A semantic name such as `ai-text` covers a role that both platforms have. Generated code offers a platform name only where no semantic name exists.

## Why
- One change reaches both platforms and shows up in one diff.
- Tokens exported through `SharedLogic` would put colours in shared code, and theme code would have to import the framework, which rule 6 forbids.
- Committed files let Xcode build without running Gradle.

## Consequences
- After a change in the JSON, run `./gradlew generateDesignTokens`. `checkDesignTokens` fails if someone forgot, and every Android build runs it.
- A missing dark value, or a semantic name missing on one platform, fails the build.
- A design change is made in the JSON first, then in the Muse Design System by hand. Nothing checks that second step.
- The AI amber is one value per theme, `#7A5200` and `#F2C46D`. Android's no longer is the exact tone Material derives from its seed.
