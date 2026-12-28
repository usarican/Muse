import SharedLogic
import SwiftUI

@main
struct iOSApp: App {
    init() {
        // Kotlin's initKoin(). The Objective-C export adds "do" to names that start with "init".
        InitKoinKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
