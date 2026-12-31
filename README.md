# Muse

[![CI](https://github.com/usarican/Muse/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/usarican/Muse/actions/workflows/ci.yml)
[![Coverage of the shared code](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fusarican%2FMuse%2Fbadges%2Fcoverage.json)](docs/quality.md#coverage)

Open-source Kotlin Multiplatform app for browsing the Art Institute of Chicago collection. Shared logic in Kotlin, native UI on each side: Jetpack Compose on Android, SwiftUI on iOS.

Work in progress: the modules are in place, the screens are not.

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp/` in Xcode and run it from there
- Shared tests: `./gradlew testAndroidHostTest`

How it is built: [docs/architecture.md](docs/architecture.md). Everything else: [docs/](docs/README.md).
