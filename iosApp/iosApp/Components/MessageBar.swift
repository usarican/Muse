import SwiftUI

/// A short message that floats above the screen, such as "Removed Nighthawks · Undo".
struct MessageBar: View {
    let text: String
    var actionTitle: String?
    let onAction: () -> Void

    var body: some View {
        HStack(spacing: MuseTheme.dimens.space12) {
            Text(text).museSubhead().frame(maxWidth: .infinity, alignment: .leading)
            if let actionTitle {
                Button(actionTitle, action: onAction)
                    .museSubhead(.semibold)
                    .frame(minWidth: MuseTheme.dimens.touchTarget, minHeight: MuseTheme.dimens.touchTarget)
            }
        }
        .padding(.horizontal, MuseTheme.dimens.space20)
        .padding(.vertical, MuseTheme.dimens.space4)
        .frame(minHeight: MuseTheme.dimens.controlLarge)
        .museGlass(in: MuseTheme.shapes.card)
        .onAppear { AccessibilityNotification.Announcement(text).post() }
    }
}

struct MessageBarSample: View {
    var body: some View {
        MessageBar(text: "Removed Nighthawks", actionTitle: "Undo") {}
        MessageBar(text: "Cache cleared") {}
    }
}

#Preview("Light") { MessageBarSample().previewSurface(.light) }
#Preview("Dark") { MessageBarSample().previewSurface(.dark) }
#Preview("Large text") { MessageBarSample().previewSurface().dynamicTypeSize(.accessibility3) }
