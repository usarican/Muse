import SwiftUI

extension View {
    /// The system's glass, for controls and never for content. Before iOS 26, or built with an Xcode that
    /// does not know glass, it is a plain ground with a thin edge.
    ///
    /// - Parameter overArt: it floats on an artwork, so it stays dark in both themes.
    @ViewBuilder
    func museGlass(in shape: some Shape, overArt: Bool = false) -> some View {
        #if compiler(>=6.2)
        if #available(iOS 26, *) {
            glassEffect(.regular.tint(overArt ? MuseTheme.colors.glassOverArtBg : nil).interactive(), in: shape)
        } else {
            plainGlass(in: shape, overArt: overArt)
        }
        #else
        plainGlass(in: shape, overArt: overArt)
        #endif
    }

    private func plainGlass(in shape: some Shape, overArt: Bool) -> some View {
        modifier(PlainGlass(shape: shape, overArt: overArt))
    }
}

private struct PlainGlass<Ground: Shape>: ViewModifier {
    @Environment(\.colorScheme) private var colorScheme
    let shape: Ground
    let overArt: Bool

    func body(content: Content) -> some View {
        content
            .background {
                // The color lies on the material. Over art both stay dark, also in light mode.
                shape.fill(.ultraThinMaterial)
                    .overlay(shape.fill(overArt ? MuseTheme.colors.glassOverArtBg : MuseTheme.colors.glassBg))
                    .environment(\.colorScheme, overArt ? .dark : colorScheme)
            }
            .overlay(shape.stroke(MuseTheme.colors.glassBorder, lineWidth: MuseTheme.dimens.hairline))
    }
}
