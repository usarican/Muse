import SwiftUI

struct DiscoverScreen: View {
    let model: DiscoverModel

    var body: some View {
        DiscoverContent(state: model.state, works: model.works, onAppear: model.workAppeared, send: model.send)
            .refreshable { await model.refresh() }
            .environment(\.imageAttempt, model.imageAttempt)
    }
}

private struct DiscoverContent: View {
    @State private var isTitleScrolledAway = false
    let state: DiscoverScreenState
    let works: [Artwork]
    /// The work at this place in the list came on screen.
    let onAppear: (Int) -> Void
    let send: (DiscoverAction) -> Void

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space20) {
                header
                switch state.phase {
                case .loading: loading
                case let .failed(failure): nothingSaved(failure)
                case .ready: ready
                }
            }
            .padding(.horizontal, MuseTheme.dimens.screenMargin)
            .padding(.bottom, MuseTheme.dimens.space24)
        }
        .onScrollGeometryChange(for: Bool.self) { $0.contentOffset.y + $0.contentInsets.top > 60 } action: { _, isAway in
            isTitleScrolledAway = isAway
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .principal) {
                Text("Discover").font(MuseTheme.typography.body.weight(.semibold))
                    .opacity(isTitleScrolledAway ? 1 : 0)
                    .accessibilityHidden(true) // the large title is read already
            }
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
            Text("Art Institute of Chicago").museEyebrow().foregroundStyle(MuseTheme.colors.textSecondary)
            Text("Discover").font(MuseTheme.typography.titleLarge).accessibilityAddTraits(.isHeader)
        }
    }

    @ViewBuilder
    private var ready: some View {
        switch state.notice {
        case .offline: Banner(title: String(localized: "Offline · showing saved works"), systemImage: "wifi.slash")
        case let .saved(ago): Banner(title: String(localized: "Showing works saved \(ago)"), systemImage: "clock")
        case nil: EmptyView()
        }
        if let pick = state.todaysPick {
            TodaysPick(
                artwork: pick,
                isFavorite: state.isTodaysPickFavorite,
                onOpenGuide: state.isGuideAvailable ? { send(.openGuide(pick.id)) } : nil,
                onToggleFavorite: { send(.toggleTodaysPickFavorite) },
                onOpen: { send(.open(pick.id)) }
            )
            keepExploring
        }
        WorkGrid {
            ForEach(Array(works.enumerated()), id: \.element.id) { index, work in
                ArtworkTile(title: work.title, byline: work.byline, imageUrl: work.gridImageUrl) {
                    send(.open(work.id))
                }
                .onAppear { onAppear(index) }
            }
        }
        PagedFooterView(footer: state.footer) { send(.retry) }
    }

    @ViewBuilder
    private var loading: some View {
        MuseTheme.shapes.hero.fill(MuseTheme.colors.fill)
            .aspectRatio(TodaysPick.ratio, contentMode: .fit)
            .shimmering()
            .overlay { LoadingFooter(title: String(localized: "Opening the collection")) }
        keepExploring
        WorkGrid {
            ForEach(0..<4, id: \.self) { _ in ArtworkTileSkeleton() }
        }
    }

    private var keepExploring: some View {
        HStack(alignment: .firstTextBaseline) {
            Text("Keep exploring").font(MuseTheme.typography.titleSection).accessibilityAddTraits(.isHeader)
            Spacer()
            Text("Updated daily").font(MuseTheme.typography.caption).foregroundStyle(MuseTheme.colors.textSecondary)
        }
    }

    private func nothingSaved(_ failure: Failure) -> some View {
        EmptyState(
            title: String(localized: "Nothing on the walls yet"),
            message: failure.isOffline
                ? String(localized: "You’re offline. Connect once to fill the gallery; after that, saved works open anywhere.")
                : failure.message
        ) {
            MuseButton(title: String(localized: "Try again"), systemImage: "arrow.clockwise", large: true) {
                send(.retry)
            }
        }
    }
}

/// The large card on top of Discover. What lies on the image looks the same in light and dark.
private struct TodaysPick: View {
    static let ratio: CGFloat = 1.13
    @Environment(\.dynamicTypeSize) private var textSize
    let artwork: Artwork
    let isFavorite: Bool
    /// Nil hides the Guide button.
    let onOpenGuide: (() -> Void)?
    let onToggleFavorite: () -> Void
    let onOpen: () -> Void

    var body: some View {
        Button(action: onOpen) {
            ZStack {
                Color.clear.aspectRatio(Self.ratio, contentMode: .fit)
                // Large text needs a taller card than the image does.
                VStack(spacing: MuseTheme.dimens.space48) {
                    label
                    panel(.titles)
                }
                .hidden()
            }
            .background { ArtworkImage(url: artwork.detailImageUrl) }
            .overlay(alignment: .topLeading) { label.padding(MuseTheme.dimens.space12) }
            .overlay(alignment: .bottom) { panel(.titles).padding(MuseTheme.dimens.space12) }
            .clipShape(MuseTheme.shapes.hero)
            .contentShape(MuseTheme.shapes.hero)
        }
        .buttonStyle(.plain)
        .accessibilityLabel([String(localized: "Today’s pick"), artwork.title, artwork.byline].compactMap(\.self).joined(separator: ", "))
        .overlay(alignment: .topTrailing) {
            FavoriteButton(title: artwork.title, isFavorite: isFavorite, onToggle: onToggleFavorite)
                .padding(MuseTheme.dimens.space4)
        }
        .overlay(alignment: .bottom) {
            // A button cannot be inside another one, so it lies on top, where the panel left room for it.
            panel(.button).padding(MuseTheme.dimens.space12)
        }
        .foregroundStyle(MuseTheme.colors.onArt)
    }

    private var label: some View {
        Text("Today’s pick")
            .museEyebrow()
            .padding(.horizontal, MuseTheme.dimens.space12)
            .padding(.vertical, MuseTheme.dimens.space8)
            .museGlass(in: Capsule(), overArt: true)
    }

    private enum PanelPart { case titles, button }

    /// Draws one part. The other one is invisible, takes no taps and only holds its place.
    @ViewBuilder
    private func panel(_ part: PanelPart) -> some View {
        let layout = textSize.isAccessibilitySize
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: MuseTheme.dimens.space12))
            : AnyLayout(HStackLayout(spacing: MuseTheme.dimens.space12))
        let content = layout {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
                Text(artwork.title).font(MuseTheme.typography.titleSection).lineLimit(2)
                if let byline = artwork.byline { Text(byline).museSubhead().lineLimit(1) }
            }
            .multilineTextAlignment(.leading)
            .frame(maxWidth: .infinity, alignment: .leading)
            .opacity(part == .titles ? 1 : 0)
            .allowsHitTesting(false)
            .accessibilityHidden(true) // the card reads them
            if let onOpenGuide {
                MuseButton(title: String(localized: "Guide"), systemImage: "sparkles", style: .guide, action: onOpenGuide)
                    .fixedSize()
                    .opacity(part == .button ? 1 : 0)
                    .allowsHitTesting(part == .button)
                    .accessibilityHidden(part == .titles)
            }
        }
        .padding(MuseTheme.dimens.space16)
        if part == .titles { content.museGlass(in: MuseTheme.shapes.card, overArt: true) } else { content }
    }
}

private let sampleWorks = (1...4).map { Artwork(id: $0, title: "The Bedroom", byline: "Vincent van Gogh · 1889") }

private struct DiscoverSample: View {
    var state = DiscoverScreenState(phase: .ready, todaysPick: sampleWorks[0], isGuideAvailable: true, footer: .offline)

    var body: some View {
        NavigationStack {
            DiscoverContent(state: state, works: sampleWorks, onAppear: { _ in }, send: { _ in }).museTheme()
        }
    }
}

#Preview("Light") { DiscoverSample().preferredColorScheme(.light) }
#Preview("Dark") { DiscoverSample().preferredColorScheme(.dark) }
#Preview("Large text") { DiscoverSample().dynamicTypeSize(.accessibility3) }
#Preview("Loading") { DiscoverSample(state: DiscoverScreenState()) }
#Preview("Nothing saved") {
    DiscoverSample(state: DiscoverScreenState(phase: .failed(Failure(message: "", isOffline: true))))
}
