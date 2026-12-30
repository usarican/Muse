import Nuke
import NukeUI
import SwiftUI

extension EnvironmentValues {
    /// Goes up with every refresh of a list, so that its broken images are loaded again.
    @Entry var imageAttempt = 0
}

/// An image of the museum that fills its place. Decorative: say what it shows on the view around it.
///
/// If it cannot be loaded, a broken image takes its place. It is tried again with the list around it, or with a
/// button when `canRetry`: for an image that is not in a list.
struct ArtworkImage: View {
    @Environment(\.imageAttempt) private var attempt
    @State private var isBroken = false
    @State private var load = 0
    /// Nil for a work without a photo, which is not an error.
    let url: String?
    var canRetry = false

    var body: some View {
        MuseTheme.colors.fill
            .overlay {
                LazyImage(url: url.flatMap(URL.init(string:))) { state in
                    if let image = state.image {
                        image.resizable().scaledToFill()
                    } else if state.error != nil {
                        Color.clear.onAppear { isBroken = true }
                    }
                }
                .id(load)
            }
            .clipped()
            .accessibilityHidden(true)
            .overlay {
                if isBroken { broken }
            }
            .onChange(of: attempt) { if isBroken { retry() } }
    }

    private var broken: some View {
        VStack(spacing: MuseTheme.dimens.space8) {
            Image(systemName: "photo.badge.exclamationmark")
                .font(MuseTheme.typography.titleSection)
                .foregroundStyle(MuseTheme.colors.textSecondary)
                .accessibilityLabel("The image didn’t load")
            if canRetry {
                MuseButton(title: String(localized: "Try again"), style: .text, action: retry)
            }
        }
    }

    private func retry() {
        isBroken = false
        load += 1
    }
}

extension ImagePipeline {
    /// Call it once at launch. Images stay on disk, so works that were seen open offline too.
    static func useMuseumImages(userAgent: String) {
        let session = DataLoader.defaultConfiguration
        session.urlCache = nil // Nuke has its own cache
        session.httpAdditionalHeaders = ["AIC-User-Agent": userAgent]
        var configuration = Configuration.withDataCache(name: "artworks", sizeLimit: nil)
        configuration.dataLoader = DataLoader(configuration: session)
        shared = ImagePipeline(configuration: configuration)
    }
}
