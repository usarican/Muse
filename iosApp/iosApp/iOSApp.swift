import SharedLogic
import SwiftUI

@main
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
