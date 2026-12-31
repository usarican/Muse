import CoreDomain
import Foundation
import KotlinRuntime
import Nuke

/// The images on disk, for the shared code: Settings counts and clears them, and favorites keep theirs.
///
/// Nuke drops the images that were not used for the longest time when the disk cache is full.
final class MuseumImages: KotlinBase, CoreDomain.ImageCache {
    private let pipeline: ImagePipeline
    private let disk: DataCache?

    /// Every image in the app loads through this from now on.
    init(userAgent: String) {
        let session = DataLoader.defaultConfiguration
        session.urlCache = nil // Nuke has its own cache
        session.httpAdditionalHeaders = ["AIC-User-Agent": userAgent]
        disk = try? DataCache(name: "artworks")
        var configuration = ImagePipeline.Configuration(dataLoader: DataLoader(configuration: session))
        configuration.dataCache = disk
        pipeline = ImagePipeline(configuration: configuration)
        ImagePipeline.shared = pipeline
        super.init()
    }

    func size(keep: Set<String>) async throws -> Int64 {
        guard let disk else { return 0 }
        return files(but: keep, in: disk).reduce(0) { $0 + Int64($1.size) }
    }

    func clear(keep: Set<String>) async throws {
        guard let disk else { return }
        files(but: keep, in: disk).forEach { try? FileManager.default.removeItem(at: $0.url) }
        pipeline.cache.removeAll(caches: [.memory])
    }

    func save(urls: Set<String>) async throws {
        for url in urls {
            try Task.checkCancellation()
            if let file = file(of: url), FileManager.default.fileExists(atPath: file.path) {
                markAsUsed(file)
            } else if let url = URL(string: url) {
                // What does not load is tried again at the next start.
                _ = try? await pipeline.data(for: ImageRequest(url: url))
            }
        }
    }

    private func files(but keep: Set<String>, in disk: DataCache) -> [(url: URL, size: Int)] {
        disk.flush() // new images wait a moment before they are written
        let kept = Set(keep.compactMap { file(of: $0)?.lastPathComponent })
        let files = try? FileManager.default.contentsOfDirectory(
            at: disk.path,
            includingPropertiesForKeys: [.totalFileAllocatedSizeKey],
            options: .skipsHiddenFiles
        )
        return (files ?? []).filter { !kept.contains($0.lastPathComponent) }.map { file in
            (file, (try? file.resourceValues(forKeys: [.totalFileAllocatedSizeKey]))?.totalFileAllocatedSize ?? 0)
        }
    }

    private func file(of url: String) -> URL? {
        guard let disk, let url = URL(string: url) else { return nil }
        return disk.url(for: pipeline.cache.makeDataCacheKey(for: ImageRequest(url: url)))
    }

    private func markAsUsed(_ file: URL) {
        var file = file
        var values = URLResourceValues()
        values.contentAccessDate = .now
        try? file.setResourceValues(values)
    }
}
