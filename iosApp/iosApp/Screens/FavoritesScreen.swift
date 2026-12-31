import SwiftUI

struct FavoritesScreen: View {
    let model: FavoritesModel

    var body: some View {
        FavoritesContent(state: model.state, send: model.send)
    }
}

private struct FavoritesContent: View {
    let state: FavoritesScreenState
    let send: (FavoritesAction) -> Void
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        TabScreen(title: String(localized: "Favorites")) {
            if state.works?.isEmpty == false { sortMenu }
        } content: {
            if let failure = state.failure {
                EmptyState(title: String(localized: "Your favorites didn’t load"), message: failure.message) {
                    MuseButton(title: String(localized: "Try again"), systemImage: "arrow.clockwise", large: true) {
                        send(.retry)
                    }
                }
            } else if let works = state.works {
                if works.isEmpty { empty } else { grid(works) }
            } else {
                WorkGrid { ForEach(0..<4, id: \.self) { _ in ArtworkTileSkeleton() } }
            }
        }
    }

    private func grid(_ works: [Artwork]) -> some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space20) {
            Label("Saved works open without a connection", systemImage: "checkmark.icloud")
                .museSubhead()
                .foregroundStyle(MuseTheme.colors.textSecondary)
            WorkGrid {
                ForEach(works) { work in
                    ArtworkTile(
                        id: work.id,
                        title: work.title,
                        byline: work.byline,
                        imageUrl: work.gridImageUrl,
                        isFavorite: true,
                        onToggleFavorite: { send(.remove(work.id)) }
                    ) { send(.open(work.id)) }
                }
            }
            .animation(reduceMotion ? nil : .default, value: works.map(\.id))
        }
    }

    private var empty: some View {
        EmptyState(
            title: String(localized: "Start your own gallery"),
            message: String(
                localized: "Tap the heart on any work to keep it here. Saved works open even without a connection."
            ),
            systemImage: "heart"
        ) {
            MuseButton(title: String(localized: "Browse Discover"), systemImage: "square.grid.2x2", large: true) {
                send(.browseDiscover)
            }
        }
    }

    private var sortMenu: some View {
        ChoiceMenu(
            title: String(localized: "Sort by"),
            choices: FavoriteOrder.allCases,
            selected: state.order,
            name: \.name
        ) { send(.sort($0)) }
            .padding(.horizontal, MuseTheme.dimens.space16)
            .frame(minHeight: MuseTheme.dimens.touchTarget)
            .museGlass(in: Capsule())
    }
}

private extension FavoriteOrder {
    var name: String {
        switch self {
        case .recent: String(localized: "Recently saved")
        case .artist: String(localized: "Artist")
        case .date: String(localized: "Date")
        }
    }
}

private struct FavoritesSample: View {
    var works = (1...4).map { Artwork(id: $0, title: "The Bedroom", byline: "Vincent van Gogh · 1889") }

    var body: some View {
        NavigationStack { FavoritesContent(state: FavoritesScreenState(works: works)) { _ in }.museTheme() }
    }
}

#Preview("Light") { FavoritesSample().preferredColorScheme(.light) }
#Preview("Dark") { FavoritesSample().preferredColorScheme(.dark) }
#Preview("Large text") { FavoritesSample().dynamicTypeSize(.accessibility3) }
#Preview("Empty") { FavoritesSample(works: []) }
