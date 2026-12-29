# T5 · detekt, ktlint, first CI job, by hand
Read: `quality.md`

Done when:
- [ ] `./gradlew detekt` runs over all modules, and the detekt version choice is in `libraries.md`
- [ ] ktlint runs locally and in CI
- [ ] A workflow runs lint, `checkDesignTokens`, the `build-logic` tests, shared tests and `assembleDebug` on every PR
- [ ] I broke a lint rule, a test and the cache key once each, and fixed them without help
- [ ] `main` only takes PRs with a green check
