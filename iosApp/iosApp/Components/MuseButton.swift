import SwiftUI

enum MuseButtonStyle {
    /// The main action of a screen.
    case filled
    /// An action in a card or a list, such as Retry.
    case glass
    /// The second choice below another button.
    case text
    /// Amber: only for what the on-device AI does.
    case guide
}

/// A button with one short label. `large` is for the one main action of a screen.
struct MuseButton: View {
    let title: String
    var systemImage: String?
    var style: MuseButtonStyle = .filled
    var large = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: MuseTheme.dimens.space8) {
                if let systemImage {
                    Image(systemName: systemImage).accessibilityHidden(true)
                }
                Text(title)
            }
        }
        .buttonStyle(MuseButtonLook(style: style, large: large))
    }
}

private struct MuseButtonLook: ButtonStyle {
    @Environment(\.isEnabled) private var isEnabled
    let style: MuseButtonStyle
    let large: Bool

    func makeBody(configuration: Configuration) -> some View {
        let dimens = MuseTheme.dimens
        let label = configuration.label
            .font(MuseTheme.typography.body.weight(.semibold))
            .multilineTextAlignment(.center)
            .padding(.horizontal, dimens.space20)
            .padding(.vertical, dimens.space8)
            .frame(minHeight: large ? dimens.controlLarge : dimens.touchTarget)
        ground(label)
            .contentShape(Capsule())
            .opacity(!isEnabled ? 0.4 : configuration.isPressed ? 0.7 : 1)
    }

    @ViewBuilder
    private func ground(_ label: some View) -> some View {
        let colors = MuseTheme.colors
        switch style {
        case .filled:
            label.foregroundStyle(colors.background).background(colors.textPrimary, in: Capsule())
        case .glass:
            label.foregroundStyle(colors.textPrimary).museGlass(in: Capsule())
        case .text:
            label.foregroundStyle(colors.textSecondary)
        case .guide:
            label.foregroundStyle(colors.onAi).background(colors.aiFill, in: Capsule())
        }
    }
}

struct MuseButtonSample: View {
    var body: some View {
        MuseButton(title: "Try again", systemImage: "arrow.clockwise", large: true) {}
        MuseButton(title: "Retry", style: .glass) {}
        MuseButton(title: "Search by keywords instead", style: .text) {}
        MuseButton(title: "Guide", systemImage: "sparkles", style: .guide) {}
        MuseButton(title: "Not available") {}.disabled(true)
    }
}

#Preview("Light") { MuseButtonSample().previewSurface(.light) }
#Preview("Dark") { MuseButtonSample().previewSurface(.dark) }
#Preview("Large text") { MuseButtonSample().previewSurface().dynamicTypeSize(.accessibility3) }
