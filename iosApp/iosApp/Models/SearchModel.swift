import Foundation
import Observation
import Presentation
import SharedLogic

/// A part of the search that the model understood, such as Color, Blue.
struct SearchFilter: Equatable {
    let kind: String
    let value: String
    fileprivate let chip: search.FilterChip

    static func == (one: SearchFilter, other: SearchFilter) -> Bool {
        one.kind == other.kind && one.value == other.value
    }
}

struct SearchScreenState {
    enum Phase: Equatable {
        case start
        case loading
        case results
        /// The filter is the one that most likely rules out the works.
        case empty(removable: SearchFilter?)
        case failed(Failure)
    }

    var phase = Phase.start
    /// Empty unless the model understood the words.
    var filters: [SearchFilter] = []
    var isSmart = false
    var isSmartSearchAvailable = false
    var isDemoGuide = false
    /// Newest first.
    var recent: [String] = []
    var footer = PagedFooter.none
}

enum SearchScreenAction {
    case submit
    case search(String)
    case remove(SearchFilter)
    case useKeywords
    case clearRecent
    case retry
    case open(Int64)
    case browseFavorites
}

/// Search's ViewModel, for SwiftUI.
@MainActor
@Observable
final class SearchModel {
    private(set) var state = SearchScreenState()
    private(set) var works: [Artwork] = []
    /// Goes up with every retry. Images that failed are loaded again then.
    private(set) var imageAttempt = 0
    /// What is in the search field.
    var query = "" {
        didSet {
            if query != oldValue { viewModel.onAction(action: search.SearchAction.ChangeQuery(text: query)) }
        }
    }

    @ObservationIgnored private let viewModel = ViewModelProvider.shared.search()
    @ObservationIgnored private let list: PagedArtworks
    @ObservationIgnored private var tasks: [Task<Void, any Error>] = []

    init() {
        list = pagedArtworks(viewModel: viewModel)
        let (viewModel, list) = (viewModel, list)
        tasks = [
            Task { [weak self] in
                for try await state in viewModel.state.asAsyncSequence() { self?.state = SearchScreenState(state) }
            },
            Task { [weak self] in
                for try await works in list.items.asAsyncSequence() { self?.works = works.map(Artwork.init) }
            },
            Task {
                for try await effect in viewModel.effects.asAsyncSequence() {
                    switch effect.sealedType() {
                    case .retryList: list.retry()
                    }
                }
            },
        ]
    }

    deinit {
        tasks.forEach { $0.cancel() }
        ViewModelProvider.shared.close(viewModel: viewModel)
    }

    func send(_ action: SearchScreenAction) {
        switch action {
        case .submit: viewModel.onAction(action: search.SearchAction.Submit.shared)
        case let .search(words):
            query = words
            viewModel.onAction(action: search.SearchAction.Submit.shared)
        case let .remove(filter): viewModel.onAction(action: search.SearchAction.RemoveChip(chip: filter.chip))
        case .useKeywords: viewModel.onAction(action: search.SearchAction.UseKeywords.shared)
        case .clearRecent: viewModel.onAction(action: search.SearchAction.ClearRecent.shared)
        case .retry:
            imageAttempt += 1
            viewModel.onAction(action: search.SearchAction.Retry.shared)
        case let .open(id): viewModel.onAction(action: search.SearchAction.OpenArtwork(id: id))
        case .browseFavorites: viewModel.onAction(action: search.SearchAction.BrowseFavorites.shared)
        }
        // The field owns its text while the person types. Here something else may have changed it: removing the
        // last filter clears the search.
        query = viewModel.state.value.query
    }

    /// Paging loads the next page when it hears that the last works are on screen.
    func workAppeared(at index: Int) {
        list.onItemVisible(index: Int32(index))
    }
}

private extension SearchScreenState {
    init(_ state: search.SearchState) {
        phase = Phase(state.content)
        filters = state.chips.map(SearchFilter.init)
        isSmart = state.isSmart
        isSmartSearchAvailable = state.isSmartSearchAvailable
        isDemoGuide = state.isDemoGuide
        recent = state.recent
        footer = PagedFooter(state.footer)
    }
}

private extension SearchScreenState.Phase {
    init(_ content: any search.SearchContent) {
        self = switch content.sealedType() {
        case .start: .start
        case .loading: .loading
        case .results: .results
        case let .empty(content): .empty(removable: content.value.removable.map(SearchFilter.init))
        case let .error(content): .failed(Failure(content.value.error))
        }
    }
}

private extension SearchFilter {
    init(_ chip: search.FilterChip) {
        self.init(kind: chip.kind.words, value: chip.label, chip: chip)
    }
}

private extension search.ChipKind {
    var words: String {
        switch self {
        case .Color: String(localized: "Color")
        case .Mood: String(localized: "Mood")
        case .Subject: String(localized: "Subject")
        case .Period: String(localized: "Period")
        case .Keyword: String(localized: "Keyword")
        }
    }
}
