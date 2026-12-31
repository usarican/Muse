import CoreDomain
@testable import Muse
import Presentation
import SharedLogic
import Testing

extension WrapperTests {
    @MainActor
    struct AppModelTests {
        let app = TestApp.shared.app
        let navigator = ViewModelProvider.shared.navigator()

        init() {
            app.tab = .discover
            app.paths = [:]
        }

        @Test func opensAWorkOnTopOfTheOpenTab() async {
            app.tab = .favorites
            open(3)

            #expect(await eventually { app.paths[.favorites] == [.detail(id: 3, openGuide: false)] })
            #expect(app.paths[.discover] == nil)
        }

        @Test func aDoubleTapOpensAWorkOnce() async {
            open(3)
            open(3)
            open(4) // arrives after both

            let works: [AppRoute] = [.detail(id: 3, openGuide: false), .detail(id: 4, openGuide: false)]
            #expect(await eventually { app.paths[.discover]?.last == works.last })
            #expect(app.paths[.discover] == works)
        }

        @Test func backClosesTheLastWork() async {
            app.paths = [.discover: [.detail(id: 1, openGuide: false), .detail(id: 2, openGuide: true)]]
            navigator.back()

            #expect(await eventually { app.paths[.discover] == [.detail(id: 1, openGuide: false)] })
        }

        @Test func selectChangesTheTabAndKeepsTheWorksOfTheOther() async {
            app.paths = [.discover: [.detail(id: 1, openGuide: false)]]
            navigator.select(tab: .Search)

            #expect(await eventually { app.tab == .search })
            #expect(app.paths[.discover]?.count == 1)
        }

        @Test func messagesWaitForEachOtherAndUndoIsPerformed() async throws {
            let favorites = FavoritesModel()
            try await addFavorite(5)
            #expect(await eventually { favorites.state.works?.contains { $0.id == 5 } == true })

            favorites.send(.remove(5))
            #expect(await eventually { app.message?.text == "Removed Work 5" })
            #expect(await eventually { favorites.state.works?.contains { $0.id == 5 } == false })
            let undo = try #require(app.message)
            #expect(undo.actionTitle != nil)

            ViewModelProvider.shared.messages().show(message: Message(text: UiText.CacheCleared.shared, action: nil))
            await aMoment()
            #expect(app.message?.id == undo.id)

            app.performMessageAction()
            #expect(await eventually { favorites.state.works?.contains { $0.id == 5 } == true })
            #expect(await eventually { app.message?.text == "Cache cleared" })
            #expect(app.message?.actionTitle == nil)
            // Goes away on its own.
            #expect(await eventually { app.message == nil })
        }

        private func open(_ id: Int64) {
            navigator.open(route: navigation.Route.Detail(id: id, openGuide: false))
        }
    }
}
