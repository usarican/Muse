#if DEBUG
import Foundation
import os
import UIKit

/// The museum's servers, without a network. Every request of the app ends here, also those of Ktor.
///
/// Part of the app in debug builds, because the UI tests start the app in its own process and cannot reach into it.
final class FakeMuseum: URLProtocol {
    static let works: ClosedRange<Int64> = 1...6
    static let imageHost = "https://images.test"

    /// The paths asked for, oldest first.
    static var requests: [String] { log.withLock { $0 } }

    private static let log = OSAllocatedUnfairLock(initialState: [String]())

    /// Call it before anything else. The app then also has an empty home, so that the tests neither see nor change the
    /// data it has in this simulator.
    static func install() {
        let home = FileManager.default.temporaryDirectory.appending(path: "tests-\(UUID().uuidString)")
        // The preferences stay the old ones. Muse keeps nothing there, but iOS does: without them it does not let the
        // UI tests see the screen.
        let library = home.appending(path: "Library")
        do {
            try FileManager.default.createDirectory(at: library, withIntermediateDirectories: true)
            try FileManager.default.createSymbolicLink(
                at: library.appending(path: "Preferences"),
                withDestinationURL: URL.libraryDirectory.appending(path: "Preferences")
            )
        } catch { fatalError("No home for the tests: \(error)") }
        setenv("CFFIXED_USER_HOME", home.path, 1)
        precondition(
            URL.applicationSupportDirectory.path.hasPrefix(home.path),
            "The tests would use the app's own data"
        )
        // Ktor and Nuke make their sessions from the default configuration, and ask nobody which one to use.
        guard
            let original = class_getClassMethod(
                URLSessionConfiguration.self,
                #selector(getter: URLSessionConfiguration.default)
            ),
            let faked = class_getClassMethod(
                URLSessionConfiguration.self,
                #selector(getter: URLSessionConfiguration.withFakeMuseum)
            )
        else { fatalError("URLSessionConfiguration has changed") }
        method_exchangeImplementations(original, faked)
    }

    static func imageUrl(_ name: String) -> String { "\(imageHost)/\(name)/full/400,/0/default.jpg" }

    override static func canInit(with _: URLRequest) -> Bool { true }
    override static func canonicalRequest(for request: URLRequest) -> URLRequest { request }
    override func stopLoading() {}

    override func startLoading() {
        guard let url = request.url else { return }
        Self.log.withLock { $0.append(url.path) }
        let body = Self.answer(to: url)
        let response = HTTPURLResponse(
            url: url,
            statusCode: body == nil ? 404 : 200,
            httpVersion: nil,
            headerFields: [
                "Content-Type": url.absoluteString.hasPrefix(Self.imageHost) ? "image/png" : "application/json",
            ]
        )
        guard let response else { return }
        client?.urlProtocol(self, didReceive: response, cacheStoragePolicy: .notAllowed)
        client?.urlProtocol(self, didLoad: body ?? Data())
        client?.urlProtocolDidFinishLoading(self)
    }

    private static func answer(to url: URL) -> Data? {
        if url.absoluteString.hasPrefix(imageHost) { return url.path.contains("missing") ? nil : image }
        let config = ["iiif_url": imageHost]
        if let id = Int64(url.lastPathComponent) {
            return works.contains(id) ? json(["data": work(id), "config": config]) : nil
        }
        let parameters = URLComponents(url: url, resolvingAgainstBaseURL: false)?.queryItems
        // Ktor writes a space as a plus.
        let query = parameters?.first { $0.name == "q" }?.value?.replacing("+", with: " ")
        let found = works.map(work).filter { work in
            query.map { (work["title"] as? String ?? "").localizedCaseInsensitiveContains($0) } ?? true
        }
        let pagination = ["total": found.count, "limit": 20, "offset": 0, "total_pages": 1, "current_page": 1]
        return json(["pagination": pagination, "data": found, "config": config])
    }

    private static func work(_ id: Int64) -> [String: Any] {
        [
            "id": id,
            "title": "Work \(id)",
            "artist_title": "Artist \(id)",
            "image_id": "image-\(id)",
            "is_public_domain": true,
        ]
    }

    private static func json(_ value: [String: Any]) -> Data? { try? JSONSerialization.data(withJSONObject: value) }

    private static let image = UIGraphicsImageRenderer(size: CGSize(width: 40, height: 40)).pngData { context in
        UIColor.red.setFill()
        context.fill(CGRect(x: 0, y: 0, width: 40, height: 40))
        UIColor.blue.setFill()
        context.fill(CGRect(x: 0, y: 0, width: 20, height: 40))
    }
}

private extension URLSessionConfiguration {
    /// After the exchange, `withFakeMuseum` is the original.
    @objc class var withFakeMuseum: URLSessionConfiguration {
        let configuration = withFakeMuseum
        configuration.protocolClasses = [FakeMuseum.self]
        return configuration
    }
}
#endif
