import SharedLogic
import SwiftUI

@main
enum Main {
    static func main() {
        // The unit tests run inside the app and start what they need. The app would answer the Navigator before them.
        if ProcessInfo.processInfo.environment["XCTestConfigurationFilePath"] == nil {
            #if DEBUG
            // The UI tests start the app like this. Maestro writes the argument without a dash.
            if ProcessInfo.processInfo.arguments.contains("fakeMuseum") { FakeMuseum.install() }
            #endif
            iOSApp.main()
        } else {
            TestHost.main()
        }
    }
}

private struct TestHost: App {
    var body: some Scene {
        WindowGroup { EmptyView() }
    }
}

struct iOSApp: App {
    // Made here and not in a view: SwiftUI makes views again and again, and only one may follow the Navigator.
    @State private var app: AppModel
    @State private var screens: ScreenModels

    init() {
        // From Kotlin. The models need it.
        initKoin(imageCache: MuseumImages(userAgent: museumUserAgent()))
        startKeepingFavoriteImages()
        _app = State(initialValue: AppModel())
        _screens = State(initialValue: ScreenModels())
    }

    var body: some Scene {
        WindowGroup {
            ContentView(app: app, screens: screens)
        }
    }
}

/// The models of the tabs. They live as long as the app.
@MainActor
struct ScreenModels {
    let discover = DiscoverModel()
    let search = SearchModel()
    let favorites = FavoritesModel()
    let settings = SettingsModel()
}
