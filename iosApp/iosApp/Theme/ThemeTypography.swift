import SharedLogic
import SwiftUI

extension MuseTheme {
    /// `IosType` as SwiftUI fonts. Every font scales with Dynamic Type.
    struct Typography {
        // The system font stands in until T10 adds the Instrument Serif file.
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
}
