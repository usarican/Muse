import Nuke
import NukeUI
import SwiftUI

extension EnvironmentValues {
    /// Goes up with every refresh of a list, so that its broken images are loaded again.
    @Entry var imageAttempt = 0
}

/// An image of the museum that fills its place. Decorative: say what it shows on the view around it.
///
/// If it cannot be loaded, a broken image takes its place. It is tried again with the list around it, and with a
/// button when `canRetry`: not every list can be refreshed.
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
                        image.resizable().scaledToFill().accessibilityHidden(true)
                    } else if url != nil, state.error != nil { // Nuke reports a missing URL as an error too
                        broken
                            .onAppear { isBroken = true }
                            .onDisappear { isBroken = false }
                    }
                }
                .id(load)
            }
            .clipped()
            .onChange(of: attempt) { if isBroken { load += 1 } }
    }

    private var broken: some View {
        VStack(spacing: MuseTheme.dimens.space8) {
            Image(systemName: "photo.badge.exclamationmark")
                .font(MuseTheme.typography.titleSection)
                .foregroundStyle(MuseTheme.colors.textSecondary)
                .accessibilityLabel("The image didn’t load")
            if canRetry {
                MuseButton(title: String(localized: "Try again"), style: .text) { load += 1 }
            }
        }
    }
}
