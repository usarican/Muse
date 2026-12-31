@testable import Muse
import Presentation
import SharedLogic
import Testing

/// State arrives, and a wrapper that is gone has cancelled its tasks and closed its ViewModel: what is sent to it then
/// has no effect.
extension WrapperTests {
    @MainActor
    struct ScreenModelTests {
        @Test func detailShowsTheWorkAndCloses() async throws {
            var model: DetailModel? = DetailModel(id: 1, openGuide: false)
            #expect(await eventually { model?.state.artwork?.title == "Work 1" })
            #expect(model?.state.failure == nil)
            let viewModel = try #require(hidden("viewModel", of: model, as: detail.DetailViewModel.self))
            let tasks = try #require(hidden("tasks", of: model, as: [Task<Void, any Error>].self))

            weak var gone = model
            model = nil
            #expect(await eventually { gone == nil })
            #expect(tasks.allSatisfy { $0.isCancelled })
            viewModel.onIntent(intent: detail.DetailIntent.ToggleFavorite.shared)
            await aMoment()

            let favorites = FavoritesModel()
            #expect(await eventually { favorites.state.works != nil })
            #expect(favorites.state.works?.contains { $0.id == 1 } == false)
        }

        @Test func detailTellsWhenAWorkCannotBeLoaded() async {
            let model = DetailModel(id: 404, openGuide: false)

            #expect(await eventually { model.state.failure != nil })
            #expect(model.state.artwork == nil)
        }

        @Test func discoverShowsTheWorksAndCloses() async throws {
            var model: DiscoverModel? = DiscoverModel()
            #expect(await eventually { model?.works.count == FakeMuseum.works.count })
            #expect(await eventually { model?.state.phase == .ready && model?.state.todaysPick != nil })
            await aMoment() // whether it is a favorite arrives after the pick
            let wasFavorite = model?.state.isTodaysPickFavorite
            let viewModel = try #require(hidden("viewModel", of: model, as: discover.DiscoverViewModel.self))
            let tasks = try #require(hidden("tasks", of: model, as: [Task<Void, any Error>].self))

            weak var gone = model
            model = nil
            #expect(await eventually { gone == nil })
            #expect(tasks.allSatisfy { $0.isCancelled })
            viewModel.onIntent(intent: discover.DiscoverIntent.ToggleTodaysPickFavorite.shared)
            await aMoment()

            let next = DiscoverModel()
            #expect(await eventually { next.state.todaysPick != nil })
            await aMoment()
            #expect(next.state.isTodaysPickFavorite == wasFavorite)
        }

        @Test func favoritesShowsWhatWasAddedAndCloses() async throws {
            var model: FavoritesModel? = FavoritesModel()
            try await addFavorite(2)
            #expect(await eventually { model?.state.works?.contains { $0.id == 2 } == true })
            let viewModel = try #require(hidden("viewModel", of: model, as: favorites.FavoritesViewModel.self))
            let task = try #require(hidden("task", of: model, as: Task<Void, any Error>.self))

            weak var gone = model
            model = nil
            #expect(await eventually { gone == nil })
            #expect(task.isCancelled)
            viewModel.onIntent(intent: favorites.FavoritesIntent.Remove(id: 2))
            await aMoment()

            let next = FavoritesModel()
            #expect(await eventually { next.state.works != nil })
            #expect(next.state.works?.contains { $0.id == 2 } == true)
        }

        @Test func settingsShowsTheSavedThemeAndCloses() async throws {
            var model: SettingsModel? = SettingsModel()
            model?.send(.setTheme(.dark))
            #expect(await eventually { model?.state.isLoaded == true && model?.state.theme == .dark })
            let viewModel = try #require(hidden("viewModel", of: model, as: settings.SettingsViewModel.self))
            let tasks = try #require(hidden("tasks", of: model, as: [Task<Void, any Error>].self))

            weak var gone = model
            model = nil
            #expect(await eventually { gone == nil })
            #expect(tasks.allSatisfy { $0.isCancelled })
            viewModel.onIntent(intent: settings.SettingsIntent.SetTheme(mode: .Light))
            await aMoment()

            let next = SettingsModel()
            #expect(await eventually { next.state.isLoaded })
            #expect(next.state.theme == .dark)
        }
    }

    @MainActor
    struct SearchModelTests {
        @Test func theFieldTakesOverASuggestion() async {
            let model = SearchModel()
            model.query = "mon"
            model.send(.search("water lilies"))

            #expect(model.query == "water lilies")
            #expect(await eventually { model.state.phase == .results && model.works.count == FakeMuseum.works.count })
        }

        @Test func removingTheLastFilterEmptiesTheField() async throws {
            let model = SearchModel()
            try await turnDemoGuideOn()
            #expect(await eventually { model.state.isSmartSearchAvailable })

            model.query = "blue boats"
            model.send(.submit)
            #expect(await eventually { model.state.filters.map(\.value) == ["Blue", "Boats"] })

            try model.send(.remove(#require(model.state.filters.last)))
            #expect(await eventually { model.state.filters.count == 1 })
            #expect(model.query == "blue boats")

            try model.send(.remove(#require(model.state.filters.first)))
            #expect(model.query.isEmpty)
            #expect(await eventually { model.state.phase == .start })
        }

        @Test func closes() async throws {
            var model: SearchModel? = SearchModel()
            let viewModel = try #require(hidden("viewModel", of: model, as: search.SearchViewModel.self))
            let tasks = try #require(hidden("tasks", of: model, as: [Task<Void, any Error>].self))

            weak var gone = model
            model = nil
            #expect(await eventually { gone == nil })
            #expect(tasks.allSatisfy { $0.isCancelled })
            viewModel.onAction(action: search.SearchAction.ChangeQuery(text: "never saved"))
            viewModel.onAction(action: search.SearchAction.Submit.shared)
            await aMoment()

            let next = SearchModel()
            await aMoment()
            #expect(!next.state.recent.contains("never saved"))
        }

        /// The demo model has to be "downloaded" first, which opening the Guide of a work does.
        private func turnDemoGuideOn() async throws {
            let settings = SettingsModel()
            settings.send(.setDemoGuide(true))
            try #require(await eventually { settings.state.isDemoGuideOn })
            let work = DetailModel(id: 1, openGuide: true)
            try #require(await eventually { if case .answer = work.state.guide { true } else { false } })
        }
    }
}

@MainActor
func addFavorite(_ id: Int64) async throws {
    let model = DetailModel(id: id, openGuide: false)
    try #require(await eventually { model.state.artwork != nil })
    await aMoment() // whether it is a favorite already arrives on its own
    if !model.state.isFavorite { model.send(.toggleFavorite) }
    try #require(await eventually { model.state.isFavorite })
}
