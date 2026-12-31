@testable import Muse
import SwiftUI
import Testing

extension WrapperTests {
    @MainActor
    struct MuseumImagesTests {
        let images = TestApp.shared.images
        let kept = FakeMuseum.imageUrl("kept")
        let other = FakeMuseum.imageUrl("other")

        @Test func countsAndClearsAllButTheImagesToKeep() async throws {
            try await images.clear(keep: [])
            #expect(try await images.size(keep: []) == 0)

            try await images.save(urls: [kept, other])
            let (all, withoutKept) = try await (images.size(keep: []), images.size(keep: [kept]))
            #expect(withoutKept > 0)
            #expect(all > withoutKept)

            try await images.clear(keep: [kept])
            #expect(try await images.size(keep: [kept]) == 0)
            #expect(try await images.size(keep: []) == all - withoutKept)
        }

        @Test func loadsOnlyWhatIsMissing() async throws {
            try await images.clear(keep: [])
            try await images.save(urls: [kept])
            let before = FakeMuseum.requests.count

            try await images.save(urls: [kept, other])
            let asked = FakeMuseum.requests.dropFirst(before)
            #expect(asked.filter { $0.contains("other") }.count == 1)
            #expect(!asked.contains { $0.contains("kept") })
        }

        @Test func anImageThatDoesNotLoadStopsNothing() async throws {
            try await images.clear(keep: [])
            try await images.save(urls: [FakeMuseum.imageUrl("missing"), kept])

            #expect(try await images.size(keep: []) > 0)
        }
    }

    /// Looks at the picture: a tile with nothing on it has one color.
    @MainActor
    struct ArtworkImageTests {
        @Test func aWorkWithoutAPhotoIsAnEmptyTile() async throws {
            let tile = try Tile(url: nil)
            await aMoment()
            #expect(tile.colorCount == 1)
        }

        @Test func anImageThatDoesNotLoadIsShownAsBroken() async throws {
            let tile = try Tile(url: FakeMuseum.imageUrl("missing"))
            #expect(await eventually { tile.colorCount > 1 })
        }
    }
}

/// An `ArtworkImage` on the screen.
@MainActor
private final class Tile {
    private let window: UIWindow

    init(url: String?) throws {
        let scene = try #require(UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first)
        window = UIWindow(windowScene: scene)
        window.frame = CGRect(x: 0, y: 100, width: 100, height: 100)
        let host = UIHostingController(rootView: ArtworkImage(url: url))
        host.safeAreaRegions = []
        window.rootViewController = host
        window.isHidden = false
    }

    deinit { MainActor.assumeIsolated { window.isHidden = true } }

    var colorCount: Int {
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        let picture = UIGraphicsImageRenderer(size: window.bounds.size, format: format).image { _ in
            window.drawHierarchy(in: window.bounds, afterScreenUpdates: true)
        }
        guard let image = picture.cgImage, let data = image.dataProvider?.data as Data? else { return 0 }
        var colors = Set<[UInt8]>()
        for y in 0 ..< image.height {
            for x in 0 ..< image.width {
                let start = y * image.bytesPerRow + x * image.bitsPerPixel / 8
                colors.insert(Array(data[start ..< start + 4]))
            }
        }
        return colors.count
    }
}
