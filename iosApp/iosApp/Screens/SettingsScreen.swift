import SwiftUI

struct SettingsScreen: View {
    @Environment(\.openURL) private var openURL
    @Bindable var model: SettingsModel

    var body: some View {
        SettingsContent(state: model.state, send: model.send)
            .onAppear { model.send(.refreshCacheSize) }
            .onChange(of: model.page) { _, page in
                if let page { openURL(page) }
                model.page = nil
            }
            .sheet(isPresented: $model.isLicensesOpen) { LicensesSheet() }
    }
}

private struct SettingsContent: View {
    @State private var isAskingToClear = false
    let state: SettingsScreenState
    let send: (SettingsAction) -> Void

    var body: some View {
        TabScreen(title: String(localized: "Settings")) {
        } content: {
            RowGroup(title: String(localized: "Appearance")) {
                MuseRow(title: String(localized: "Theme")) {
                    ChoiceMenu(
                        title: String(localized: "Theme"),
                        choices: AppTheme.allCases,
                        selected: state.theme,
                        name: \.name
                    ) { send(.setTheme($0)) }
                        .foregroundStyle(MuseTheme.colors.textSecondary)
                }
            }
            guide
            RowGroup(title: String(localized: "Storage")) {
                MuseRow(title: String(localized: "Cached artworks")) {
                    if let size = state.cacheSize {
                        value(size.formatted(.byteCount(style: .file, spellsOutZero: false)))
                    }
                }
                Button { isAskingToClear = true } label: {
                    MuseRow(title: String(localized: "Clear cache"), systemImage: "trash") {}
                }
                .buttonStyle(.plain)
                .confirmationDialog("Clear the cache?", isPresented: $isAskingToClear, titleVisibility: .visible) {
                    Button("Clear cache", role: .destructive) { send(.clearCache) }
                } message: {
                    Text("Your favorites stay, with their images. Other works load again when you’re online.")
                }
            }
            RowGroup(title: String(localized: "About")) {
                LinkRow(title: String(localized: "Data from the Art Institute of Chicago API"), isExternal: true) {
                    send(.openMuseumApi)
                }
                LinkRow(title: String(localized: "Open-source licenses")) { send(.openLicenses) }
                LinkRow(title: String(localized: "Source code on GitHub"), isExternal: true) { send(.openSourceCode) }
                MuseRow(title: String(localized: "Version")) { value(state.version) }
            }
        }
    }

    private var guide: some View {
        RowGroup(title: String(localized: "On-device Guide"), footnote: guideFootnote) {
            SwitchRow(
                title: String(localized: "Guide and smart search"),
                systemImage: "sparkles",
                isAi: true,
                isOn: Binding { state.isGuideEnabled && state.isGuideSupported } set: { send(.setGuideEnabled($0)) }
            )
            .disabled(!state.isGuideSupported)
            if state.guideModel != .none { modelRow }
            if state.isDemoGuideVisible {
                SwitchRow(
                    title: String(localized: "Demo Guide"),
                    isOn: Binding { state.isDemoGuideOn } set: { send(.setDemoGuide($0)) }
                )
            }
        }
    }

    private var guideFootnote: String {
        if !state.isGuideSupported {
            String(localized: "This iPhone can’t run the on-device model. Everything else works the same.")
        } else if state.isDemoGuideOn {
            String(localized: "Demo · saved answers instead of a model. Only in debug builds.")
        } else {
            String(localized: "Runs on this iPhone. Nothing leaves it.")
        }
    }

    private var modelRow: some View {
        MuseRow(title: String(localized: "Model")) {
            switch state.guideModel {
            case .none: EmptyView()
            case .ready: AiStatus(title: String(localized: "Ready"))
            case .downloadable: value(String(localized: "Downloads when you first open the Guide"))
            case let .downloading(progress):
                value(String(localized: "Downloading, \(progress.formatted(.percent.precision(.fractionLength(0))))"))
            case let .failed(message):
                VStack(alignment: .trailing, spacing: MuseTheme.dimens.space8) {
                    value(message)
                    MuseButton(title: String(localized: "Try again"), style: .glass) { send(.retryGuide) }
                }
            }
        }
    }

    private func value(_ text: String) -> some View {
        Text(text)
            .museSubhead()
            .foregroundStyle(MuseTheme.colors.textSecondary)
            .multilineTextAlignment(.trailing)
    }
}

private extension AppTheme {
    var name: String {
        switch self {
        case .system: String(localized: "System")
        case .light: String(localized: "Light")
        case .dark: String(localized: "Dark")
        }
    }
}

private struct SettingsSample: View {
    var state = SettingsScreenState(guideModel: .ready, cacheSize: 42_000_000, isDemoGuideVisible: true, version: "1.0")

    var body: some View {
        NavigationStack { SettingsContent(state: state) { _ in }.museTheme() }
    }
}

#Preview("Light") { SettingsSample().preferredColorScheme(.light) }
#Preview("Dark") { SettingsSample().preferredColorScheme(.dark) }
#Preview("Large text") { SettingsSample().dynamicTypeSize(.accessibility3) }
#Preview("Download failed") {
    SettingsSample(state: SettingsScreenState(guideModel: .failed("The Guide couldn’t be downloaded."), version: "1.0"))
}

#Preview("Not supported") { SettingsSample(state: SettingsScreenState(isGuideSupported: false, version: "1.0")) }
