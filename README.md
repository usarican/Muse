# Muse

Open-source Kotlin Multiplatform app for browsing the Art Institute of Chicago collection. Shared logic in Kotlin, native UI on each side: Jetpack Compose on Android, SwiftUI on iOS.

Work in progress: the modules are in place, the screens are not.

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp/` in Xcode and run it from there
- Shared tests: `./gradlew testAndroidHostTest`

How it is built: [docs/architecture.md](docs/architecture.md). Everything else: [docs/](docs/README.md).
