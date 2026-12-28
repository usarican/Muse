# Wave 2 · Shared core

## T11 · Swift interop spike ⏸
Waits for T2. Two hours, then decide. Read: `adr/0003-swift-interop.md`

- Follow the five steps in the ADR. If T13 is done, use the real contracts.
- The spike branch is thrown away. The result is the ADR.

Done when:
- [ ] ADR 0003 has a decision, with what worked and what did not
- [ ] `PagedArtworks` works, or the fallback in `data.md` is chosen
- [ ] Any contract that has to change is its own task

## T12 · `core:data`
Read: `data.md`, `api.md`

- `ArtworkRemoteMediator`, `Pager`, repositories, mappers.
- `SettingsRepository` with DataStore: theme, Guide switch, sort.

Done when:
- [ ] All required tests in `data.md` that belong to this layer pass
- [ ] Cache age is tested with a fake clock
- [ ] No Ktor or Room type is visible outside the module

## T13 · `presentation`
Read: `architecture.md`, all of `specs/`

- Five ViewModels, `toFooter()`, `DataError` and `GuideError` → `UiText`.
- `ViewModelProvider` and `PagedArtworks` in `sharedLogic` come with T11, not here.

Done when:
- [ ] No **Proposed** line is left in the specs
- [ ] Every ViewModel test listed in the specs passes
- [ ] The specs match the code
- [ ] The contracts are frozen: tag `contracts-v1`
