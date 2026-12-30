# T27 · Shared Navigator
Read: `architecture.md`, `adr/0010-shared-navigator.md`

ViewModels say where to go through one `Navigator`. Each platform keeps its own back stacks.

- [x] `Navigator`, `Route` and `Tab` in `presentation`, injected into Discover, Search, Favorites and Detail
- [x] No `NavigateTo…` effect is left
- [x] Android applies the commands to its stacks (`BackStacks`)
- [x] ADR 0010, and the specs match the code

iOS does the same in its root, in T16.
