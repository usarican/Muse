import SwiftUI

struct DetailScreen: View {
    /// Made when the screen appears. SwiftUI builds a view much more often than it shows one.
    @State private var model: DetailModel?
    let id: Int64
    /// The person came through a Guide button.
    let openGuide: Bool

    var body: some View {
        ZStack {
            if let model { LoadedDetail(model: model) } else { Color.clear }
        }
        .onAppear { if model == nil { model = DetailModel(id: id, openGuide: openGuide) } }
    }
}

private struct LoadedDetail: View {
    @Bindable var model: DetailModel

    var body: some View {
        DetailContent(state: model.state, send: model.send)
            .sheet(item: $model.shared) { ShareSheet(artwork: $0).presentationDetents([.medium, .large]) }
            .sheet(isPresented: $model.isDescriptionOpen) {
                if let description = model.state.artwork?.description { DescriptionSheet(text: description) }
            }
    }
}

private struct DetailContent: View {
    let state: DetailScreenState
    let send: (DetailAction) -> Void

    var body: some View {
        ScrollView {
            if let failure = state.failure {
                EmptyState(title: String(localized: "This work didn’t load"), message: failure.message) {
                    MuseButton(title: String(localized: "Try again"), systemImage: "arrow.clockwise", large: true) {
                        send(.retry)
                    }
                }
                .padding(.top, MuseTheme.dimens.space48)
            } else if let artwork = state.artwork {
                VStack(alignment: .leading, spacing: MuseTheme.dimens.space16) {
                    Picture(artwork: artwork)
                    page(artwork).padding(.horizontal, MuseTheme.dimens.screenMargin)
                }
                .padding(.bottom, MuseTheme.dimens.space24)
            } else {
                skeleton
            }
        }
        .ignoresSafeArea(edges: state.failure == nil ? .top : [])
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            if let artwork = state.artwork {
                ToolbarItemGroup(placement: .topBarTrailing) {
                    Button("Share", systemImage: "square.and.arrow.up") { send(.share) }
                    Button { send(.toggleFavorite) } label: {
                        Image(systemName: state.isFavorite ? "heart.fill" : "heart")
                            .foregroundStyle(
                                state.isFavorite ? MuseTheme.colors.favorite : MuseTheme.colors.textPrimary
                            )
                    }
                    .accessibilityLabel("Favorite, \(artwork.title)")
                    .accessibilityAddTraits(state.isFavorite ? [.isToggle, .isSelected] : .isToggle)
                }
            }
        }
        .toolbar(.hidden, for: .tabBar)
        .toolbarRole(.editor) // only the arrow of the back button, without a word
    }

    @ViewBuilder
    private func page(_ artwork: Artwork) -> some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
            Text(artwork.title).font(MuseTheme.typography.titleArtwork).accessibilityAddTraits(.isHeader)
            if let byline = artwork.byline { Text(byline).foregroundStyle(MuseTheme.colors.textSecondary) }
        }
        if state.guide != .hidden {
            SegmentedTabs(
                segments: [
                    Segment(title: String(localized: "Guide"), isAi: true),
                    Segment(title: String(localized: "Details")),
                ],
                selectedIndex: state.isGuideSelected ? 0 : 1
            ) { send(.selectGuide($0 == 0)) }
        }
        if state.isGuideSelected {
            GuidePanel(state: state, send: send)
        } else {
            facts(artwork)
            if artwork.description != nil { DescriptionRow { send(.openDescription) } }
            if state.isGuideNoteVisible { guideNote }
        }
    }

    private func facts(_ artwork: Artwork) -> some View {
        RowGroup {
            if let artist = artwork.artist { FactRow(title: String(localized: "Artist"), value: artist) }
            if let date = artwork.date { FactRow(title: String(localized: "Date"), value: date) }
            if let medium = artwork.medium { FactRow(title: String(localized: "Medium"), value: medium) }
            if let style = artwork.style { FactRow(title: String(localized: "Style"), value: style) }
            if let place = artwork.place { FactRow(title: String(localized: "Gallery"), value: place) }
        }
    }

    private var guideNote: some View {
        HStack(alignment: .firstTextBaseline, spacing: MuseTheme.dimens.space8) {
            Image(systemName: "info.circle").accessibilityHidden(true)
            Text("The on-device Guide isn’t available on this iPhone. Everything else works the same.")
        }
        .font(MuseTheme.typography.caption)
        .foregroundStyle(MuseTheme.colors.textSecondary)
    }

    private var skeleton: some View {
        VStack(alignment: .leading, spacing: MuseTheme.dimens.space16) {
            MuseTheme.colors.fill.aspectRatio(Picture.ratio, contentMode: .fit)
            ForEach([MuseTheme.dimens.space48, 2 * MuseTheme.dimens.space48], id: \.self) { gap in
                Capsule().fill(MuseTheme.colors.fill)
                    .frame(height: MuseTheme.dimens.skeletonLine)
                    .padding(.trailing, gap)
                    .padding(.horizontal, MuseTheme.dimens.screenMargin)
            }
        }
        .shimmering()
        .accessibilityElement()
        .accessibilityLabel("Loading the work")
    }
}

/// The image, which fades into the page.
private struct Picture: View {
    static let ratio: CGFloat = 1.1
    let artwork: Artwork

    var body: some View {
        ArtworkImage(url: artwork.detailImageUrl, canRetry: true)
            .aspectRatio(Self.ratio, contentMode: .fit)
            .overlay(alignment: .bottom) {
                LinearGradient(colors: [.clear, MuseTheme.colors.background], startPoint: .top, endPoint: .bottom)
                    .frame(height: 2 * MuseTheme.dimens.space48)
                    .allowsHitTesting(false)
            }
            .overlay(alignment: .top) {
                // Keeps the clock and the buttons readable on any image.
                LinearGradient(colors: [MuseTheme.colors.background, .clear], startPoint: .top, endPoint: .bottom)
                    .frame(height: 3 * MuseTheme.dimens.space48)
                    .opacity(0.7)
                    .allowsHitTesting(false)
            }
            .accessibilityElement(children: .contain)
            .accessibilityLabel(artwork.imageLabel)
    }
}

/// What the Guide tab shows.
private struct GuidePanel: View {
    let state: DetailScreenState
    let send: (DetailAction) -> Void

    var body: some View {
        GuideCard(provenance: provenance, onStop: isStreaming ? { send(.stopGuide) } : nil) {
            switch state.guide {
            case .hidden: EmptyView() // there is no Guide tab then
            case .idle:
                Text("The Guide can tell you about this work.").museReading()
                MuseButton(title: String(localized: "Ask the Guide"), style: .guide) { send(.retryGuide) }
            case let .preparing(progress):
                GuidePreparing(
                    message: String(localized: "Getting the Guide ready. This happens once."),
                    progress: progress
                )
            case let .answer(text, isStreaming):
                GuideAnswer(
                    text: text,
                    isStreaming: isStreaming,
                    basedOn: String(
                        localized: "Based on the museum’s record: \(state.guideSources.joined(separator: ", "))."
                    ),
                    styles: [
                        String(localized: "Shorter"),
                        String(localized: "Go deeper"),
                        String(localized: "For kids"),
                    ]
                ) { send([.answerShorter, .answerDeeper, .answerForKids][$0]) }
            case let .failed(message):
                GuideFailed(title: String(localized: "The Guide lost its thread"), message: message) {
                    send(.retryGuide)
                }
            }
        }
        if case .failed = state.guide, state.artwork?.description != nil {
            DescriptionRow { send(.openDescription) }
        }
    }

    private var isStreaming: Bool {
        if case .answer(_, isStreaming: true) = state.guide { true } else { false }
    }

    private var provenance: String {
        state.isDemoGuide
            ? String(localized: "Demo · saved answers")
            : String(localized: "On device · Apple Intelligence")
    }
}

private struct DescriptionRow: View {
    let action: () -> Void

    var body: some View {
        RowGroup {
            LinkRow(title: String(localized: "Read the museum’s description"), systemImage: "doc.text", action: action)
        }
    }
}

private struct DescriptionSheet: View {
    let text: String

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space16) {
                Text("The museum’s description")
                    .font(MuseTheme.typography.titleSection)
                    .accessibilityAddTraits(.isHeader)
                Text(text).museReading()
                Text("© Art Institute of Chicago, CC BY 4.0")
                    .font(MuseTheme.typography.caption)
                    .foregroundStyle(MuseTheme.colors.textSecondary)
            }
            .padding(MuseTheme.dimens.space24)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .museTheme()
        .presentationDetents([.medium, .large])
        .presentationDragIndicator(.visible)
    }
}

/// The system's share sheet. `ShareLink` cannot be opened from a ViewModel.
private struct ShareSheet: UIViewControllerRepresentable {
    let artwork: SharedArtwork

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: [artwork.title, artwork.url], applicationActivities: nil)
    }

    func updateUIViewController(_ controller: UIActivityViewController, context: Context) {}
}

private extension Artwork {
    var place: String? {
        switch (isOnView, gallery) {
        case (false, _): gallery
        case (true, nil): String(localized: "On view")
        case let (true, gallery?): String(localized: "On view · \(gallery)")
        }
    }
}

private struct DetailSample: View {
    var guide = DetailScreenState.Guide.idle
    var isGuideSelected = false

    var body: some View {
        NavigationStack {
            DetailContent(
                state: DetailScreenState(
                    artwork: Artwork(
                        id: 1,
                        title: "The Bedroom",
                        byline: "Vincent van Gogh · 1889",
                        artist: "Vincent van Gogh",
                        date: "1889",
                        medium: "Oil on canvas",
                        gallery: "Gallery 241",
                        isOnView: true,
                        description: "Van Gogh painted his bedroom in Arles three times."
                    ),
                    isGuideSelected: isGuideSelected,
                    guide: guide,
                    guideSources: ["title", "date"]
                )
            ) { _ in }
                .museTheme()
        }
    }
}

#Preview("Light") { DetailSample().preferredColorScheme(.light) }
#Preview("Dark") { DetailSample().preferredColorScheme(.dark) }
#Preview("Large text") { DetailSample().dynamicTypeSize(.accessibility3) }
#Preview("Guide failed") { DetailSample(guide: .failed("It couldn’t finish this answer."), isGuideSelected: true) }
