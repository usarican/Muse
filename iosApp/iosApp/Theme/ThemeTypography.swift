import CoreDesign
import SwiftUI

extension MuseTheme {
    /// `IosType` as SwiftUI fonts. Every font scales with Dynamic Type.
    struct Typography {
        let titleLarge = serif(IosType.shared.titleLarge, relativeTo: .largeTitle)
        let titleArtwork = serif(IosType.shared.titleArtwork, relativeTo: .title)
        let titleSection = serif(IosType.shared.titleSection, relativeTo: .title2)

        // SF Pro uses the system styles whose default sizes match the tokens: 16, 12 and 11.
        let body = Font.callout
        let caption = Font.caption
        let eyebrow = Font.caption2.weight(.semibold)
    }
}

private func serif(_ token: TypeToken, relativeTo style: Font.TextStyle) -> Font {
    .custom("InstrumentSerif-Regular", size: token.size, relativeTo: style)
}

extension View {
    /// The uppercase label above a title and on AI content.
    func museEyebrow() -> some View {
        font(MuseTheme.typography.eyebrow)
            .tracking(IosType.shared.eyebrow.tracking)
            .textCase(.uppercase)
    }

    /// Artist and date lines, row values, chip labels. No system style has 14 points.
    func museSubhead(_ weight: Font.Weight = .regular) -> some View {
        modifier(SubheadStyle(weight: weight))
    }

    /// Text of several lines, with the line height of the design: what the Guide says, descriptions.
    func museReading() -> some View {
        modifier(ReadingStyle())
    }
}

private struct SubheadStyle: ViewModifier {
    @ScaledMetric(relativeTo: .subheadline) private var size: CGFloat = IosType.shared.subhead.size
    let weight: Font.Weight

    func body(content: Content) -> some View {
        content.font(.system(size: size, weight: weight))
    }
}

private struct ReadingStyle: ViewModifier {
    /// `lineSpacing` comes on top of the line height that the font has by itself.
    @ScaledMetric(relativeTo: .callout) private var spacing: CGFloat =
        IosType.shared.body.lineHeight - UIFont.systemFont(ofSize: IosType.shared.body.size).lineHeight

    func body(content: Content) -> some View {
        content.font(MuseTheme.typography.body).lineSpacing(spacing)
    }
}
