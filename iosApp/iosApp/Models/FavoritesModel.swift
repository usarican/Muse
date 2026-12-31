import CoreDomain
import Foundation
import Observation
import Presentation
import SharedLogic

enum FavoriteOrder: CaseIterable {
    case recent, artist, date
}

struct FavoritesScreenState {
    /// Nil while they load. Empty: "Start your own gallery".
    var works: [Artwork]?
    var failure: Failure?
    var order = FavoriteOrder.recent
}

enum FavoritesAction {
    case sort(FavoriteOrder)
    case remove(Int64)
    case open(Int64)
    case browseDiscover
    case retry
}

/// Favorites' ViewModel, for SwiftUI.
@MainActor
@Observable
final class FavoritesModel {
    private(set) var state = FavoritesScreenState()

    @ObservationIgnored private let viewModel = ViewModelProvider.shared.favorites()
    @ObservationIgnored private var task: Task<Void, any Error>?

    init() {
        let viewModel = viewModel
        task = Task { [weak self] in
            for try await state in viewModel.state.asAsyncSequence() { self?.state = FavoritesScreenState(state) }
        }
    }

    deinit {
        task?.cancel()
        ViewModelProvider.shared.close(viewModel: viewModel)
    }

    func send(_ action: FavoritesAction) {
        viewModel.onIntent(intent: action.intent)
    }
}

private extension FavoritesScreenState {
    init(_ state: favorites.FavoritesState) {
        order = FavoriteOrder(state.sort)
        switch state.content.sealedType() {
        case .loading: break
        case .ready: works = state.items.map(Artwork.init)
        case let .error(content): failure = Failure(content.value.error)
        }
    }
}

private extension FavoriteOrder {
    init(_ sort: FavoriteSort) {
        self = switch sort {
        case .Recent: .recent
        case .Artist: .artist
        case .Date: .date
        }
    }

    var sort: FavoriteSort {
        switch self {
        case .recent: .Recent
        case .artist: .Artist
        case .date: .Date
        }
    }
}

private extension FavoritesAction {
    var intent: any favorites.FavoritesIntent {
        switch self {
        case let .sort(order): favorites.FavoritesIntent.ChangeSort(sort: order.sort)
        case let .remove(id): favorites.FavoritesIntent.Remove(id: id)
        case let .open(id): favorites.FavoritesIntent.OpenArtwork(id: id)
        case .browseDiscover: favorites.FavoritesIntent.BrowseDiscover.shared
        case .retry: favorites.FavoritesIntent.Retry.shared
        }
    }
}
