import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    init() {
        // From Kotlin.
        initKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
