import SwiftUI

/// One work in a grid. The heart shows only when `onToggleFavorite` is set.
struct ArtworkTile: View {
    let title: String
    /// Artist and date, such as "Edward Hopper · 1942". Nil when both are unknown.
    var byline: String?
    var imageUrl: String?
    var isFavorite = false
    var onToggleFavorite: (() -> Void)?
    let onOpen: () -> Void

    var body: some View {
        Button(action: onOpen) {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space8) {
                ArtworkImage(url: imageUrl)
                    .aspectRatio(1, contentMode: .fit)
                    .clipShape(MuseTheme.shapes.tile)
                VStack(alignment: .leading, spacing: 0) {
                    Text(title).museSubhead(.semibold)
                    if let byline {
                        Text(byline)
                            .font(MuseTheme.typography.caption)
                            .foregroundStyle(MuseTheme.colors.textSecondary)
                    }
                }
                .lineLimit(1)
                .padding(.horizontal, MuseTheme.dimens.space4)
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .overlay(alignment: .topTrailing) {
            if let onToggleFavorite {
                FavoriteButton(title: title, isFavorite: isFavorite, onToggle: onToggleFavorite)
            }
        }
    }
}

/// An image of the museum that fills its place. Decorative: say what it shows on the view around it.
struct ArtworkImage: View {
    let url: String?

    var body: some View {
        MuseTheme.colors.fill
            .overlay {
                AsyncImage(url: url.flatMap(URL.init(string:))) { image in
                    image.resizable().scaledToFill()
                } placeholder: {
                    Color.clear
                }
            }
            .clipped()
            .accessibilityHidden(true)
    }
}

/// Stands in for an `ArtworkTile` while the first page loads. VoiceOver skips it.
struct ArtworkTileSkeleton: View {
    var body: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space8) {
            MuseTheme.shapes.tile.fill(MuseTheme.colors.fill).aspectRatio(1, contentMode: .fit)
            Capsule().fill(MuseTheme.colors.fill).frame(height: MuseTheme.dimens.skeletonLine)
            Capsule().fill(MuseTheme.colors.fill).frame(height: MuseTheme.dimens.skeletonLine)
                .padding(.trailing, MuseTheme.dimens.space48)
        }
        .shimmering()
        .accessibilityHidden(true)
    }
}

extension View {
    /// Fades in and out while something loads, and stands still under Reduce Motion.
    func shimmering() -> some View { modifier(Shimmer()) }
}

private struct Shimmer: ViewModifier {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    func body(content: Content) -> some View {
        if reduceMotion {
            content
        } else {
            content.phaseAnimator([1, 0.5]) { view, opacity in
                view.opacity(opacity)
            } animation: { _ in .easeInOut(duration: 0.9) }
        }
    }
}

struct ArtworkTileSample: View {
    var body: some View {
        HStack(alignment: .top, spacing: MuseTheme.dimens.space12) {
            ArtworkTile(title: "Nighthawks", byline: "Edward Hopper · 1942") {}
            ArtworkTile(
                title: "Paris Street; Rainy Day",
                byline: "Gustave Caillebotte · 1877",
                isFavorite: true,
                onToggleFavorite: {}
            ) {}
        }
        HStack(spacing: MuseTheme.dimens.space12) {
            ArtworkTileSkeleton()
            ArtworkTileSkeleton()
        }
    }
}

#Preview("Light") { ArtworkTileSample().previewSurface(.light) }
#Preview("Dark") { ArtworkTileSample().previewSurface(.dark) }
#Preview("Large text") { ArtworkTileSample().previewSurface().dynamicTypeSize(.accessibility3) }
