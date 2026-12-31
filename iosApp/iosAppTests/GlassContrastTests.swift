@testable import Muse
import SwiftUI
import Testing
import UIKit

extension WrapperTests {
    /// Design rule 4 where `ContrastTest` cannot look: a material mixes its color with what is behind it, so the
    /// ground is drawn and measured. Behind it is the worst artwork, all white or all black.
    @MainActor
    struct GlassContrastTests {
        @Test(arguments: [UIUserInterfaceStyle.light, .dark])
        func textIsReadableOnGlassOverArt(theme: UIUserInterfaceStyle) async throws {
            for art in [Color.white, .black] {
                let ground = try await ground(of: true, on: art, theme)
                let text = contrast(luminance(UIColor(MuseTheme.colors.onArt), theme), ground)
                #expect(text >= 4.5, "text is \(text):1 on glass over \(art)")
                // An icon needs less than text: 3:1.
                let heart = contrast(luminance(UIColor(MuseTheme.colors.favoriteOnArt), theme), ground)
                #expect(heart >= 3, "the heart is \(heart):1 on glass over \(art)")
            }
        }

        /// Messages and the sort menu float above the works.
        @Test(arguments: [UIUserInterfaceStyle.light, .dark])
        func textIsReadableOnGlass(theme: UIUserInterfaceStyle) async throws {
            for art in [Color.white, .black] {
                let ratio = try await contrast(
                    luminance(UIColor(MuseTheme.colors.textPrimary), theme),
                    ground(of: false, on: art, theme)
                )
                #expect(ratio >= 4.5, "text is \(ratio):1 on glass over \(art)")
            }
        }

        /// The luminance in the middle of an empty piece of glass.
        private func ground(of overArt: Bool, on art: Color, _ theme: UIUserInterfaceStyle) async throws -> Double {
            let scene = try #require(UIApplication.shared.connectedScenes.first as? UIWindowScene)
            let window = UIWindow(windowScene: scene)
            window.overrideUserInterfaceStyle = theme
            window.rootViewController = UIHostingController(
                rootView: ZStack {
                    art.ignoresSafeArea()
                    Color.clear.frame(width: 200, height: 200).museGlass(in: Rectangle(), overArt: overArt)
                }
            )
            window.isHidden = false
            defer { window.isHidden = true }
            await aMoment()
            let middle = CGPoint(x: window.bounds.midX, y: window.bounds.midY)
            let format = UIGraphicsImageRendererFormat()
            format.scale = 1
            let image = UIGraphicsImageRenderer(size: CGSize(width: 1, height: 1), format: format).image { _ in
                window.drawHierarchy(
                    in: window.bounds.offsetBy(dx: -middle.x, dy: -middle.y),
                    afterScreenUpdates: true
                )
            }
            var pixel = [UInt8](repeating: 0, count: 4)
            let context = try #require(CGContext(
                data: &pixel,
                width: 1,
                height: 1,
                bitsPerComponent: 8,
                bytesPerRow: 4,
                space: CGColorSpace(name: CGColorSpace.sRGB)!,
                bitmapInfo: CGImageAlphaInfo.premultipliedLast.rawValue
            ))
            try context.draw(#require(image.cgImage), in: CGRect(x: 0, y: 0, width: 1, height: 1))
            return luminance(pixel.prefix(3).map { Double($0) / 255 })
        }

        private func luminance(_ color: UIColor, _ theme: UIUserInterfaceStyle) -> Double {
            var red: CGFloat = 0, green: CGFloat = 0, blue: CGFloat = 0
            color.resolvedColor(with: UITraitCollection(userInterfaceStyle: theme))
                .getRed(&red, green: &green, blue: &blue, alpha: nil)
            return luminance([red, green, blue])
        }

        private func luminance(_ rgb: [Double]) -> Double {
            let linear = rgb.map { $0 <= 0.04045 ? $0 / 12.92 : pow(($0 + 0.055) / 1.055, 2.4) }
            return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2]
        }

        private func contrast(_ first: Double, _ second: Double) -> Double {
            (max(first, second) + 0.05) / (min(first, second) + 0.05)
        }
    }
}
