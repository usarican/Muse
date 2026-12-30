import SwiftUI

/// Fills a screen that has nothing to show: an error, no results, no favorites yet.
/// An error always gets a retry button in `actions`.
struct EmptyState<Actions: View>: View {
    let title: String
    let message: String
    var systemImage = "photo.artframe"
    @ViewBuilder let actions: Actions

    var body: some View {
        VStack(spacing: MuseTheme.dimens.space12) {
            Image(systemName: systemImage)
                .resizable()
                .scaledToFit()
                .fontWeight(.ultraLight)
                .frame(width: MuseTheme.dimens.illustration, height: MuseTheme.dimens.illustration)
                .foregroundStyle(MuseTheme.colors.textTertiary)
                .accessibilityHidden(true)
            Text(title)
                .font(MuseTheme.typography.titleSection)
                .padding(.top, MuseTheme.dimens.space16)
                .accessibilityAddTraits(.isHeader)
            Text(message)
                .museReading()
                .foregroundStyle(MuseTheme.colors.textSecondary)
                .padding(.bottom, MuseTheme.dimens.space12)
            actions
        }
        .multilineTextAlignment(.center)
        .padding(.horizontal, MuseTheme.dimens.space24)
        .padding(.vertical, MuseTheme.dimens.space48)
        .frame(maxWidth: .infinity)
    }
}

struct EmptyStateSample: View {
    var body: some View {
        EmptyState(
            title: "Nothing on the walls yet",
            message: "You’re offline. Connect once to fill the gallery; after that, saved works open anywhere."
        ) {
            MuseButton(title: "Try again", systemImage: "arrow.clockwise", large: true) {}
        }
    }
}

#Preview("Light") { EmptyStateSample().previewSurface(.light) }
#Preview("Dark") { EmptyStateSample().previewSurface(.dark) }
#Preview("Large text") { EmptyStateSample().previewSurface().dynamicTypeSize(.accessibility3) }
