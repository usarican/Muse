import SwiftUI

/// The heart on an artwork.
struct FavoriteButton: View {
    /// Title of the work, so that VoiceOver can tell the hearts of a grid apart.
    let title: String
    let isFavorite: Bool
    let onToggle: () -> Void

    var body: some View {
        Button(action: onToggle) {
            Image(systemName: isFavorite ? "heart.fill" : "heart")
                .foregroundStyle(isFavorite ? MuseTheme.colors.favoriteOnArt : MuseTheme.colors.onArt)
                .dynamicTypeSize(...DynamicTypeSize.xLarge) // the circle does not grow
                .frame(width: MuseTheme.dimens.iconGround, height: MuseTheme.dimens.iconGround)
                .museGlass(in: Circle(), overArt: true)
                .frame(width: MuseTheme.dimens.touchTarget, height: MuseTheme.dimens.touchTarget)
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Favorite, \(title)")
        .accessibilityAddTraits(isFavorite ? [.isToggle, .isSelected] : .isToggle)
    }
}

struct FavoriteButtonSample: View {
    var body: some View {
        HStack {
            FavoriteButton(title: "Nighthawks", isFavorite: true) {}
            FavoriteButton(title: "Nighthawks", isFavorite: false) {}
        }
        .background(MuseTheme.colors.textTertiary)
    }
}

#Preview("Light") { FavoriteButtonSample().previewSurface(.light) }
#Preview("Dark") { FavoriteButtonSample().previewSurface(.dark) }
#Preview("Large text") { FavoriteButtonSample().previewSurface().dynamicTypeSize(.accessibility3) }
