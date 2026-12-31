import Nuke
import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    // Made here and not in a view: SwiftUI makes views again and again, and only one may follow the Navigator.
    @State private var app: AppModel
    @State private var discover: DiscoverModel

    init() {
        // From Kotlin. The models and the images need it.
        initKoin()
        ImagePipeline.useMuseumImages(userAgent: museumUserAgent())
        _app = State(initialValue: AppModel())
        _discover = State(initialValue: DiscoverModel())
    }

    var body: some Scene {
        WindowGroup {
            ContentView(app: app, discover: discover)
        }
    }
}
