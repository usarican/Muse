import Foundation
import Presentation
import SharedLogic

/// A work, for the screens. The same as `ArtworkUi` in Kotlin, which says what each field means.
struct Artwork: Identifiable, Equatable {
    let id: Int64
    let title: String
    /// Artist and date, such as "Edward Hopper · 1942". Nil when both are unknown.
    var byline: String?
    var artist: String?
    var date: String?
    var medium: String?
    var style: String?
    var gallery: String?
    var isOnView = false
    var description: String?
    var gridImageUrl: String?
    var detailImageUrl: String?
    var imageLabel = ""
}

extension Artwork {
    init(_ artwork: ArtworkUi) {
        self.init(
            id: artwork.id,
            title: artwork.title,
            byline: artwork.subtitle.isEmpty ? nil : artwork.subtitle,
            artist: artwork.artist,
            date: artwork.date,
            medium: artwork.medium,
            style: artwork.style,
            gallery: artwork.gallery,
            isOnView: artwork.isOnView,
            description: museumDescription(artwork: artwork),
            gridImageUrl: artwork.gridImageUrl,
            detailImageUrl: artwork.detailImageUrl,
            imageLabel: artwork.imageLabel
        )
    }
}
