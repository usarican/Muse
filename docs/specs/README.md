# Specs

[Discover](discover.md) · [Detail](detail.md) · [Search](search.md) · [Favorites](favorites.md) · [Settings](settings.md)

A spec is the contract for one screen on both platforms.

**Status: frozen since T13.** The types here match the code in `presentation`, and changing one is its own PR. The code has the details, in comments.

Every ViewModel has the same shape: `state: StateFlow<State>`, `effects: Flow<Effect>` and `onIntent(intent)`. Text for the user is `UiText`, which each platform turns into words.
