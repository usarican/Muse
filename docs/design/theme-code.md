# Theme code

> Starting point for T9 and T10. **Not compiled yet**: fix it against the real APIs, then delete this file, because the code becomes the source.

Tokens map one-to-one to a `MuseTheme` on each platform. Put the Kotlin theme in `androidApp` (or a `ui-android` module); shared KMP code holds no colours, only the `ThemeMode` setting. Put the Swift theme in the iOS app target. `md-*` tokens become `ColorScheme` roles; `ios-*` tokens become `Color.muse…`.

## Android: Compose `MuseTheme`

```kotlin
// MuseColors.kt: md-* tokens
val MuseLightScheme = lightColorScheme(
    primary = Color(0xFF2F628C),            // md-primary
    onPrimary = Color(0xFFFFFFFF),          // md-on-primary
    primaryContainer = Color(0xFFCEE5FF),   // md-primary-container
    onPrimaryContainer = Color(0xFF001D33), // md-on-primary-container
    tertiary = Color(0xFF7A5900),           // md-tertiary: AI amber
    onTertiary = Color(0xFFFFFFFF),         // md-on-tertiary
    tertiaryContainer = Color(0xFFFFDEA6),  // md-tertiary-container
    onTertiaryContainer = Color(0xFF261900),// md-on-tertiary-container
    background = Color(0xFFF8F9FF),         // md-background
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF191C20),          // md-on-surface
    onSurfaceVariant = Color(0xFF42474E),   // md-on-surface-variant
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEEF4),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
)

val MuseDarkScheme = darkColorScheme(
    primary = Color(0xFF9ACBFA),
    onPrimary = Color(0xFF003353),
    primaryContainer = Color(0xFF0D4A73),
    onPrimaryContainer = Color(0xFFCEE5FF),
    tertiary = Color(0xFFF1C06A),
    onTertiary = Color(0xFF402D00),
    tertiaryContainer = Color(0xFF5C4300),
    onTertiaryContainer = Color(0xFFFFDEA6),
    background = Color(0xFF101418),
    surface = Color(0xFF101418),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF272A2F),
    onSurface = Color(0xFFE1E2E8),
    onSurfaceVariant = Color(0xFFC2C7CF),
    outline = Color(0xFF8C9199),
    outlineVariant = Color(0xFF42474E),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
)

@Immutable data class MuseExtraColors(val guideSurface: Color) // md-guide-surface
val MuseLightExtras = MuseExtraColors(guideSurface = Color(0xFFFFF4E2))
val MuseDarkExtras = MuseExtraColors(guideSurface = Color(0xFF2A2314))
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
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)
fun artworkTileShape(mirror: Boolean) =
    if (!mirror) RoundedCornerShape(topStart = 40.dp, topEnd = 12.dp, bottomEnd = 40.dp, bottomStart = 12.dp)
    else RoundedCornerShape(topStart = 12.dp, topEnd = 40.dp, bottomEnd = 12.dp, bottomStart = 40.dp)
```

```kotlin
// MuseType.kt: md-* type styles
val InstrumentSerif = FontFamily(Font(R.font.instrument_serif_regular))
val RobotoFlex = FontFamily(Font(R.font.roboto_flex)) // variable font

val MuseTypography = Typography(
    displayLarge   = TextStyle(fontFamily = InstrumentSerif, fontSize = 50.sp, lineHeight = 52.sp), // md-display
    headlineLarge  = TextStyle(fontFamily = InstrumentSerif, fontSize = 30.sp, lineHeight = 34.sp), // md-hero-title
    headlineMedium = TextStyle(fontFamily = InstrumentSerif, fontSize = 28.sp, lineHeight = 32.sp), // md-headline
    bodyLarge      = TextStyle(fontFamily = RobotoFlex, fontSize = 16.sp, lineHeight = 24.sp),      // md-body
    titleMedium    = TextStyle(fontFamily = RobotoFlex, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    labelLarge     = TextStyle(fontFamily = RobotoFlex, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium    = TextStyle(fontFamily = RobotoFlex, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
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
    init(hex: UInt32, opacity: Double = 1) {
        self.init(.sRGB, red: Double((hex >> 16) & 0xFF) / 255,
                  green: Double((hex >> 8) & 0xFF) / 255,
                  blue: Double(hex & 0xFF) / 255, opacity: opacity)
    }
    /// Follows the active color scheme, so views never branch on it.
    init(light: Color, dark: Color) {
        self.init(uiColor: UIColor { $0.userInterfaceStyle == .dark ? UIColor(dark) : UIColor(light) })
    }

    static let museBackground = Color(light: Color(hex: 0xF7F7F5), dark: Color(hex: 0x0A0A0B)) // ios-bg
    static let museText = Color(light: Color(hex: 0x161618), dark: Color(hex: 0xF5F3EF)) // ios-text
    static let museSecondary = Color(light: Color(hex: 0x5C5A55), dark: Color(hex: 0xA3A09A)) // ios-secondary
    static let museTertiary = Color(light: Color(hex: 0x686660), dark: Color(hex: 0x8E8B85)) // ios-tertiary
    static let museHairline = Color(light: Color(hex: 0x000000, opacity: 0.12), dark: Color(hex: 0xFFFFFF, opacity: 0.12)) // ios-hairline
    static let museFill = Color(light: Color(hex: 0x000000, opacity: 0.05), dark: Color(hex: 0xFFFFFF, opacity: 0.08)) // ios-fill
    static let museFavorite = Color(light: Color(hex: 0xC9264A), dark: Color(hex: 0xFF6B81)) // ios-favorite
    static let museAI = Color(light: Color(hex: 0x7A5200), dark: Color(hex: 0xF2C46D)) // ios-ai: text and icons
    static let museAITintFill = Color(light: Color(hex: 0xF2C46D, opacity: 0.28), dark: Color(hex: 0xF2C46D, opacity: 0.10)) // ios-ai-tint-fill
    static let museAITintBorder = Color(light: Color(hex: 0x7A5200, opacity: 0.35), dark: Color(hex: 0xF2C46D, opacity: 0.35)) // ios-ai-tint-border

    // Same in both themes
    static let museAIFill        = Color(hex: 0xF2C46D) // ios-ai-fill
    static let museOnAI          = Color(hex: 0x1A1406) // ios-on-ai
    static let museOnArt         = Color(hex: 0xF5F3EF) // ios-on-art
    static let museFavoriteOnArt = Color(hex: 0xFF6B81) // ios-favorite-on-art
}

enum MuseRadius { // ios-radius-*
    static let tile: CGFloat = 20, card: CGFloat = 24, hero: CGFloat = 30, sheet: CGFloat = 34
}
enum MuseSpace { // space-*
    static let s4: CGFloat = 4, s8: CGFloat = 8, s12: CGFloat = 12, s16: CGFloat = 16
    static let s20: CGFloat = 20, s24: CGFloat = 24, s32: CGFloat = 32, s48: CGFloat = 48
}
```

```swift
// MuseFont.swift: ios-* type styles. Serif scales with Dynamic Type via relativeTo.
extension Font {
    static func museSerif(_ size: CGFloat, relativeTo style: Font.TextStyle) -> Font {
        .custom("InstrumentSerif-Regular", size: size, relativeTo: style)
    }
    static let museLargeTitle  = museSerif(44, relativeTo: .largeTitle) // 44/48
    static let museDetailTitle = museSerif(38, relativeTo: .title)      // 38/42
    static let museSection     = museSerif(26, relativeTo: .title2)     // 26/30
    static let museBody        = Font.callout                           // SF Pro 16
    static let museCaption     = Font.caption                           // SF Pro 12
    static let museEyebrow     = Font.caption2.weight(.semibold)        // SF Pro 11, +1.4 tracking
}

struct MuseText: ViewModifier { // applies line height + tracking from the token
    let font: Font; let size: CGFloat; let lineHeight: CGFloat; var tracking: CGFloat = 0
    func body(content: Content) -> some View {
        content.font(font).lineSpacing(lineHeight - size).tracking(tracking)
    }
}
extension View {
    func museEyebrow() -> some View {
        modifier(MuseText(font: .museEyebrow, size: 11, lineHeight: 14, tracking: 1.4)).textCase(.uppercase)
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
