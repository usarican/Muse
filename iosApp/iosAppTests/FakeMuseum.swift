import Foundation
import os
import UIKit

/// The museum's servers, without a network. Every request of the app ends here, also those of Ktor.
final class FakeMuseum: URLProtocol {
    static let works: ClosedRange<Int64> = 1...6
    static let imageHost = "https://images.test"

    /// The paths asked for, oldest first.
    static var requests: [String] { log.withLock { $0 } }

    private static let log = OSAllocatedUnfairLock(initialState: [String]())

    static func install() {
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
        let pagination = ["total": works.count, "limit": 20, "offset": 0, "total_pages": 1, "current_page": 1]
        return json(["pagination": pagination, "data": works.map(work), "config": config])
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
