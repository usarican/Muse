import CoreDesign
import SwiftUI

extension MuseTheme {
    /// Gaps and sizes in points. What each one is for is written in `core:design`.
    struct Dimens {
        let screenMargin: CGFloat = IosDimens.shared.screenMargin
        let touchTarget: CGFloat = IosDimens.shared.touchTarget

        let iconGround: CGFloat = IosDimens.shared.iconGround
        let chip: CGFloat = IosDimens.shared.chip
        let controlLarge: CGFloat = IosDimens.shared.controlLarge
        let illustration: CGFloat = IosDimens.shared.illustration
        let hairline: CGFloat = IosDimens.shared.hairline
        let caret: CGFloat = IosDimens.shared.caret
        let skeletonLine: CGFloat = IosDimens.shared.skeletonLine
        let segmentInset: CGFloat = IosDimens.shared.segmentInset

        let space4: CGFloat = Spacing.shared.space4
        let space8: CGFloat = Spacing.shared.space8
        let space12: CGFloat = Spacing.shared.space12
        let space16: CGFloat = Spacing.shared.space16
        let space20: CGFloat = Spacing.shared.space20
        let space24: CGFloat = Spacing.shared.space24
        let space32: CGFloat = Spacing.shared.space32
        let space48: CGFloat = Spacing.shared.space48
    }

    /// `IosRadius` as SwiftUI shapes. For a pill, use SwiftUI's `Capsule`.
    struct Shapes {
        let tile = RoundedRectangle(cornerRadius: IosRadius.shared.tile)
        let card = RoundedRectangle(cornerRadius: IosRadius.shared.card)
        let hero = RoundedRectangle(cornerRadius: IosRadius.shared.hero)
        let sheet = RoundedRectangle(cornerRadius: IosRadius.shared.sheet)
    }
}
