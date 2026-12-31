import XCTest

/// The ways through the app that matter most, in the real app. Only the museum is a fake.
@MainActor
final class MuseUITests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() async throws {
        continueAfterFailure = false
        app.launchArguments = ["fakeMuseum"]
        app.launch()
    }

    func testAWorkFromDiscoverBecomesAFavoriteAndIsInFavorites() {
        openWork(2)
        let heart = heart("Work 2")
        see(heart).tap()
        see(heart, isOn: true)
        see(app.buttons["Back"].firstMatch).tap()

        see(app.tabBars.buttons["Favorites"]).tap()
        openWork(2)
        see(app.buttons["Back"].firstMatch) // the tile in Favorites has the same heart
        see(heart, isOn: true)
    }

    func testASearchFindsAWorkAndOpensIt() {
        see(app.tabBars.buttons["Search"]).tap()
        let field = app.searchFields.firstMatch.exists ? app.searchFields.firstMatch : app.textFields.firstMatch
        see(field).tap()
        field.typeText("work 3\n")

        see(app.staticTexts["Results"])
        openWork(3)
        see(heart("Work 3"))
    }

    private func openWork(_ number: Int) {
        see(app.buttons.matching(NSPredicate(format: "label BEGINSWITH %@", "Work \(number)")).firstMatch).tap()
    }

    /// A switch for screen readers, which is no button for XCUITest.
    private func heart(_ title: String) -> XCUIElement {
        app.descendants(matching: .any)["Favorite, \(title)"].firstMatch
    }

    /// The shared code works on its own threads, so everything is waited for.
    @discardableResult
    private func see(_ element: XCUIElement, isOn: Bool = false) -> XCUIElement {
        let isThere = isOn ? "exists == true AND value == '1'" : "exists == true"
        let seen = expectation(for: NSPredicate(format: isThere), evaluatedWith: element)
        if XCTWaiter().wait(for: [seen], timeout: 20) != .completed {
            XCTFail("Not on the screen: \(element)\n\(app.debugDescription)")
        }
        return element
    }
}
