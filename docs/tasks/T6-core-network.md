# T6 · `core:network`
Read: `api.md`, `data.md` (Errors)

- Ktor client: timeout, `AIC-User-Agent`, JSON that ignores unknown keys, OkHttp on Android and Darwin on iOS.
- DTOs and calls: list, search, one work.
- Exceptions → `DataError`.

Done when:
- [ ] Real responses are saved as fixtures, and `api.md` is corrected from them
- [ ] `MockEngine` tests cover success, no connection, timeout, 4xx, 5xx, broken JSON and a null `image_id`
- [ ] No contact address is in the repo
