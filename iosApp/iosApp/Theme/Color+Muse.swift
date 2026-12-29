import SharedLogic
import SwiftUI

/// The tokens in `core:design` as SwiftUI colors. Each one follows light and dark by itself,
/// so views never check the color scheme.
extension Color {
    static let museBackground = Color(IosColors.shared.background)
    static let museText = Color(IosColors.shared.textPrimary)
    static let museTextSecondary = Color(IosColors.shared.textSecondary)
    static let museTextTertiary = Color(IosColors.shared.textTertiary)
    static let museHairline = Color(IosColors.shared.hairline)
    static let museFill = Color(IosColors.shared.fill)

    static let museFavorite = Color(IosColors.shared.favorite)
    static let museFavoriteOnArt = Color(IosColors.shared.favoriteOnArt)
    static let museOnArt = Color(IosColors.shared.onArt)

    // AI only.
    static let museAIText = Color(IosColors.shared.aiText)
    static let museAIFill = Color(IosColors.shared.aiFill)
    static let museOnAI = Color(IosColors.shared.onAi)
    static let museAIContainer = Color(IosColors.shared.aiContainer)
    static let museOnAIContainer = Color(IosColors.shared.onAiContainer)
    static let museAITintBorder = Color(IosColors.shared.aiTintBorder)
}

private extension Color {
    init(_ token: ColorToken) {
        let light = UIColor(argb: token.light)
        let dark = UIColor(argb: token.dark)
        self.init(uiColor: UIColor { $0.userInterfaceStyle == .dark ? dark : light })
    }
}

private extension UIColor {
    /// 0xAARRGGBB, as in `ColorToken`.
    convenience init(argb: Int64) {
        func channel(_ shift: Int64) -> CGFloat { CGFloat((argb >> shift) & 0xFF) / 255 }
        self.init(red: channel(16), green: channel(8), blue: channel(0), alpha: channel(24))
    }
}
