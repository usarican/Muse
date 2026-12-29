import SharedLogic
import SwiftUI

/// Every font scales with Dynamic Type.
extension Font {
    // The system font stands in until T10 adds the Instrument Serif file.
    static let museTitleLarge = serif(IosType.shared.titleLarge, relativeTo: .largeTitle)
    static let museTitleArtwork = serif(IosType.shared.titleArtwork, relativeTo: .title)
    static let museTitleSection = serif(IosType.shared.titleSection, relativeTo: .title2)

    // SF Pro uses the system styles whose default sizes match the tokens: 16, 12 and 11.
    static let museBody = Font.callout
    static let museCaption = Font.caption
    static let museEyebrow = Font.caption2.weight(.semibold)

    private static func serif(_ token: TypeToken, relativeTo style: Font.TextStyle) -> Font {
        .custom("InstrumentSerif-Regular", size: token.size, relativeTo: style)
    }
}

extension View {
    /// The uppercase label above a title and on AI content.
    func museEyebrow() -> some View {
        font(.museEyebrow)
            .tracking(IosType.shared.eyebrow.tracking)
            .textCase(.uppercase)
    }
}
