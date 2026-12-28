# Art Institute of Chicago API

Official docs: https://api.artic.edu/docs/. Everything here comes from those docs. No live request has been made yet, so T6 saves real responses as test fixtures and corrects this file.

Base URL: `https://api.artic.edu/api/v1`

| Call | Use | Notes |
| --- | --- | --- |
| `GET /artworks` | Plain listing | `page`, `limit`, `fields`, `ids`. Sorted by last update |
| `GET /artworks/{id}` | One work | `fields` |
| `GET /artworks/search` | Search and filters | `q`, `query` (Elasticsearch syntax), `sort`, `fields`, `page`, `limit` |

`pagination` in the response: `total`, `limit`, `offset`, `total_pages`, `current_page`.

## Rules

- No key. Anonymous limit: 60 requests per minute per IP. Search is debounced by 300 ms.
- `limit` is at most 100, and one search returns at most 10,000 records. We load 20 per page.
- Always send `fields`, with only what we use.
- Send an `AIC-User-Agent` header with the project name and a contact. The museum asks for an email. The repo is public, so the address comes from an untracked Gradle property, and the default is the repo URL.
- Take the image base from `config.iiif_url` in the response.
  - Detail: `{iiif_url}/{image_id}/full/843,/0/default.jpg`
  - Grid: the same with `400,`
  - `image_id` can be null. Those works are skipped in grids.

## Fields

`id, title, artist_title, artist_display, date_display, medium_display, style_title, description, short_description, image_id, thumbnail, is_public_domain, is_on_view, gallery_title, color`

The docs page did not show all of these with examples. T6 confirms them.

## Licenses

- `description` is CC BY 4.0: credit the museum wherever it appears, including Guide text made from it.
- Other artwork data is CC0.
- Images: the museum recommends public domain works. Others need their own permission. That is why Discover asks for public domain works only; see [specs/discover.md](specs/discover.md).

## If the API goes away

The Met Museum API can feed the same screens. Only `core:network` and its mappers would change.
