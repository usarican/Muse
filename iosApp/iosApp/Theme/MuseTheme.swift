import SwiftUI

/// The root of the app and of every preview sits inside this, like `MuseTheme { }` in Compose.
///
/// Colors and fonts are not passed down through `@Environment`: they are the same everywhere,
/// and a SwiftUI color follows light and dark by itself.
private struct MuseTheme: ViewModifier {
    let colorScheme: ColorScheme?

    func body(content: Content) -> some View {
        content
            .font(.museBody)
            .foregroundStyle(Color.museText)
            .tint(Color.museText)
            .background(Color.museBackground.ignoresSafeArea())
            .preferredColorScheme(colorScheme)
    }
}

extension View {
    /// - Parameter colorScheme: the person's choice in Settings. `nil` follows the system.
    func museTheme(_ colorScheme: ColorScheme? = nil) -> some View {
        modifier(MuseTheme(colorScheme: colorScheme))
    }
}

private struct MuseThemeSample: View {
    var body: some View {
        VStack(alignment: .leading, spacing: MuseSpacing.space16) {
            Text("Discover").font(.museTitleLarge)
            Text("The Bedroom").font(.museTitleArtwork)
            Text("Vincent van Gogh · 1889").foregroundStyle(Color.museTextSecondary)
            Text("On device")
                .museEyebrow()
                .foregroundStyle(Color.museOnAIContainer)
                .padding(MuseSpacing.space24)
                .background(Color.museAIContainer, in: .rect(cornerRadius: MuseRadius.card))
        }
        .padding(MuseSpacing.screenMargin)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }
}

#Preview("Light") {
    MuseThemeSample().museTheme(.light)
}

#Preview("Dark") {
    MuseThemeSample().museTheme(.dark)
}
