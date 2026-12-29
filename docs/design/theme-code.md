# Theme code

The themes are code now: `androidApp/src/main/kotlin/…/theme/` and `iosApp/iosApp/Theme/`. This file keeps only the drafts that are not in them yet. **Not compiled**: T9 and T10 fix each one against the real APIs, move it into the code and delete it here.

| | Android | iOS |
| --- | --- | --- |
| Wrap the app or a preview | `MuseTheme { … }` | `.museTheme()` |
| Color | `MaterialTheme.colorScheme.primary` | `Color.museText` |
| Color without a Material role | `MuseTheme.extraColors.guideSurface` | – |
| Text style | `MaterialTheme.typography.displayLarge` | `Font.museTitleLarge` |
| Corner | `MaterialTheme.shapes.large` | `MuseRadius.card` |
| Gap | `Spacing.space16.dp` | `MuseSpacing.space16` |

**Why only Android passes the theme down.** Compose colors are fixed values, and Detail changes them with the artwork, so they travel in a `CompositionLocal`. The SwiftUI counterpart is `@Environment` with an `@Entry` in `EnvironmentValues`, not a global variable. iOS does not need it: a dynamic `UIColor` follows light and dark by itself, and nothing changes per screen. If that changes, add an `@Entry`.

## Android, for T9

```kotlin
// Detail: colors from the artwork. AI roles never follow it.
fun ColorScheme.withLockedAi(base: ColorScheme) = copy(
    tertiary = base.tertiary,
    onTertiary = base.onTertiary,
    tertiaryContainer = base.tertiaryContainer,
    onTertiaryContainer = base.onTertiaryContainer,
)
val scheme = remember(seed, dark) {
    (seed?.let { dynamicSchemeFrom(it, dark) } ?: base).withLockedAi(base) // e.g. materialkolor
}

// Reduced motion: ANIMATOR_DURATION_SCALE == 0f
motionScheme = if (reduceMotion) MotionScheme.standard() else MotionScheme.expressive()

// Fonts
val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular))
val RobotoFlex = FontFamily(Font(R.font.roboto_flex)) // variable font

fun artworkTileShape(mirror: Boolean): RoundedCornerShape {
    val large = AndroidRadius.artworkTile.dp
    val small = AndroidRadius.medium.dp
    return if (mirror) RoundedCornerShape(topStart = small, topEnd = large, bottomEnd = small, bottomStart = large)
    else RoundedCornerShape(topStart = large, topEnd = small, bottomEnd = large, bottomStart = small)
}
```

## iOS, for T10

- `IosType.subhead` is 14 pt and no system style has that size, so it needs a scaled font of its own.
- Line heights from the tokens are not applied yet. `lineSpacing` adds to the font's own line height, so `lineHeight - size` would be too much.

```swift
// Glass and the Guide button: the system draws the glass.
Button("Save", systemImage: "heart") { toggle() }
    .buttonStyle(.glass)

Button("Guide", systemImage: "sparkles") { openGuide() }
    .buttonStyle(.glassProminent)
    .tint(Color.museAIFill)
    .foregroundStyle(Color.museOnAI)

Image(systemName: "heart.fill")
    .padding(12)
    .foregroundStyle(Color.museFavoriteOnArt)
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
- Android: `MaterialTheme.motionScheme.defaultSpatialSpec()` for shape and position, `defaultEffectsSpec()` for colour and alpha; `MuseTheme` swaps to `MotionScheme.standard()` under reduced motion. Gate the caret blink and shimmer on the same flag.
