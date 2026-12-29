import CoreGraphics
import SharedLogic

/// Sizes from `core:design` in points, so that views do not import `SharedLogic`.
enum MuseSpacing {
    static let screenMargin: CGFloat = IosDimens.shared.screenMargin
    static let touchTarget: CGFloat = IosDimens.shared.touchTarget

    static let space4: CGFloat = Spacing.shared.space4
    static let space8: CGFloat = Spacing.shared.space8
    static let space12: CGFloat = Spacing.shared.space12
    static let space16: CGFloat = Spacing.shared.space16
    static let space20: CGFloat = Spacing.shared.space20
    static let space24: CGFloat = Spacing.shared.space24
    static let space32: CGFloat = Spacing.shared.space32
    static let space48: CGFloat = Spacing.shared.space48
}

/// `IosRadius.pill` is missing on purpose: SwiftUI has `Capsule`.
enum MuseRadius {
    static let tile: CGFloat = IosRadius.shared.tile
    static let card: CGFloat = IosRadius.shared.card
    static let hero: CGFloat = IosRadius.shared.hero
    static let sheet: CGFloat = IosRadius.shared.sheet
}
