import SwiftUI

extension View {
    /// Puts a preview on the screen background, with the screen margins.
    func previewSurface(_ colorScheme: ColorScheme? = nil) -> some View {
        ScrollView {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space16) { self }
                .padding(MuseTheme.dimens.screenMargin)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
        .museTheme(colorScheme)
    }
}
