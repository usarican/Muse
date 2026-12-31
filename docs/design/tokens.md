# Design tokens

The values live in shared Kotlin, in [`core:design`](../../core/design/src/commonMain/kotlin/com/ibrahimutkusarican/muse/core/design). Each one says there what it is for. Why: [ADR 0008](../adr/0008-shared-design-tokens.md).

| File | iOS | Android | Both |
| --- | --- | --- | --- |
| `Colors.kt` | `IosColors` | `AndroidColors` | `MuseColors` |
| `Type.kt` | `IosType` | `AndroidType` | `MuseType` |
| `Dimens.kt` | `IosDimens`, `IosRadius` | `AndroidDimens`, `AndroidRadius` | `MuseDimens`, `Spacing` |

- The interfaces in the last column name the roles that both platforms have, such as `aiText`. Each platform gives its own value.
- A role that only one platform has, such as iOS glass, is only in that platform's object.
- `favorite` is iOS only. The Android heart follows `primary`, which changes with the artwork on Detail.

## Names in the Muse Design System

Most names are the same without the prefix: `ios-hairline` is `IosColors.hairline`, `md-outline` is `AndroidColors.outline`. The shared roles differ:

| Here | iOS | Android |
| --- | --- | --- |
| `background` | `ios-bg` | `md-background` |
| `textPrimary` | `ios-text` | `md-on-surface` |
| `textSecondary` | `ios-secondary` | `md-on-surface-variant` |
| `aiText` | `ios-ai` | `md-tertiary` |
| `aiFill` | `ios-ai-fill` | `md-tertiary-container` |
| `onAi` | `ios-on-ai` | `md-on-tertiary-container` |
| `aiContainer` | `ios-ai-tint-fill` | `md-tertiary-container` |
| `onAiContainer` | `ios-ai` | `md-on-tertiary-container` |
| `titleLarge` | `ios-large-title` | `md-display` |
| `titleArtwork` | `ios-detail-title` | `md-hero-title` |
| `titleSection` | `ios-section` | `md-headline` |
| `screenMargin` | `space-20` | `space-16` |
| `touchTarget` | `target-ios` | `target-md` |

`ios-tertiary` is `IosColors.textTertiary`, so that nobody takes it for Material's amber `tertiary`.

## Using one

**UI code reads colors, text styles, sizes and corners only from `MuseTheme`, on both platforms.** No literals, and no `MaterialTheme.colorScheme` or `.typography` outside the theme files. If a value is missing, add it first.

```kotlin
Text(title, color = MuseTheme.colors.textPrimary, style = MuseTheme.typography.titleLarge)
```
```swift
Text(title).foregroundStyle(MuseTheme.colors.textPrimary).font(MuseTheme.typography.titleLarge)
```

- Use a role for its meaning, not because its color happens to fit. `aiText` is for AI content only.
- A size that belongs to one component, such as an icon inside a button, still comes from a `space…` value if one fits. If none fits, add a token.
- Only the theme files import `core:design` tokens, and on iOS only they import `CoreDesign`.

## Adding one

First look for a role that already has this meaning. Two names for one meaning is how values drift apart.

**1. The value, in `core:design`.** Write a KDoc line that says what it is for.

| It is for | Put it in |
| --- | --- |
| Both platforms | the interface (`MuseColors`, `MuseType`, `MuseDimens`) and both objects. The build fails until both have it |
| One platform | only that platform's object |
| A gap, the same on both | `Spacing` |
| A corner | `IosRadius` or `AndroidRadius` |

**2. The theme, on each platform that has it.** Keep the name from step 1.

| | Android, `androidApp/…/theme/` | iOS, `iosApp/iosApp/Theme/` |
| --- | --- | --- |
| Color | `ThemeColors.kt`: the property, and its line in `themeColors()`. If a Material component should use it too, its role in `toColorScheme()` | `ThemeColors.swift`: one `let` |
| Text style | `ThemeTypography.kt`: one `val`. If it replaces a Material style, its line in `MaterialTypography` | `ThemeTypography.swift`: one `let`, relative to a system text style so that it scales |
| Gap or size | `ThemeDimens.kt`: one `val` | `ThemeDimens.swift`: one `let` in `Dimens` |
| Corner | `ThemeDimens.kt`: one `val` in `ThemeShapes`. If it is one of Material's slots, its line in `MaterialShapeScale` too | `ThemeDimens.swift`: one `let` in `Shapes` |

The compiler does not notice a forgotten iOS theme line, only a missing value in step 1.

**3. The test.** A color that carries text, or that text sits on, gets a line in `ContrastTest`. Run `./gradlew :core:design:testAndroidHostTest`. Glass mixes with what is behind it, so its colors are measured on the screen by `GlassContrastTests` in the iOS app.

**4. The design.** Make the same change in the Muse Design System. If its name differs there, add it to the table above.

To change a value, only steps 1, 3 and 4 apply.

Rules that hold everywhere are in [README.md](README.md). 
## In code

- **Our code reads `MuseTheme`, not `MaterialTheme`.** On Android `MuseTheme` also fills `MaterialTheme`, so that Material's own components match. One color has two names there (`textPrimary` is `onSurface`), and `titleLarge` is a different style.
- **Only Android passes the theme down.** Detail changes four colors with the artwork (`ArtworkTheme`), so they travel in a `CompositionLocal`. On iOS nothing changes per screen, and a dynamic `UIColor` follows light and dark by itself.
- **iOS text styles.** `.font(MuseTheme.typography.…)` for most. Three are modifiers, because a font alone cannot do them: `museEyebrow()`, `museSubhead()` (14 pt, which no system style has) and `museReading()` (text of several lines, with the line height of the design).
- **Glass** is `museGlass(in:overArt:)`. It is the system's glass from iOS 26 on, and a plain ground before.
- **Motion.** Android animates with `MuseTheme.motion` and asks `MuseTheme.reduceMotion` before anything repeats or zooms. iOS asks `@Environment(\.accessibilityReduceMotion)`.
- **The zoom into Detail** starts at the image that was tapped: `Modifier.artworkZoom()` on Android, `.zoomSource()` and `.zoomDestination()` on iOS. A new place that opens works gets a `ZoomSource`.
- **Components** are in `androidApp/…/ui/component/` and `iosApp/iosApp/Components/`. They take plain values and callbacks, not types from `presentation`. Each has previews in light, in dark and with large text.
