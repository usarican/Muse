# Theme code

> Starting point for T9 and T10. **Not compiled yet**: fix it against the real APIs, then delete this file, because the code becomes the source.

Each platform turns the tokens in `core:design` into its own `MuseTheme`: the Kotlin theme in `androidApp`, the Swift theme in the iOS app target. No literal is copied here or into a theme. On iOS only the theme files import `SharedLogic`; Views use `Color.muse…` and `Font.muse…`.

## Android: Compose `MuseTheme`

```kotlin
// MuseColors.kt: AndroidColors
val MuseLightScheme = lightColorScheme(
    primary = Color(AndroidColors.primary.light),
    onPrimary = Color(AndroidColors.onPrimary.light),
    primaryContainer = Color(AndroidColors.primaryContainer.light),
    onPrimaryContainer = Color(AndroidColors.onPrimaryContainer.light),
    tertiary = Color(AndroidColors.aiText.light),
    onTertiary = Color(AndroidColors.onTertiary.light),
    tertiaryContainer = Color(AndroidColors.aiContainer.light),
    onTertiaryContainer = Color(AndroidColors.onAiContainer.light),
    background = Color(AndroidColors.background.light),
    surface = Color(AndroidColors.background.light),
    onSurface = Color(AndroidColors.textPrimary.light),
    onSurfaceVariant = Color(AndroidColors.textSecondary.light),
    surfaceContainerLow = Color(AndroidColors.surfaceContainerLow.light),
    surfaceContainer = Color(AndroidColors.surfaceContainer.light),
    surfaceContainerHigh = Color(AndroidColors.surfaceContainerHigh.light),
    outline = Color(AndroidColors.outline.light),
    outlineVariant = Color(AndroidColors.outlineVariant.light),
    error = Color(AndroidColors.error.light),
    errorContainer = Color(AndroidColors.errorContainer.light),
)

val MuseDarkScheme = darkColorScheme(
    primary = Color(AndroidColors.primary.dark),
    onPrimary = Color(AndroidColors.onPrimary.dark),
    primaryContainer = Color(AndroidColors.primaryContainer.dark),
    onPrimaryContainer = Color(AndroidColors.onPrimaryContainer.dark),
    tertiary = Color(AndroidColors.aiText.dark),
    onTertiary = Color(AndroidColors.onTertiary.dark),
    tertiaryContainer = Color(AndroidColors.aiContainer.dark),
    onTertiaryContainer = Color(AndroidColors.onAiContainer.dark),
    background = Color(AndroidColors.background.dark),
    surface = Color(AndroidColors.background.dark),
    onSurface = Color(AndroidColors.textPrimary.dark),
    onSurfaceVariant = Color(AndroidColors.textSecondary.dark),
    surfaceContainerLow = Color(AndroidColors.surfaceContainerLow.dark),
    surfaceContainer = Color(AndroidColors.surfaceContainer.dark),
    surfaceContainerHigh = Color(AndroidColors.surfaceContainerHigh.dark),
    outline = Color(AndroidColors.outline.dark),
    outlineVariant = Color(AndroidColors.outlineVariant.dark),
    error = Color(AndroidColors.error.dark),
    errorContainer = Color(AndroidColors.errorContainer.dark),
)

@Immutable data class MuseExtraColors(val guideSurface: Color)
val MuseLightExtras = MuseExtraColors(guideSurface = Color(AndroidColors.guideSurface.light))
val MuseDarkExtras = MuseExtraColors(guideSurface = Color(AndroidColors.guideSurface.dark))
val LocalMuseColors = staticCompositionLocalOf { MuseLightExtras }

// AI roles never follow the artwork.
fun ColorScheme.withLockedAi(base: ColorScheme) = copy(
    tertiary = base.tertiary,
    onTertiary = base.onTertiary,
    tertiaryContainer = base.tertiaryContainer,
    onTertiaryContainer = base.onTertiaryContainer,
)
```

```kotlin
// MuseShapes.kt: AndroidRadius
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val MuseShapes = Shapes(
    extraSmall = RoundedCornerShape(AndroidRadius.extraSmall.dp),
    small = RoundedCornerShape(AndroidRadius.small.dp),
    medium = RoundedCornerShape(AndroidRadius.medium.dp),
    large = RoundedCornerShape(AndroidRadius.large.dp),
    largeIncreased = RoundedCornerShape(AndroidRadius.largeIncreased.dp),
    extraLarge = RoundedCornerShape(AndroidRadius.extraLarge.dp),
    extraLargeIncreased = RoundedCornerShape(AndroidRadius.extraLargeIncreased.dp),
    extraExtraLarge = RoundedCornerShape(AndroidRadius.extraExtraLarge.dp),
)
fun artworkTileShape(mirror: Boolean): RoundedCornerShape {
    val large = AndroidRadius.artworkTile.dp
    val small = AndroidRadius.medium.dp
    return if (mirror) RoundedCornerShape(topStart = small, topEnd = large, bottomEnd = small, bottomStart = large)
    else RoundedCornerShape(topStart = large, topEnd = small, bottomEnd = large, bottomStart = small)
}
```

```kotlin
// MuseType.kt: AndroidType
val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular))
val RobotoFlex = FontFamily(Font(R.font.roboto_flex)) // variable font

fun TypeToken.toTextStyle(font: FontFamily) = TextStyle(
    fontFamily = font,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)

val MuseTypography = Typography(
    displayLarge = AndroidType.titleLarge.toTextStyle(InstrumentSerif),
    headlineLarge = AndroidType.titleArtwork.toTextStyle(InstrumentSerif),
    headlineMedium = AndroidType.titleSection.toTextStyle(InstrumentSerif),
    bodyLarge = AndroidType.body.toTextStyle(RobotoFlex),
    titleMedium = AndroidType.titleMedium.toTextStyle(RobotoFlex),
    labelLarge = AndroidType.labelLarge.toTextStyle(RobotoFlex),
    labelMedium = AndroidType.labelMedium.toTextStyle(RobotoFlex),
)
```

```kotlin
// MuseTheme.kt
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MuseTheme(
    themeMode: ThemeMode = ThemeMode.System, // shared enum: System, Light, Dark
    seed: Color? = null,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val base = if (dark) MuseDarkScheme else MuseLightScheme
    val scheme = remember(seed, dark) {
        (seed?.let { dynamicSchemeFrom(it, dark) } ?: base).withLockedAi(base) // e.g. materialkolor
    }
    val reduceMotion = rememberReduceMotion() // ANIMATOR_DURATION_SCALE == 0f
    CompositionLocalProvider(LocalMuseColors provides if (dark) MuseDarkExtras else MuseLightExtras) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            shapes = MuseShapes,
            typography = MuseTypography,
            motionScheme = if (reduceMotion) MotionScheme.standard() else MotionScheme.expressive(),
            content = content,
        )
    }
}
```

## iOS: SwiftUI `MuseTheme`

```swift
// MuseColor.swift: IosColors
import SharedLogic
import SwiftUI

extension Color {
    /// 0xAARRGGBB, as in ColorToken.
    init(argb: Int64) {
        self.init(.sRGB, red: Double((argb >> 16) & 0xFF) / 255,
                  green: Double((argb >> 8) & 0xFF) / 255,
                  blue: Double(argb & 0xFF) / 255,
                  opacity: Double(argb >> 24) / 255)
    }
    /// Follows the active color scheme, so views never branch on it.
    init(_ token: ColorToken) {
        self.init(uiColor: UIColor { UIColor(Color(argb: $0.userInterfaceStyle == .dark ? token.dark : token.light)) })
    }

    static let museBackground = Color(IosColors.shared.background)
    static let museText = Color(IosColors.shared.textPrimary)
    static let museSecondary = Color(IosColors.shared.textSecondary)
    static let museTertiary = Color(IosColors.shared.textTertiary)
    static let museHairline = Color(IosColors.shared.hairline)
    static let museFill = Color(IosColors.shared.fill)
    static let museFavorite = Color(IosColors.shared.favorite)
    static let museFavoriteOnArt = Color(IosColors.shared.favoriteOnArt)
    static let museOnArt = Color(IosColors.shared.onArt)
    static let museAI = Color(IosColors.shared.aiText)
    static let museAIFill = Color(IosColors.shared.aiFill)
    static let museOnAI = Color(IosColors.shared.onAi)
    static let museAITintFill = Color(IosColors.shared.aiContainer)
    static let museOnAITint = Color(IosColors.shared.onAiContainer)
    static let museAITintBorder = Color(IosColors.shared.aiTintBorder)
}
```

```swift
// MuseFont.swift: IosType. Serif scales with Dynamic Type via relativeTo.
import SharedLogic
import SwiftUI

extension Font {
    static func museSerif(_ size: Double, relativeTo style: Font.TextStyle) -> Font {
        .custom("InstrumentSerif-Regular", size: size, relativeTo: style)
    }
    static let museLargeTitle  = museSerif(IosType.shared.titleLarge.size, relativeTo: .largeTitle)
    static let museDetailTitle = museSerif(IosType.shared.titleArtwork.size, relativeTo: .title)
    static let museSection     = museSerif(IosType.shared.titleSection.size, relativeTo: .title2)
    // SF Pro uses the system styles, so that it scales. Their default sizes match the tokens.
    static let museBody        = Font.callout
    static let museCaption     = Font.caption
    static let museEyebrow     = Font.caption2.weight(.semibold)
}

struct MuseText: ViewModifier { // applies line height + tracking from the token
    let font: Font; let size: Double; let lineHeight: Double; let tracking: Double
    func body(content: Content) -> some View {
        content.font(font).lineSpacing(lineHeight - size).tracking(tracking)
    }
}
extension View {
    func museEyebrow() -> some View {
        let token = IosType.shared.eyebrow
        return modifier(MuseText(font: .museEyebrow, size: token.size, lineHeight: token.lineHeight, tracking: token.tracking))
            .textCase(.uppercase)
    }
}
```

```swift
// Glass and the Guide button: the system draws the glass.
Button("Save", systemImage: "heart") { toggle() }
    .buttonStyle(.glass)

Button("Guide", systemImage: "sparkles") { openGuide() }
    .buttonStyle(.glassProminent)
    .tint(.museAIFill)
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
.preferredColorScheme(settings.themeMode.colorScheme) // System → nil, Light → .light, Dark → .dark
.background(Color.museBackground)
```

## Motion and Reduce Motion
- iOS: `.animation(reduceMotion ? nil : .spring, value:)` with `@Environment(\.accessibilityReduceMotion) var reduceMotion`; use `.navigationTransition(.zoom(sourceID:in:))` from tile to Detail only when it's off.
- Android: `MaterialTheme.motionScheme.defaultSpatialSpec()` for shape and position, `defaultEffectsSpec()` for colour and alpha; `MuseTheme` swaps to `MotionScheme.standard()` under reduced motion. Gate the caret blink and shimmer on the same flag.
