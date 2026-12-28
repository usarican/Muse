# T7 · `core:database`
Read: `data.md`

- Room 3: works, favorites, `page_meta`, recent searches.
- DAOs that return `Flow` and `PagingSource`. Page and meta are written in one transaction.
- Schema export is on and committed.

Done when:
- [ ] A Room build with KSP and Kotlin 2.5.0 passes (check this first)
- [ ] In-memory tests cover order, transaction, favorite sort orders, and cache cleanup that keeps favorites
