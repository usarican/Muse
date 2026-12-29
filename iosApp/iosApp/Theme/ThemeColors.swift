import SharedLogic
import SwiftUI

extension MuseTheme {
    /// `IosColors` as SwiftUI colors. What each one is for is written there.
    /// A color follows light and dark by itself, so views never check the color scheme.
    struct Colors {
        let background = Color(IosColors.shared.background)
        let textPrimary = Color(IosColors.shared.textPrimary)
        let textSecondary = Color(IosColors.shared.textSecondary)
        let aiText = Color(IosColors.shared.aiText)
        let aiFill = Color(IosColors.shared.aiFill)
        let onAi = Color(IosColors.shared.onAi)
        let aiContainer = Color(IosColors.shared.aiContainer)
        let onAiContainer = Color(IosColors.shared.onAiContainer)
        let textTertiary = Color(IosColors.shared.textTertiary)
        let hairline = Color(IosColors.shared.hairline)
        let fill = Color(IosColors.shared.fill)
        let favorite = Color(IosColors.shared.favorite)
        let favoriteOnArt = Color(IosColors.shared.favoriteOnArt)
        let onArt = Color(IosColors.shared.onArt)
        let aiTintBorder = Color(IosColors.shared.aiTintBorder)
        let glassBg = Color(IosColors.shared.glassBg)
        let glassBorder = Color(IosColors.shared.glassBorder)
        let glassOverArtBg = Color(IosColors.shared.glassOverArtBg)
    }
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
