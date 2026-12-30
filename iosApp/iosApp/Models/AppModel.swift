import Foundation
import Observation
import Presentation
import SharedLogic

enum AppTab: Hashable, CaseIterable {
    case discover, favorites, settings, search
}

/// A screen on top of a tab.
enum AppRoute: Hashable {
    case detail(id: Int64, openGuide: Bool)
}

struct AppMessage: Identifiable {
    let id = UUID()
    let text: String
    let actionTitle: String?
}

/// The root: follows the shared `Navigator` and shows the messages of the whole app. There is one.
///
/// SwiftUI changes `tab` and `paths` too, for the tab bar and for swiping back.
@MainActor
@Observable
final class AppModel {
    var tab = AppTab.discover
    var paths: [AppTab: [AppRoute]] = [:]
    private(set) var message: AppMessage?

    @ObservationIgnored private let messages = ViewModelProvider.shared.messages()
    @ObservationIgnored private var action: MessageAction?
    @ObservationIgnored private var tasks: [Task<Void, any Error>] = []

    init() {
        let (navigator, messages) = (ViewModelProvider.shared.navigator(), messages)
        tasks = [
            Task { [weak self] in
                for try await command in navigator.commands.asAsyncSequence() { self?.apply(command) }
            },
            Task { [weak self] in
                // The next message waits until this one is gone.
                for try await message in messages.messages.asAsyncSequence() { await self?.show(message) }
            },
        ]
    }

    deinit {
        tasks.forEach { $0.cancel() }
    }

    func performMessageAction() {
        guard let action else { return }
        messages.perform(action: action)
        self.action = nil
        message = nil
    }

    private func apply(_ command: any navigation.NavigationCommand) {
        switch command.sealedType() {
        case let .open(command): open(AppRoute(command.value.route))
        case .back: _ = paths[tab]?.popLast()
        case let .select(command): tab = AppTab(command.value.tab)
        }
    }

    private func open(_ route: AppRoute) {
        // A quick second tap on a tile must not open the work twice.
        guard paths[tab]?.last != route else { return }
        paths[tab, default: []].append(route)
    }

    private func show(_ new: Message) async {
        let shown = AppMessage(text: new.text.words, actionTitle: new.action?.label.words)
        action = new.action
        message = shown
        // Longer with a button, which takes time to read and reach.
        let end = ContinuousClock.now + (new.action == nil ? .seconds(4) : .seconds(10))
        while message?.id == shown.id && ContinuousClock.now < end && !Task.isCancelled {
            try? await Task.sleep(for: .milliseconds(200))
        }
        if message?.id == shown.id { message = nil }
        action = nil
    }
}

private extension AppRoute {
    init(_ route: any navigation.Route) {
        self = switch route.sealedType() {
        case let .detail(route): .detail(id: route.value.id, openGuide: route.value.openGuide)
        }
    }
}

private extension AppTab {
    init(_ tab: navigation.Tab) {
        self = switch tab {
        case .Discover: .discover
        case .Search: .search
        case .Favorites: .favorites
        case .Settings: .settings
        }
    }
}
