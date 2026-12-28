# 0004 · Offline-first, Room is the source of truth

Accepted · 28 Dec 2026

## Context
The app should open with content when there is no connection, and the API has a request limit.

## Decision
Every network result is written to Room. The UI observes Room only.

## Why
- One path to the screen, online or offline.
- Fewer requests.
- A failed refresh never empties the screen.

## Consequences
- Each record carries `cachedAt`, and each type has a cache age.
- Errors sit beside data instead of replacing it.
- Entities, DTOs and domain models are separate types with mappers.
