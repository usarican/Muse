# Theme code

The themes are code now: `androidApp/src/main/kotlin/…/theme/` and `iosApp/iosApp/Theme/`. This file keeps only the drafts that are not in them yet. They are iOS only, and **not compiled**: T10 fixes each one against the real APIs, moves it into the code and deletes it here.

Both platforms read design values the same way:

| | Android | iOS |
| --- | --- | --- |
| Wrap the app or a preview | `MuseTheme { … }` | `.museTheme()` |
| Color | `MuseTheme.colors.textPrimary` | the same |
| Text style | `MuseTheme.typography.titleLarge` | the same |
| Gap or size | `MuseTheme.dimens.space16` | the same |
| Corner | `MuseTheme.shapes.large` | `MuseTheme.shapes.card` |

The names are those in `core:design`. Values that only one platform has, such as `guideSurface` or `glassBg`, exist only there.

**`MaterialTheme` on Android.** `MuseTheme` also fills it, so that Material's own components match. Our code reads `MuseTheme`, not `MaterialTheme`: one color has two names there (`textPrimary` is `onSurface`), and `titleLarge` is a different style.

**Why only Android passes the theme down.** Compose colors are fixed values, and Detail changes them with the artwork, so they travel in a `CompositionLocal`. The SwiftUI counterpart is `@Environment` with an `@Entry` in `EnvironmentValues`, not a global variable. iOS does not need it: a dynamic `UIColor` follows light and dark by itself, and nothing changes per screen. If that changes, add an `@Entry`.

**Colors from the artwork, Android only.** Detail wraps its content in `ArtworkTheme(artwork = color)`. It changes the four primary colors and nothing else, so the AI colors stay locked. A brown or gold artwork gives a warm gray instead, because its own color would look like the AI amber. How: `ArtworkColors.kt`.

**Motion on Android.** Animate with `MuseTheme.motion`: `defaultSpatialSpec()` for shape and position, `defaultEffectsSpec()` for color and alpha. Anything that repeats or zooms asks `MuseTheme.reduceMotion` first.

**Components on Android** are in `androidApp/…/ui/component/`. They take plain values and callbacks, not types from `presentation`. Annotate a new one's preview with `@ComponentPreviews`, which shows it in light, in dark and with large text.

## iOS, for T10

- `IosType.subhead` is 14 pt and no system style has that size, so it needs a scaled font of its own.
- Line heights from the tokens are not applied yet. `lineSpacing` adds to the font's own line height, so `lineHeight - size` would be too much.

```swift
// Glass and the Guide button: the system draws the glass.
Button("Save", systemImage: "heart") { toggle() }
    .buttonStyle(.glass)

Button("Guide", systemImage: "sparkles") { openGuide() }
    .buttonStyle(.glassProminent)
    .tint(MuseTheme.colors.aiFill)
    .foregroundStyle(MuseTheme.colors.onAi)

Image(systemName: "heart.fill")
    .padding(12)
    .foregroundStyle(MuseTheme.colors.favoriteOnArt)
    .glassEffect(.regular, in: .circle)   // over art only

// Root: glass tab bar, separate search tab.
TabView {
    Tab("Discover", systemImage: "photo.artframe") { DiscoverView() }
    Tab("Favorites", systemImage: "heart") { FavoritesView() }
    Tab("Settings", systemImage: "slider.horizontal.3") { SettingsView() }
    Tab(role: .search) { SearchView() }
}
.tabBarMinimizeBehavior(.onScrollDown)
.museTheme(settings.colorScheme) // System → nil, Light → .light, Dark → .dark
```

## Motion and Reduce Motion
- iOS: `.animation(reduceMotion ? nil : .spring, value:)` with `@Environment(\.accessibilityReduceMotion) var reduceMotion`; use `.navigationTransition(.zoom(sourceID:in:))` from tile to Detail only when it's off.
