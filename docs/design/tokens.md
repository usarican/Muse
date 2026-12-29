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

## Changing one

1. Change it in `core:design`. A new role for both platforms goes into the interface first.
2. Run `./gradlew :core:design:testAndroidHostTest`: it checks that text stays readable.
3. Make the same change in the Muse Design System.

Rules that hold everywhere are in [README.md](README.md). How themes use the tokens: [theme-code.md](theme-code.md).
