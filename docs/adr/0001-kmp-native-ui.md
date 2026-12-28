# 0001 · Kotlin Multiplatform with native UI

Accepted · 28 Dec 2026

## Context
Muse targets Android and iOS from one codebase. The UI could be shared with Compose Multiplatform or written twice.

## Decision
Share everything up to the ViewModel. Write the UI in Jetpack Compose and SwiftUI.

## Why
- Liquid Glass and Foundation Models are fully available only from Swift.
- Each app follows its own platform's conventions.

## Consequences
- Every screen is built twice. Specs and shared state keep the two in step.
- We need a Kotlin-to-Swift bridge: [0003](0003-swift-interop.md).
- The template's `sharedUI` module is removed.
