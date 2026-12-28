# 0006 · AI on the device, no cloud model

Accepted · 28 Dec 2026

## Context
Muse explains artworks and understands natural-language search. A cloud model needs a key, and a public repo cannot hold one.

## Decision
Use Gemini Nano through ML Kit on Android and Foundation Models on iOS, behind one `ArtGuide` interface.

## Why
- No key, no backend, no cost per call.
- Nothing the user types leaves the phone.

## Consequences
- Many devices do not support it. The app must be complete without AI.
- Small models invent facts, so the Guide sees only the museum's record and shows its source.
- Gemini Nano does not run on the emulator. Real Android output cannot be verified without a supported phone, and the README says so.
