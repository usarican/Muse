# Settings

Theme, AI status, cache, about.

Screens: `design/screens/{ios,android}/settings.webp`

## Contract

```kotlin
data class SettingsState(
    val isLoaded: Boolean,           // false until the saved settings were read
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
    SetTheme(mode); SetGuideEnabled(on); SetDemoGuide(on); RetryGuide; RefreshCacheSize; ClearCache; OpenLink(link)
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
- The cache size counts the saved texts and the images, without those of favorites. Each platform formats it. Images come from the platform's `ImageCache`: Coil's on Android, Nuke's on iOS. New images alone send no new size, so the screen asks with `RefreshCacheSize` when it comes up.
- Debug builds have a "Demo Guide" switch: [on-device-ai.md](../on-device-ai.md).
- About: museum API credit, open-source licenses, source code, version.

## Accepted when

Ticked means seen on Android, on an emulator (T15), and on iOS, in a simulator (T17). Not tried on iOS: changing the phone's theme while the app is open, and the launch with a theme other than the phone's. Until the setting is read, iOS draws only the plain background, in the phone's theme.

- [ ] The theme survives a restart, with no flash of the wrong theme at launch. (Seen on Android. On iOS the launch still has to be seen. Before Android 12 the empty launch window follows the phone and not the setting.)
- [x] System follows the phone while the app is open.
- [x] Clear cache updates the size and keeps favorites.
- [x] The Demo Guide switch is not in release builds. (Tested in the ViewModel.)

## Tests

Repository: default and saved theme. ViewModel: Guide off, cache cleared.
