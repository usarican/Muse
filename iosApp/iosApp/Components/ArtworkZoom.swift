import SwiftUI

/// Where a work can be opened. Today's pick can also be in the grid below it, and only the one that was tapped grows.
enum ZoomSource { case tile, todaysPick }

/// Lets the image of a work grow into its Detail screen, and shrink on the way back. One for each tab.
final class ArtworkZoom {
    fileprivate struct Place: Hashable {
        let work: Int64
        let source: ZoomSource
    }

    fileprivate let namespace: Namespace.ID
    fileprivate var source = ZoomSource.tile

    init(namespace: Namespace.ID) { self.namespace = namespace }

    /// The tap that opens a work calls this first.
    func opened(from source: ZoomSource) { self.source = source }
}

extension EnvironmentValues {
    /// Nil in previews, where nothing zooms.
    @Entry var artworkZoom: ArtworkZoom?
}

extension View {
    /// The zoom of the work `id` starts at this view.
    func zoomSource(_ source: ZoomSource, id: Int64, shape: RoundedRectangle) -> some View {
        modifier(ZoomStart(id: id, source: source, shape: shape))
    }

    /// The Detail screen of the work `id`. Without the zoom under Reduce Motion.
    func zoomDestination(id: Int64) -> some View { modifier(ZoomEnd(id: id)) }
}

private struct ZoomStart: ViewModifier {
    @Environment(\.artworkZoom) private var zoom
    let id: Int64
    let source: ZoomSource
    let shape: RoundedRectangle

    func body(content: Content) -> some View {
        if let zoom {
            content.matchedTransitionSource(id: ArtworkZoom.Place(work: id, source: source), in: zoom.namespace) {
                $0.clipShape(shape)
            }
        } else {
            content
        }
    }
}

private struct ZoomEnd: ViewModifier {
    @Environment(\.artworkZoom) private var zoom
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    let id: Int64

    func body(content: Content) -> some View {
        if let zoom, !reduceMotion {
            content.navigationTransition(
                .zoom(sourceID: ArtworkZoom.Place(work: id, source: zoom.source), in: zoom.namespace)
            )
        } else {
            content
        }
    }
}
