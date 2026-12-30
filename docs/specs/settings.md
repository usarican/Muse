# Settings

Theme, AI status, cache, about.

Screens: `design/screens/{ios,android}/settings.webp`

## Contract

```kotlin
data class SettingsState(
    val themeMode: ThemeMode,        // System, Light, Dark
    val isGuideEnabled: Boolean,
    val isGuideSupported: Boolean,
    val guide: GuideAvailability,
    val cacheSizeInBytes: Long?,
    val isDemoGuideVisible: Boolean, // debug builds
    val isDemoGuideOn: Boolean,
    val version: String,
)
sealed interface SettingsIntent {
    SetTheme(mode); SetGuideEnabled(on); SetDemoGuide(on); RetryGuide; ClearCache; OpenLink(link)
}
sealed interface SettingsEffect { OpenUrl(url); ShowLicenses }
```

## Behavior

- The theme is System by default. A change applies at once in both UIs and is stored in DataStore through the shared `SettingsRepository`.
- Turning the Guide off acts like `Unsupported` everywhere.
- `Unsupported`: the switch is disabled, with the reason below it (`isGuideSupported`). While the Guide is off the device is not asked, so the switch stays usable.
- `Downloadable`: say that the model downloads when the Guide is first opened. Settings does not start it.
- A failed model download offers Try again (`RetryGuide`).
- Clear cache keeps favorites and says so before it runs. A message says when it is done.
- The cache size counts the saved texts, and each platform formats it. Images are not in it yet. On Android they are in Coil's own cache, which T15 has to add to the size and to the clearing. On iOS they are in Nuke's `DataCache` since T16, which T17 has to add to the size and to the clearing.
- Debug builds have a "Demo Guide" switch: [on-device-ai.md](../on-device-ai.md).
- About: museum API credit, open-source licenses, source code, version.

## Accepted when

- [ ] The theme survives a restart, with no flash of the wrong theme at launch.
- [ ] System follows the phone while the app is open.
- [ ] Clear cache updates the size and keeps favorites.
- [ ] The Demo Guide switch is not in release builds.

## Tests

Repository: default and saved theme. ViewModel: Guide off, cache cleared.
