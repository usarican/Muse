import Foundation
import Presentation

/// An error, ready to show.
struct Failure: Equatable {
    let message: String
    var isOffline = false
}

extension Failure {
    init(_ text: any UiText) {
        self.init(message: text.words, isOffline: text.isNoInternet)
    }
}

extension UiText {
    var isNoInternet: Bool {
        if case .noInternet = sealedType() { true } else { false }
    }

    /// The words for it. Android has its own in `strings.xml`.
    var words: String {
        switch sealedType() {
        case .noInternet: String(localized: "You’re offline")
        case .timeout: String(localized: "The museum took too long to answer")
        case .museumNotResponding: String(localized: "The museum isn’t responding")
        case .diskFull: String(localized: "Your iPhone is out of storage")
        case .storageFailed: String(localized: "Couldn’t read or save on this iPhone")
        case .guideNotReady: String(localized: "The Guide isn’t ready yet.")
        case .guideDownloadFailed: String(localized: "The Guide couldn’t be downloaded.")
        case .guideBlocked: String(localized: "The Guide can’t talk about this work.")
        case .guideQuotaExceeded: String(localized: "The Guide needs a rest. Try again later.")
        case .guideFailed:
            String(localized: "It couldn’t finish this answer on your iPhone. Nothing is wrong with your connection.")
        case .justNow: String(localized: "just now")
        case let .minutesAgo(age): String(localized: "\(age.value.minutes) min ago")
        case let .hoursAgo(age): String(localized: "\(age.value.hours) h ago")
        case let .daysAgo(age):
            // swiftlint:disable:next void_function_in_ternary - wrong here: this is the value of the switch
            age.value.days == 1 ? String(localized: "1 day ago") : String(localized: "\(age.value.days) days ago")
        case let .favoriteRemoved(work): String(localized: "Removed \(work.value.title)")
        case .cacheCleared: String(localized: "Cache cleared")
        case .undo: String(localized: "Undo")
        case .retry: String(localized: "Retry")
        }
    }
}
