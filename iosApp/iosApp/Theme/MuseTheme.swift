import SwiftUI

/// The one place to read design values from. Android has the same names.
enum MuseTheme {
    static let colors = Colors()
    static let typography = Typography()
    static let dimens = Dimens()
    static let shapes = Shapes()
}

extension View {
    /// Put this once on the root of the app and of every preview. It sets what a view gets
    /// when it asks for nothing: font, text color, tint, background, and light or dark.
    ///
    /// - Parameter colorScheme: the person's choice in Settings. `nil` follows the system.
    func museTheme(_ colorScheme: ColorScheme? = nil) -> some View {
        font(MuseTheme.typography.body)
            .foregroundStyle(MuseTheme.colors.textPrimary)
            .tint(MuseTheme.colors.textPrimary)
            .background(MuseTheme.colors.background.ignoresSafeArea())
            .preferredColorScheme(colorScheme)
    }
}

private struct MuseThemeSample: View {
    var body: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space16) {
            Text("Discover").font(MuseTheme.typography.titleLarge)
            Text("The Bedroom").font(MuseTheme.typography.titleArtwork)
            Text("Vincent van Gogh · 1889").foregroundStyle(MuseTheme.colors.textSecondary)
            Text("On device")
                .museEyebrow()
                .foregroundStyle(MuseTheme.colors.onAiContainer)
                .padding(MuseTheme.dimens.space24)
                .background(MuseTheme.colors.aiContainer, in: MuseTheme.shapes.card)
        }
        .padding(MuseTheme.dimens.screenMargin)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
    }
}

#Preview("Light") {
    MuseThemeSample().museTheme(.light)
}

#Preview("Dark") {
    MuseThemeSample().museTheme(.dark)
}
