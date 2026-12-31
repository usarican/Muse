import SwiftUI

/// The open source in the app, with the full license texts from the `Licenses` folder.
struct LicensesSheet: View {
    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: MuseTheme.dimens.space24) {
                Text("Open-source licenses")
                    .font(MuseTheme.typography.titleSection)
                    .accessibilityAddTraits(.isHeader)
                ForEach(licenses, id: \.file, content: LicenseText.init)
            }
            .padding(MuseTheme.dimens.space24)
        }
        .museTheme()
        .presentationDragIndicator(.visible)
    }
}

private struct LicenseText: View {
    @State private var isOpen = false
    let license: License

    var body: some View {
        DisclosureGroup(isExpanded: $isOpen) {
            if isOpen {
                Text(license.text)
                    .font(MuseTheme.typography.caption)
                    .foregroundStyle(MuseTheme.colors.textSecondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.top, MuseTheme.dimens.space12)
            }
        } label: {
            VStack(alignment: .leading, spacing: MuseTheme.dimens.space4) {
                Text(license.name).font(MuseTheme.typography.body)
                Text(license.projects)
                    .font(MuseTheme.typography.caption)
                    .foregroundStyle(MuseTheme.colors.textSecondary)
            }
            .multilineTextAlignment(.leading)
        }
    }
}

private struct License {
    let name: String
    let file: String
    let projects: String

    var text: String {
        Bundle.main.url(forResource: file, withExtension: "txt")
            .flatMap { try? String(contentsOf: $0, encoding: .utf8) } ?? ""
    }
}

/// Written by hand: a new dependency in the app goes here too.
private let licenses = [
    License(
        name: "Apache License 2.0",
        file: "apache_2_0",
        projects: "Kotlin, kotlinx.coroutines, kotlinx.datetime, kotlinx.serialization, "
            + "AndroidX, Ktor, Okio, Koin, Kermit"
    ),
    License(name: "MIT License", file: "nuke_mit", projects: "Nuke"),
    License(name: "SIL Open Font License 1.1", file: "instrument_serif_ofl", projects: "Instrument Serif"),
]

#Preview { LicensesSheet() }
