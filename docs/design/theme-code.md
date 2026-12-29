# Theme code

> Starting point for T9 and T10. **Not compiled yet**: fix it against the real APIs, then delete this file, because the code becomes the source.

Tokens map one-to-one to a `MuseTheme` on each platform. Put the Kotlin theme in `androidApp` (or a `ui-android` module); shared KMP code holds no colours, only the `ThemeMode` setting. Put the Swift theme in the iOS app target. `md-*` tokens become `ColorScheme` roles; `ios-*` tokens become `Color.muse…`.

The values come from the generated `MuseTokens.kt` and `MuseTokens.swift`: no literal is copied here or into a theme. A token with a semantic name, such as `ai-text`, exists only under that name.

## Android: Compose `MuseTheme`

```kotlin
// MuseColors.kt: md-* tokens
val MuseLightScheme = lightColorScheme(
    primary = Color(MuseTokens.Light.PRIMARY),
    onPrimary = Color(MuseTokens.Light.ON_PRIMARY),
    primaryContainer = Color(MuseTokens.Light.PRIMARY_CONTAINER),
    onPrimaryContainer = Color(MuseTokens.Light.ON_PRIMARY_CONTAINER),
    tertiary = Color(MuseTokens.Light.AI_TEXT),
    onTertiary = Color(MuseTokens.Light.ON_TERTIARY),
    tertiaryContainer = Color(MuseTokens.Light.AI_CONTAINER),
    onTertiaryContainer = Color(MuseTokens.Light.ON_AI_CONTAINER),
    background = Color(MuseTokens.Light.BACKGROUND),
    surface = Color(MuseTokens.Light.BACKGROUND),
    onSurface = Color(MuseTokens.Light.TEXT_PRIMARY),
    onSurfaceVariant = Color(MuseTokens.Light.TEXT_SECONDARY),
    surfaceContainerLow = Color(MuseTokens.Light.SURFACE_CONTAINER_LOW),
    surfaceContainer = Color(MuseTokens.Light.SURFACE_CONTAINER),
    surfaceContainerHigh = Color(MuseTokens.Light.SURFACE_CONTAINER_HIGH),
    outline = Color(MuseTokens.Light.OUTLINE),
    outlineVariant = Color(MuseTokens.Light.OUTLINE_VARIANT),
    error = Color(MuseTokens.Light.ERROR),
    errorContainer = Color(MuseTokens.Light.ERROR_CONTAINER),
)

val MuseDarkScheme = darkColorScheme(
    primary = Color(MuseTokens.Dark.PRIMARY),
    onPrimary = Color(MuseTokens.Dark.ON_PRIMARY),
    primaryContainer = Color(MuseTokens.Dark.PRIMARY_CONTAINER),
    onPrimaryContainer = Color(MuseTokens.Dark.ON_PRIMARY_CONTAINER),
    tertiary = Color(MuseTokens.Dark.AI_TEXT),
    onTertiary = Color(MuseTokens.Dark.ON_TERTIARY),
    tertiaryContainer = Color(MuseTokens.Dark.AI_CONTAINER),
    onTertiaryContainer = Color(MuseTokens.Dark.ON_AI_CONTAINER),
    background = Color(MuseTokens.Dark.BACKGROUND),
    surface = Color(MuseTokens.Dark.BACKGROUND),
    onSurface = Color(MuseTokens.Dark.TEXT_PRIMARY),
    onSurfaceVariant = Color(MuseTokens.Dark.TEXT_SECONDARY),
    surfaceContainerLow = Color(MuseTokens.Dark.SURFACE_CONTAINER_LOW),
    surfaceContainer = Color(MuseTokens.Dark.SURFACE_CONTAINER),
    surfaceContainerHigh = Color(MuseTokens.Dark.SURFACE_CONTAINER_HIGH),
    outline = Color(MuseTokens.Dark.OUTLINE),
    outlineVariant = Color(MuseTokens.Dark.OUTLINE_VARIANT),
    error = Color(MuseTokens.Dark.ERROR),
    errorContainer = Color(MuseTokens.Dark.ERROR_CONTAINER),
)

@Immutable data class MuseExtraColors(val guideSurface: Color) // md-guide-surface
val MuseLightExtras = MuseExtraColors(guideSurface = Color(MuseTokens.Light.GUIDE_SURFACE))
val MuseDarkExtras = MuseExtraColors(guideSurface = Color(MuseTokens.Dark.GUIDE_SURFACE))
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
// MuseShapes.kt: md-shape-* tokens
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val MuseShapes = Shapes(
    extraSmall = RoundedCornerShape(MuseTokens.Radius.SHAPE_EXTRA_SMALL.dp),
    small = RoundedCornerShape(MuseTokens.Radius.SHAPE_SMALL.dp),
    medium = RoundedCornerShape(MuseTokens.Radius.SHAPE_MEDIUM.dp),
    large = RoundedCornerShape(MuseTokens.Radius.SHAPE_LARGE.dp),
    largeIncreased = RoundedCornerShape(MuseTokens.Radius.SHAPE_LARGE_INCREASED.dp),
    extraLarge = RoundedCornerShape(MuseTokens.Radius.SHAPE_EXTRA_LARGE.dp),
    extraLargeIncreased = RoundedCornerShape(MuseTokens.Radius.SHAPE_EXTRA_LARGE_INCREASED.dp),
    extraExtraLarge = RoundedCornerShape(MuseTokens.Radius.SHAPE_EXTRA_EXTRA_LARGE.dp),
)
fun artworkTileShape(mirror: Boolean): RoundedCornerShape {
    val large = MuseTokens.Radius.SHAPE_ARTWORK_TILE.dp
    val small = MuseTokens.Radius.SHAPE_MEDIUM.dp
    return if (mirror) RoundedCornerShape(topStart = small, topEnd = large, bottomEnd = small, bottomStart = large)
    else RoundedCornerShape(topStart = large, topEnd = small, bottomEnd = large, bottomStart = small)
}
```

```kotlin
// MuseType.kt: MuseTokens.Type
val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular))
val RobotoFlex = FontFamily(Font(R.font.roboto_flex)) // variable font

fun style(family: FontFamily, size: Int, line: Int, weight: Int, tracking: Double) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)

val MuseTypography = Typography(
    displayLarge = MuseTokens.Type.TitleLarge.run { style(InstrumentSerif, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    headlineLarge = MuseTokens.Type.TitleArtwork.run { style(InstrumentSerif, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    headlineMedium = MuseTokens.Type.TitleSection.run { style(InstrumentSerif, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    bodyLarge = MuseTokens.Type.Body.run { style(RobotoFlex, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    titleMedium = MuseTokens.Type.TitleMedium.run { style(RobotoFlex, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    labelLarge = MuseTokens.Type.LabelLarge.run { style(RobotoFlex, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
    labelMedium = MuseTokens.Type.LabelMedium.run { style(RobotoFlex, SIZE, LINE_HEIGHT, WEIGHT, TRACKING) },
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
// MuseColor.swift: ios-* tokens
extension Color {
    /// 0xAARRGGBB, as in MuseTokens.
    init(argb: UInt32) {
        self.init(.sRGB, red: Double((argb >> 16) & 0xFF) / 255,
                  green: Double((argb >> 8) & 0xFF) / 255,
                  blue: Double(argb & 0xFF) / 255,
                  opacity: Double(argb >> 24) / 255)
    }
    /// Follows the active color scheme, so views never branch on it.
    init(light: UInt32, dark: UInt32) {
        self.init(uiColor: UIColor { UIColor(Color(argb: $0.userInterfaceStyle == .dark ? dark : light)) })
    }

    static let museBackground = Color(light: MuseTokens.Light.background, dark: MuseTokens.Dark.background)
    static let museText = Color(light: MuseTokens.Light.textPrimary, dark: MuseTokens.Dark.textPrimary)
    static let museSecondary = Color(light: MuseTokens.Light.textSecondary, dark: MuseTokens.Dark.textSecondary)
    static let museTertiary = Color(light: MuseTokens.Light.tertiary, dark: MuseTokens.Dark.tertiary)
    static let museHairline = Color(light: MuseTokens.Light.hairline, dark: MuseTokens.Dark.hairline)
    static let museFill = Color(light: MuseTokens.Light.fill, dark: MuseTokens.Dark.fill)
    static let museFavorite = Color(light: MuseTokens.Light.favorite, dark: MuseTokens.Dark.favorite)
    static let museFavoriteOnArt = Color(light: MuseTokens.Light.favoriteOnArt, dark: MuseTokens.Dark.favoriteOnArt)
    static let museOnArt = Color(light: MuseTokens.Light.onArt, dark: MuseTokens.Dark.onArt)
    static let museAI = Color(light: MuseTokens.Light.aiText, dark: MuseTokens.Dark.aiText)
    static let museAIFill = Color(light: MuseTokens.Light.aiFill, dark: MuseTokens.Dark.aiFill)
    static let museOnAI = Color(light: MuseTokens.Light.onAi, dark: MuseTokens.Dark.onAi)
    static let museAITintFill = Color(light: MuseTokens.Light.aiContainer, dark: MuseTokens.Dark.aiContainer)
    static let museOnAITint = Color(light: MuseTokens.Light.onAiContainer, dark: MuseTokens.Dark.onAiContainer)
    static let museAITintBorder = Color(light: MuseTokens.Light.aiTintBorder, dark: MuseTokens.Dark.aiTintBorder)
}
```

```swift
// MuseFont.swift: ios-* type styles. Serif scales with Dynamic Type via relativeTo.
extension Font {
    static func museSerif(_ size: Double, relativeTo style: Font.TextStyle) -> Font {
        .custom("InstrumentSerif-Regular", size: size, relativeTo: style)
    }
    static let museLargeTitle  = museSerif(MuseTokens.Typography.TitleLarge.size, relativeTo: .largeTitle)
    static let museDetailTitle = museSerif(MuseTokens.Typography.TitleArtwork.size, relativeTo: .title)
    static let museSection     = museSerif(MuseTokens.Typography.TitleSection.size, relativeTo: .title2)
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
        let token = MuseTokens.Typography.Eyebrow.self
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
