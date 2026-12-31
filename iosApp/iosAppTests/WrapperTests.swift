import Foundation
@testable import Muse
import SharedLogic
import Testing

/// The Swift wrappers with the real shared code behind them. Only the museum is a fake.
///
/// One at a time, because they share one Koin, one database and one `Navigator`, as in the app.
@MainActor
@Suite(.serialized, .timeLimit(.minutes(1)))
struct WrapperTests {
    init() { _ = TestApp.shared }
}

/// What `iOSApp` starts, once for all tests.
@MainActor
struct TestApp {
    static let shared = TestApp()

    let images: MuseumImages
    /// Follows the shared `Navigator`. There can be only one, because each command arrives once.
    let app: AppModel

    private init() {
        // An empty home, so that the tests neither see nor change the data of the app in this simulator.
        let home = FileManager.default.temporaryDirectory.appending(path: "tests-\(UUID().uuidString)")
        setenv("CFFIXED_USER_HOME", home.path, 1)
        precondition(
            URL.applicationSupportDirectory.path.hasPrefix(home.path),
            "The tests would use the app's own data"
        )
        FakeMuseum.install()
        images = MuseumImages(userAgent: "Muse tests")
        initKoin(imageCache: images)
        app = AppModel()
    }
}

/// Waits until it is true. The shared code works on its own threads and answers a moment later.
@MainActor
func eventually(_ isTrue: () async throws -> Bool) async -> Bool {
    let end = ContinuousClock.now + .seconds(10)
    while ContinuousClock.now < end {
        if await (try? isTrue()) == true { return true }
        try? await Task.sleep(for: .milliseconds(20))
    }
    return false
}

/// A moment in which something wrong would happen.
func aMoment() async { try? await Task.sleep(for: .milliseconds(400)) }

/// Reads a private property. The wrappers hide their ViewModel and tasks, and the tests look at them after the wrapper
/// is gone.
func hidden<Value>(_ name: String, of object: AnyObject?, as _: Value.Type) -> Value? {
    object.flatMap { Mirror(reflecting: $0).children.first { $0.label == name }?.value as? Value }
}
