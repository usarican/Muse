# T31 · Undo after the cache was cleared
Found by the tests of T29. On both platforms:

1. Remove a favorite. The message with Undo appears.
2. Clear the cache in Settings while it is there.
3. Tap Undo. The favorite does not come back.

The work is no longer a favorite, so clearing the cache deletes its row in `works`. `restore` then only writes to `favorites`, and the foreign key refuses it. The spec says that Undo works after the user has left the screen.

Read: `data.md`, `specs/favorites.md`.

- [ ] A failing test first, in `core:data`
- [ ] Undo brings the work back, also without a connection. So `remove` has to keep what `restore` needs: the domain `Artwork` has not every column of the row
- [ ] Its images are saved again when there is a connection
