# Settings

Theme, AI status, cache, about.

Screens: `design/screens/{ios,android}/settings.webp`

## Contract

```kotlin
data class SettingsState(
    val themeMode: ThemeMode,        // System, Light, Dark
    val isGuideEnabled: Boolean,
    val guide: GuideAvailability,
    val cacheSize: String,
    val isDemoGuideVisible: Boolean, // debug builds
    val isDemoGuideOn: Boolean,
    val version: String,
)
sealed interface SettingsIntent { SetTheme(mode); SetGuideEnabled(on); SetDemoGuide(on); ClearCache; OpenLink(link) }
```

## Behavior

- The theme is System by default. A change applies at once in both UIs and is stored in DataStore through the shared `SettingsRepository`.
- Turning the Guide off acts like `Unsupported` everywhere.
- `Unsupported`: the switch is disabled, with the reason below it.
- Clear cache keeps favorites and says so before it runs.
- Debug builds have a "Demo Guide" switch: [on-device-ai.md](../on-device-ai.md).
- About: museum API credit, open-source licenses, source code, version.

## Accepted when

- [ ] The theme survives a restart, with no flash of the wrong theme at launch.
- [ ] System follows the phone while the app is open.
- [ ] Clear cache updates the size and keeps favorites.
- [ ] The Demo Guide switch is not in release builds.

## Tests

Repository: default and saved theme. ViewModel: Guide off, cache cleared.
