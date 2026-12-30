import CoreAi
import Foundation
import Observation
import Presentation
import SharedLogic

struct DetailScreenState {
    enum Guide: Equatable {
        /// No tabs, only the details.
        case hidden
        case preparing(Double)
        case idle
        case answer(String, isStreaming: Bool)
        case failed(String)
    }

    /// Nil while it loads.
    var artwork: Artwork?
    var failure: Failure?
    var isGuideSelected = false
    var guide = Guide.hidden
    /// Which facts of the museum's record the Guide used.
    var guideSources: [String] = []
    var isDemoGuide = false
    var isGuideNoteVisible = false
    var isFavorite = false
}

enum DetailAction {
    case selectGuide(Bool)
    case toggleFavorite
    case answerShorter, answerDeeper, answerForKids
    case stopGuide
    case retryGuide
    case retry
    case share
    case openDescription
}

struct SharedArtwork: Identifiable {
    let title: String
    let url: URL
    var id: URL { url }
}

/// Detail's ViewModel, for SwiftUI.
@MainActor
@Observable
final class DetailModel {
    private(set) var state = DetailScreenState()
    /// Set while the share sheet is open.
    var shared: SharedArtwork?
    var isDescriptionOpen = false

    @ObservationIgnored private let viewModel: detail.DetailViewModel
    @ObservationIgnored private var tasks: [Task<Void, any Error>] = []

    init(id: Int64, openGuide: Bool) {
        viewModel = ViewModelProvider.shared.detail(id: id, openGuide: openGuide)
        let viewModel = viewModel
        tasks = [
            Task { [weak self] in
                for try await state in viewModel.state.asAsyncSequence() { self?.show(state) }
            },
            Task { [weak self] in
                for try await effect in viewModel.effects.asAsyncSequence() {
                    switch effect.sealedType() {
                    case let .shareArtwork(effect):
                        self?.shared = URL(string: effect.value.url)
                            .map { SharedArtwork(title: effect.value.title, url: $0) }
                    case .showDescription: self?.isDescriptionOpen = true
                    }
                }
            },
        ]
    }

    deinit {
        tasks.forEach { $0.cancel() }
        ViewModelProvider.shared.close(viewModel: viewModel)
    }

    func send(_ action: DetailAction) {
        viewModel.onIntent(intent: action.intent)
    }

    private func show(_ new: detail.DetailState) {
        state = DetailScreenState(
            artwork: new.artwork.map(Artwork.init),
            failure: Failure(new.content),
            isGuideSelected: new.tab == .Guide,
            guide: DetailScreenState.Guide(new.guide),
            guideSources: detail.GuideSource.allCases.filter { hasGuideSource(state: new, source: $0) }.map(\.words),
            isDemoGuide: new.isDemoGuide,
            isGuideNoteVisible: new.isGuideNoteVisible,
            isFavorite: new.isFavorite
        )
    }
}

private extension Failure {
    init?(_ content: any Content) {
        guard case let .error(content) = content.sealedType() else { return nil }
        self.init(content.value.error)
    }
}

private extension DetailScreenState.Guide {
    init(_ guide: any detail.GuideState) {
        self = switch guide.sealedType() {
        case .hidden: .hidden
        case let .preparing(guide): .preparing(Double(guide.value.progress))
        case .idle: .idle
        case let .streaming(guide): .answer(guide.value.text, isStreaming: true)
        case let .done(guide): .answer(guide.value.text, isStreaming: false)
        case let .failed(guide): .failed(guide.value.error.words)
        }
    }
}

private extension detail.GuideSource {
    var words: String {
        switch self {
        case .Title: String(localized: "title")
        case .Artist: String(localized: "artist")
        case .Date: String(localized: "date")
        case .Medium: String(localized: "medium")
        case .Style: String(localized: "style")
        case .Description: String(localized: "description")
        }
    }
}

private extension DetailAction {
    var intent: any detail.DetailIntent {
        switch self {
        case let .selectGuide(isGuide): detail.DetailIntent.SelectTab(tab: isGuide ? .Guide : .Details)
        case .toggleFavorite: detail.DetailIntent.ToggleFavorite.shared
        case .answerShorter: detail.DetailIntent.ChangeStyle(style: .Shorter)
        case .answerDeeper: detail.DetailIntent.ChangeStyle(style: .Deeper)
        case .answerForKids: detail.DetailIntent.ChangeStyle(style: .Kids)
        case .stopGuide: detail.DetailIntent.StopGuide.shared
        case .retryGuide: detail.DetailIntent.RetryGuide.shared
        case .retry: detail.DetailIntent.Retry.shared
        case .share: detail.DetailIntent.Share.shared
        case .openDescription: detail.DetailIntent.OpenDescription.shared
        }
    }
}
