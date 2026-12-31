import Foundation
import Observation
import Presentation
import SharedLogic

struct DiscoverScreenState {
    enum Phase: Equatable {
        case loading
        case ready
        case failed(Failure)
    }

    enum Notice: Equatable {
        case offline
        case saved(ago: String)
    }

    var phase = Phase.loading
    var todaysPick: Artwork?
    var isTodaysPickFavorite = false
    var isGuideAvailable = false
    var notice: Notice?
    var footer = PagedFooter.none
    var isRefreshing = false
}

enum DiscoverAction {
    case retry
    case toggleTodaysPickFavorite
    case open(Int64)
    case openGuide(Int64)
}

/// Discover's ViewModel, for SwiftUI.
@MainActor
@Observable
final class DiscoverModel {
    private(set) var state = DiscoverScreenState()
    private(set) var works: [Artwork] = []
    /// Goes up when a refresh is over. Images that failed are loaded again then.
    private(set) var imageAttempt = 0

    @ObservationIgnored private let viewModel = ViewModelProvider.shared.discover()
    @ObservationIgnored private let list: PagedArtworks
    @ObservationIgnored private var tasks: [Task<Void, any Error>] = []

    init() {
        list = pagedArtworks(viewModel: viewModel)
        let (viewModel, list) = (viewModel, list)
        tasks = [
            Task { [weak self] in
                for try await state in viewModel.state.asAsyncSequence() { self?.show(state) }
            },
            Task { [weak self] in
                for try await works in list.items.asAsyncSequence() { self?.works = works.map(Artwork.init) }
            },
            Task {
                for try await effect in viewModel.effects.asAsyncSequence() {
                    switch effect.sealedType() {
                    case .refreshList: list.refresh()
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

    func send(_ action: DiscoverAction) {
        viewModel.onIntent(intent: action.intent)
    }

    /// Paging loads the next page when it hears that the last works are on screen.
    func workAppeared(at index: Int) {
        list.onItemVisible(index: Int32(index))
    }

    /// Returns when the refresh is over, because the spinner of the list turns until then.
    func refresh() async {
        viewModel.onIntent(intent: discover.DiscoverIntent.Refresh.shared)
        repeat {
            try? await Task.sleep(for: .milliseconds(300))
        } while state.isRefreshing && !Task.isCancelled
    }

    private func show(_ new: discover.DiscoverState) {
        if state.isRefreshing && !new.isRefreshing { imageAttempt += 1 }
        state = DiscoverScreenState(
            phase: DiscoverScreenState.Phase(new.content),
            todaysPick: new.todaysPick.map(Artwork.init),
            isTodaysPickFavorite: new.isTodaysPickFavorite,
            isGuideAvailable: new.isGuideAvailable,
            notice: new.banner.map(DiscoverScreenState.Notice.init),
            footer: PagedFooter(new.footer),
            isRefreshing: new.isRefreshing
        )
    }
}

private extension DiscoverScreenState.Phase {
    init(_ content: any Content) {
        self = switch content.sealedType() {
        case .loading: .loading
        case .ready: .ready
        case let .error(content): .failed(Failure(content.value.error))
        }
    }
}

private extension DiscoverScreenState.Notice {
    init(_ banner: any discover.Banner) {
        self = switch banner.sealedType() {
        case .offline: .offline
        case let .refreshFailed(banner): .saved(ago: banner.value.savedAgo.words)
        }
    }
}

private extension DiscoverAction {
    var intent: any discover.DiscoverIntent {
        switch self {
        case .retry: discover.DiscoverIntent.Retry.shared
        case .toggleTodaysPickFavorite: discover.DiscoverIntent.ToggleTodaysPickFavorite.shared
        case let .open(id): discover.DiscoverIntent.OpenArtwork(id: id)
        case let .openGuide(id): discover.DiscoverIntent.OpenGuide(id: id)
        }
    }
}
