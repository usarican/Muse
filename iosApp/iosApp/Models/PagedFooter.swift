import Presentation

/// What is below the last work of a paged list.
enum PagedFooter: Equatable {
    case none
    case loading
    case failed(String)
    case offline
    case end
}

extension PagedFooter {
    init(_ footer: any Footer) {
        self = switch footer.sealedType() {
        case .idle: .none
        case .loadingMore: .loading
        case let .error(footer): .failed(footer.value.error.words)
        case .offline: .offline
        case .endReached: .end
        }
    }
}
