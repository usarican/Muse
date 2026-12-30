# T5 · detekt, ktlint, CI
Read: `quality.md`

Planned as handwork, to learn it. Changed on 30 Dec 2026: an agent sets it up, so that the screens are checked from the start.

Done when:
- [x] `./gradlew detekt` runs over all modules, and the detekt version choice is in `libraries.md`
- [x] ktlint runs locally and in CI
- [x] A workflow runs lint, shared tests and `assembleDebug` on every PR
- [x] A second one runs the shared tests on iOS and builds the iOS app (was part of T21)
- [ ] `main` only takes PRs with a green check: a setting on GitHub
