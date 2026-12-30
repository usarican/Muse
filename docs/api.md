# Art Institute of Chicago API

Official docs: https://api.artic.edu/docs/. T6 checked this file against live requests on 28 Dec 2026, except the image addresses. The saved answers are in `core/network/src/commonTest/…/Fixtures.kt`.

Base URL: `https://api.artic.edu/api/v1`

| Call | Use | Notes |
| --- | --- | --- |
| `GET /artworks` | Plain listing | `page`, `limit`, `fields`, `ids`. Sorted by last update. Includes works without an image |
| `GET /artworks/{id}` | One work | `fields` |
| `GET /artworks/search` | Search and filters | `q`, `query` (Elasticsearch syntax), `sort`, `fields`, `page`, `limit` |

`pagination` in the response: `total`, `limit`, `offset`, `total_pages`, `current_page`. Pages start at 1.

Errors come as `{"status", "error", "detail"}` with the same HTTP status: 404 for an unknown id, 403 for a `limit` over 100 or a search page past the limit below.

### Search

Public domain works with an image, 59,293 of them:

```
query[bool][must][0][term][is_public_domain]=true
query[bool][must][1][exists][field]=image_id
```

With words, these are added. "water lilies" then finds 16 works:

```
q=water lilies
query[bool][must][2][simple_query_string][query]=water lilies
query[bool][must][2][simple_query_string][default_operator]=and
query[bool][must][2][simple_query_string][flags]=NONE
```

- **`q` ranks, it does not filter.** Alone it returns every work, even for a word that does not exist, so "No results" could never appear. The second condition keeps only works that contain all the words. The price: a typo such as "picaso" finds nothing.
- `flags=NONE` makes quotes and minus signs plain text.
- Without `q` the museum's best-known works come first. Two identical requests gave the same order.

## Rules

- No key. Anonymous limit: 60 requests per minute per IP. Search is debounced by 300 ms.
- `limit` is at most 100, and one search returns at most **1,000 records**: with 20 per page, page 50 works and page 51 is a 403. The official docs say 10,000. The plain listing goes further. `total` and `total_pages` ignore this limit. We load 20 per page.
- Always send `fields`, with only what we use, and the same list in every call. The database keeps one row per work, so a call with fewer fields would erase what another one saved.
- Send an `AIC-User-Agent` header with the project name and a contact. The museum asks for an email. The repo is public, so the address comes from the Gradle property `muse.apiContact` in `~/.gradle/gradle.properties`, and the default is the repo URL. Whatever is set ends up readable inside the APK. Send it with images too: without it the image server answers iOS with 403.
- Take the image base from `config.iiif_url` in the response.
  - Detail: `{iiif_url}/{image_id}/full/843,/0/default.jpg`
  - Grid: the same with `400,`
  - `image_id` can be null. Those works are skipped in grids.

## Fields

`id, title, artist_title, artist_display, date_display, date_start, medium_display, style_title, description, short_description, image_id, thumbnail, is_public_domain, is_on_view, gallery_title, color`

All of them exist. In 400 works from the plain listing:

- Always there: `id`, `title`, `artist_display`, `is_public_domain`, `is_on_view`.
- Sometimes null: `image_id` and `thumbnail` (7%), `color`, `artist_title`, `date_start` (6–10%), `date_display`, `medium_display` (1% or less).
- Mostly null: `style_title` (74%), `description` (94%), `gallery_title` (96%), `short_description` (99%). Well-known works have them more often.

`description` is HTML. `date_start` is a year, negative for BC. `color` is HSL: `h` 0–360, `s` and `l` 0–100. `thumbnail` holds the size of the original image, `alt_text`, and a tiny base64 preview (`lqip`) that we do not read.

## Licenses

- `description` is CC BY 4.0: credit the museum wherever it appears, including Guide text made from it.
- Other artwork data is CC0.
- Images: the museum recommends public domain works. Others need their own permission. That is why Discover asks for public domain works only; see [specs/discover.md](specs/discover.md).

## If the API goes away

The Met Museum API can feed the same screens. Only `core:network` and its mappers would change.
