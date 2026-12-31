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
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    let id: Int64

    func body(content: Content) -> some View {
        content.modifier(FixedZoomEnd(id: id, reduceMotion: reduceMotion))
    }
}

/// Keeps the first `reduceMotion` for as long as the work is open. Changing the branch would build the screen again,
/// and its model and the Guide's answer would be lost.
struct FixedZoomEnd: ViewModifier {
    @Environment(\.artworkZoom) private var zoom
    @State private var reduceMotion: Bool
    private let id: Int64

    init(id: Int64, reduceMotion: Bool) {
        self.id = id
        _reduceMotion = State(initialValue: reduceMotion)
    }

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
