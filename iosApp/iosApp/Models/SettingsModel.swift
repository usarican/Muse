import CoreAi
import CoreDomain
import Foundation
import Observation
import Presentation
import SharedLogic

enum AppTheme: CaseIterable {
    case system, light, dark
}

struct SettingsScreenState {
    enum GuideModel: Equatable {
        /// No row: the Guide is off, or this iPhone cannot run it.
        case none
        case ready
        /// Downloads when the Guide is first opened.
        case downloadable
        case downloading(Double)
        case failed(String)
    }

    /// False until the saved settings were read. Until then the theme is only the default.
    var isLoaded = false
    var theme = AppTheme.system
    var isGuideEnabled = true
    var isGuideSupported = true
    var guideModel = GuideModel.none
    /// Nil if it cannot be read.
    var cacheSize: Int64?
    var isDemoGuideVisible = false
    var isDemoGuideOn = false
    var version = ""
}

enum SettingsAction {
    /// Send it when the screen comes up: new images change the size.
    case refreshCacheSize
    case setTheme(AppTheme)
    case setGuideEnabled(Bool)
    case setDemoGuide(Bool)
    case retryGuide
    case clearCache
    case openMuseumApi, openLicenses, openSourceCode
}

/// Settings' ViewModel, for SwiftUI.
@MainActor
@Observable
final class SettingsModel {
    private(set) var state = SettingsScreenState()
    /// A web page to open. The screen sets it back to nil.
    var page: URL?
    var isLicensesOpen = false

    @ObservationIgnored private let viewModel = ViewModelProvider.shared.settings()
    @ObservationIgnored private var tasks: [Task<Void, any Error>] = []

    init() {
        let viewModel = viewModel
        tasks = [
            Task { [weak self] in
                for try await state in viewModel.state.asAsyncSequence() { self?.state = SettingsScreenState(state) }
            },
            Task { [weak self] in
                for try await effect in viewModel.effects.asAsyncSequence() {
                    switch effect.sealedType() {
                    case let .openUrl(effect): self?.page = URL(string: effect.value.url)
                    case .showLicenses: self?.isLicensesOpen = true
                    }
                }
            },
        ]
    }

    deinit {
        tasks.forEach { $0.cancel() }
        ViewModelProvider.shared.close(viewModel: viewModel)
    }

    func send(_ action: SettingsAction) {
        viewModel.onIntent(intent: action.intent)
    }
}

private extension SettingsScreenState {
    init(_ state: settings.SettingsState) {
        isLoaded = state.isLoaded
        theme = AppTheme(state.themeMode)
        isGuideEnabled = state.isGuideEnabled
        isGuideSupported = state.isGuideSupported
        guideModel = state.isGuideEnabled ? GuideModel(state.guide) : .none
        cacheSize = state.cacheSizeInBytes
        isDemoGuideVisible = state.isDemoGuideVisible
        isDemoGuideOn = state.isDemoGuideOn
        version = state.version
    }
}

private extension SettingsScreenState.GuideModel {
    init(_ guide: any GuideAvailability) {
        self = switch guide.sealedType() {
        case .unsupported: .none
        case .ready: .ready
        case .downloadable: .downloadable
        case let .downloading(guide): .downloading(Double(guide.value.progress))
        case let .failed(guide): .failed(guide.value.reason.toUiText().words)
        }
    }
}

private extension AppTheme {
    init(_ mode: ThemeMode) {
        self = switch mode {
        case .System: .system
        case .Light: .light
        case .Dark: .dark
        }
    }

    var mode: ThemeMode {
        switch self {
        case .system: .System
        case .light: .Light
        case .dark: .Dark
        }
    }
}

private extension SettingsAction {
    var intent: any settings.SettingsIntent {
        switch self {
        case .refreshCacheSize: settings.SettingsIntent.RefreshCacheSize.shared
        case let .setTheme(theme): settings.SettingsIntent.SetTheme(mode: theme.mode)
        case let .setGuideEnabled(isEnabled): settings.SettingsIntent.SetGuideEnabled(isEnabled: isEnabled)
        case let .setDemoGuide(isOn): settings.SettingsIntent.SetDemoGuide(isOn: isOn)
        case .retryGuide: settings.SettingsIntent.RetryGuide.shared
        case .clearCache: settings.SettingsIntent.ClearCache.shared
        case .openMuseumApi: settings.SettingsIntent.OpenLink(link: .MuseumApi)
        case .openLicenses: settings.SettingsIntent.OpenLink(link: .Licenses)
        case .openSourceCode: settings.SettingsIntent.OpenLink(link: .SourceCode)
        }
    }
}
