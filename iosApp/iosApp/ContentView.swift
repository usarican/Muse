import SwiftUI

/// The root: the tabs, a stack of screens in each, and the messages above them.
struct ContentView: View {
    @Bindable var app: AppModel
    let discover: DiscoverModel

    var body: some View {
        TabView(selection: $app.tab) {
            Tab("Discover", systemImage: "square.grid.2x2", value: AppTab.discover) {
                stack(.discover) { DiscoverScreen(model: discover) }
            }
            Tab("Favorites", systemImage: "heart", value: AppTab.favorites) {
                stack(.favorites) { PlaceholderScreen(title: "Favorites") }
            }
            Tab("Settings", systemImage: "gearshape", value: AppTab.settings) {
                stack(.settings) { PlaceholderScreen(title: "Settings") }
            }
            Tab(value: AppTab.search, role: .search) {
                stack(.search) { PlaceholderScreen(title: "Search") }
            }
        }
        .overlay(alignment: .bottom) { message }
        .museTheme()
    }

    private func stack(_ tab: AppTab, @ViewBuilder root: () -> some View) -> some View {
        NavigationStack(path: Binding { app.paths[tab] ?? [] } set: { app.paths[tab] = $0 }) {
            root()
                .museTheme()
                .navigationDestination(for: AppRoute.self) { route in
                    switch route {
                    case let .detail(id, openGuide): DetailScreen(id: id, openGuide: openGuide).museTheme()
                    }
                }
        }
    }

    @ViewBuilder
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

/// Only a title until T17 builds the screen.
private struct PlaceholderScreen: View {
    let title: LocalizedStringKey

    var body: some View {
        Text(title)
            .font(MuseTheme.typography.titleLarge)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .padding(MuseTheme.dimens.screenMargin)
    }
}
