import SwiftUI

/// The root: the tabs, a stack of screens in each, and the messages above them.
struct ContentView: View {
    @Bindable var app: AppModel
    let screens: ScreenModels

    var body: some View {
        ZStack {
            // An empty screen for a moment is better than the wrong theme for a moment.
            if screens.settings.state.isLoaded {
                tabs
            } else {
                MuseTheme.colors.background.ignoresSafeArea()
            }
        }
        .museTheme(screens.settings.state.theme.colorScheme)
    }

    private var tabs: some View {
        TabView(selection: $app.tab) {
            Tab("Discover", systemImage: "square.grid.2x2", value: AppTab.discover) {
                stack(.discover) { DiscoverScreen(model: screens.discover) }
            }
            Tab("Favorites", systemImage: "heart", value: AppTab.favorites) {
                stack(.favorites) { FavoritesScreen(model: screens.favorites) }
            }
            Tab("Settings", systemImage: "gearshape", value: AppTab.settings) {
                stack(.settings) { SettingsScreen(model: screens.settings) }
            }
            Tab(value: AppTab.search, role: .search) {
                stack(.search) { SearchScreen(model: screens.search) }
            }
        }
        .overlay(alignment: .bottom) { message }
    }

    private func stack(_ tab: AppTab, @ViewBuilder root: () -> some View) -> some View {
        TabStack(path: Binding { app.paths[tab] ?? [] } set: { app.paths[tab] = $0 }, root: root())
    }

    private var message: some View {
        ZStack {
            if let message = app.message {
                MessageBar(text: message.text, actionTitle: message.actionTitle, onAction: app.performMessageAction)
                    .id(message.id)
                    .padding(.horizontal, MuseTheme.dimens.screenMargin)
                    .padding(.bottom, MuseTheme.dimens.controlLarge + MuseTheme.dimens.space12) // above the tab bar
                    .transition(.opacity)
            }
        }
        .animation(.default, value: app.message?.id)
    }
}

/// The first screen of a tab, and the works opened from it.
private struct TabStack<Root: View>: View {
    @Namespace private var namespace
    @State private var zoom: ArtworkZoom?
    @Binding var path: [AppRoute]
    let root: Root

    var body: some View {
        NavigationStack(path: $path) {
            root
                .museTheme()
                .navigationDestination(for: AppRoute.self) { route in
                    switch route {
                    case let .detail(id, openGuide):
                        DetailScreen(id: id, openGuide: openGuide).museTheme().zoomDestination(id: id)
                    }
                }
        }
        .environment(\.artworkZoom, zoom)
        .onAppear { if zoom == nil { zoom = ArtworkZoom(namespace: namespace) } }
    }
}

private extension AppTheme {
    /// Nil follows the system.
    var colorScheme: ColorScheme? {
        switch self {
        case .system: nil
        case .light: .light
        case .dark: .dark
        }
    }
}
