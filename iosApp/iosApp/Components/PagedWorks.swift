import SwiftUI

/// The two columns of works that Discover, Search and Favorites have. One column for the largest text sizes.
struct WorkGrid<Tiles: View>: View {
    @Environment(\.dynamicTypeSize) private var textSize
    @ViewBuilder let tiles: Tiles

    var body: some View {
        let gap = MuseTheme.dimens.space12
        LazyVGrid(
            columns: Array(
                repeating: GridItem(.flexible(), spacing: gap, alignment: .top),
                count: textSize.isAccessibilitySize ? 1 : 2
            ),
            spacing: MuseTheme.dimens.space20
        ) { tiles }
    }
}

/// What is below the last work of a paged list.
struct PagedFooterView: View {
    let footer: PagedFooter
    let onRetry: () -> Void

    var body: some View {
        switch footer {
        case .none: EmptyView()
        case .loading: LoadingFooter(title: String(localized: "Loading more works"))
        case let .failed(message):
            RetryFooter(
                title: message,
                message: String(localized: "Your place in the list is kept."),
                systemImage: "exclamationmark.triangle",
                onRetry: onRetry
            )
        case .offline:
            RetryFooter(
                title: String(localized: "Connect to load more"),
                message: String(localized: "That’s everything saved on this iPhone."),
                systemImage: "icloud.slash",
                onRetry: onRetry
            )
        case .end: EndFooter(title: String(localized: "You’ve seen it all"))
        }
    }
}
