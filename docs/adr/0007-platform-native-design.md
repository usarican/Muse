# 0007 · Platform design languages, one brand

Accepted · 28 Dec 2026

## Context
The UI is native. It could look the same on both platforms or follow each one.

## Decision
iOS uses Liquid Glass, Android uses Material 3 Expressive. The brand is shared: Instrument Serif titles, amber for AI, artwork first.

## Why
- It is what native UI is for.
- Copying glass to Android would feel foreign there.

## Consequences
- Two token sets, one design system.
- Liquid Glass needs Xcode 26 or later, so iOS UI waits for T2.
- Both platforms have light and dark. The user picks System, Light or Dark.
