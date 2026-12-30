import SwiftUI

/// A calm message above content that is still there, such as "Offline · showing saved works".
struct Banner: View {
    let title: String
    let systemImage: String

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space12) {
            Image(systemName: systemImage).accessibilityHidden(true)
            Text(title).museSubhead(.semibold)
        }
        .padding(.horizontal, MuseTheme.dimens.space16)
        .padding(.vertical, MuseTheme.dimens.space12)
        .frame(maxWidth: .infinity, minHeight: MuseTheme.dimens.touchTarget, alignment: .leading)
        .cardGround()
        .accessibilityElement(children: .combine)
    }
}

extension View {
    /// The quiet ground of banners and list footers. Content, so no glass.
    func cardGround() -> some View {
        background(MuseTheme.colors.fill, in: MuseTheme.shapes.card)
            .overlay(MuseTheme.shapes.card.stroke(MuseTheme.colors.hairline, lineWidth: MuseTheme.dimens.hairline))
    }
}

struct BannerSample: View {
    var body: some View {
        Banner(title: "Offline · showing saved works", systemImage: "wifi.slash")
        Banner(title: "Showing works saved 2 h ago", systemImage: "clock")
    }
}

#Preview("Light") { BannerSample().previewSurface(.light) }
#Preview("Dark") { BannerSample().previewSurface(.dark) }
#Preview("Large text") { BannerSample().previewSurface().dynamicTypeSize(.accessibility3) }
