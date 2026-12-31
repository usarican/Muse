import SwiftUI

struct SearchScreen: View {
    @FocusState private var isTyping: Bool
    @Bindable var model: SearchModel

    var body: some View {
        SearchContent(state: model.state, works: model.works, onAppear: model.workAppeared) { action in
            if case .search = action { isTyping = false }
            model.send(action)
        }
        .environment(\.imageAttempt, model.imageAttempt)
        .searchable(
            text: $model.query,
            placement: .navigationBarDrawer(displayMode: .always),
            prompt: "Describe a painting…"
        )
        .searchFocused($isTyping)
        .onSubmit(of: .search) { model.send(.submit) }
        .navigationBarTitleDisplayMode(.inline)
    }
}

private struct SearchContent: View {
    let state: SearchScreenState
    let works: [Artwork]
    /// The work at this place in the list came on screen.
    let onAppear: (Int) -> Void
    let send: (SearchScreenAction) -> Void

    var body: some View {
        ScrollViewReader { scroll in
            ScrollView {
                VStack(alignment: .leading, spacing: MuseTheme.dimens.space20) {
                    if !state.filters.isEmpty { understood }
                    content
                }
                .padding(.horizontal, MuseTheme.dimens.screenMargin)
                .padding(.vertical, MuseTheme.dimens.space12)
                .id("top")
            }
            .scrollDismissesKeyboard(.immediately)
            // A new search starts at its first work. Coming back from a work does not.
            .onChange(of: works.first?.id) { scroll.scrollTo("top", anchor: .top) }
        }
    }

    @ViewBuilder
    private var content: some View {
        switch state.phase {
        case .start: start
        case .loading:
            LoadingFooter(title: String(localized: "Searching the collection"))
            WorkGrid { ForEach(0..<4, id: \.self) { _ in ArtworkTileSkeleton() } }
        case .results: results
        case let .empty(removable): nothingFound(removable)
        case let .failed(failure): failed(failure)
        }
    }

    // MARK: Start

    @ViewBuilder
    private var start: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space8) {
            Text("Search").font(MuseTheme.typography.titleLarge).accessibilityAddTraits(.isHeader)
            Text(
                state.isSmartSearchAvailable
                    ? "Describe a mood, a color or a scene. Muse turns your words into filters."
                    : "Search by artist, title or subject."
            )
            .museReading()
            .foregroundStyle(MuseTheme.colors.textSecondary)
            if state.isSmartSearchAvailable {
                AiProvenance(
                    title: state.isDemoGuide
                        ? String(localized: "Demo · saved answers")
                        : String(localized: "Understood on device · Apple Intelligence")
                )
            }
        }
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
            sectionLabel("Try")
            WrappingRow {
                ForEach(suggestions, id: \.self) { words in MuseChip(title: words) { send(.search(words)) } }
            }
        }
        if !state.recent.isEmpty { recent }
    }

    private var recent: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack {
                sectionLabel("Recent")
                Spacer()
                MuseButton(title: String(localized: "Clear"), style: .text) { send(.clearRecent) }
            }
            ForEach(state.recent, id: \.self) { words in
                Button { send(.search(words)) } label: {
                    HStack(spacing: MuseTheme.dimens.space16) {
                        Image(systemName: "clock").foregroundStyle(MuseTheme.colors.textSecondary)
                        Text(words).frame(maxWidth: .infinity, alignment: .leading)
                        Image(systemName: "arrow.up.left").foregroundStyle(MuseTheme.colors.textSecondary)
                    }
                    .frame(minHeight: MuseTheme.dimens.controlLarge)
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(words)
                Divider().overlay(MuseTheme.colors.hairline)
            }
        }
    }

    private func sectionLabel(_ title: LocalizedStringKey) -> some View {
        Text(title).museEyebrow().foregroundStyle(MuseTheme.colors.textSecondary).accessibilityAddTraits(.isHeader)
    }

    // MARK: Results

    /// Amber, because the model made the filters.
    private var understood: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
            AiProvenance(
                title: state.isDemoGuide
                    ? String(localized: "Demo · understood as")
                    : String(localized: "Understood as")
            )
            WrappingRow {
                ForEach(state.filters.indices, id: \.self) { index in
                    let filter = state.filters[index]
                    UnderstoodChip(kind: filter.kind, value: filter.value) { send(.remove(filter)) }
                }
            }
        }
    }

    @ViewBuilder
    private var results: some View {
        HStack(alignment: .firstTextBaseline) {
            Text("Results").font(MuseTheme.typography.titleSection).accessibilityAddTraits(.isHeader)
            Spacer()
            Text("Closest matches first")
                .font(MuseTheme.typography.caption)
                .foregroundStyle(MuseTheme.colors.textSecondary)
        }
        WorkGrid {
            ForEach(Array(works.enumerated()), id: \.element.id) { index, work in
                ArtworkTile(id: work.id, title: work.title, byline: work.byline, imageUrl: work.gridImageUrl) {
                    send(.open(work.id))
                }
                .onAppear { onAppear(index) }
            }
        }
        PagedFooterView(footer: state.footer) { send(.retry) }
    }

    private func nothingFound(_ removable: SearchFilter?) -> some View {
        EmptyState(
            title: removable == nil
                ? String(localized: "Nothing found")
                : String(localized: "Nothing matches them all"),
            message: removable == nil
                ? String(localized: "Try other words, or fewer of them.")
                : String(localized: "Remove a filter to widen the search."),
            systemImage: "magnifyingglass"
        ) {
            if let removable {
                MuseButton(
                    title: String(localized: "Remove “\(removable.value)”"),
                    systemImage: "xmark",
                    style: .glass,
                    large: true
                ) { send(.remove(removable)) }
            }
            if state.isSmart {
                MuseButton(title: String(localized: "Search by keywords instead"), style: .text) { send(.useKeywords) }
            }
        }
    }

    private func failed(_ failure: Failure) -> some View {
        EmptyState(
            title: String(localized: "Your search is safe"),
            message: String(localized: "\(failure.message). Your words and filters are kept for the next try."),
            systemImage: failure.isOffline ? "wifi.slash" : "exclamationmark.triangle"
        ) {
            MuseButton(title: String(localized: "Try again"), systemImage: "arrow.clockwise", large: true) {
                send(.retry)
            }
            MuseButton(title: String(localized: "Browse favorites instead"), style: .text) { send(.browseFavorites) }
        }
    }
}

/// Each finds works by keywords too, without the model.
private let suggestions = [
    String(localized: "water lilies"),
    String(localized: "winter landscape"),
    String(localized: "portraits in red"),
    String(localized: "woman reading"),
]

private struct SearchSample: View {
    var state = SearchScreenState(isSmartSearchAvailable: true, recent: ["sunlight on snow", "Chicago at night"])

    var body: some View {
        NavigationStack {
            SearchContent(
                state: state,
                works: (1...4).map { Artwork(id: $0, title: "The Bedroom", byline: "Vincent van Gogh · 1889") },
                onAppear: { _ in },
                send: { _ in }
            )
            .museTheme()
        }
    }
}

#Preview("Light") { SearchSample().preferredColorScheme(.light) }
#Preview("Dark") { SearchSample().preferredColorScheme(.dark) }
#Preview("Large text") { SearchSample().dynamicTypeSize(.accessibility3) }
#Preview("Results") { SearchSample(state: SearchScreenState(phase: .results, footer: .loading)) }
#Preview("Nothing found") { SearchSample(state: SearchScreenState(phase: .empty(removable: nil), isSmart: true)) }
#Preview("Error") {
    SearchSample(state: SearchScreenState(phase: .failed(Failure(message: "You’re offline", isOffline: true))))
}
