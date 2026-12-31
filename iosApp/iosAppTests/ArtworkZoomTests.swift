@testable import Muse
import SwiftUI
import Testing
import UIKit

extension WrapperTests {
    @MainActor
    struct ArtworkZoomTests {
        /// A screen that is built again appears again, and has lost its state.
        @Test(arguments: [false, true])
        func anOpenWorkStaysWhenReduceMotionChanges(atFirst: Bool) async throws {
            var appeared = 0
            var seen: Bool?
            func work(reduceMotion: Bool) -> OpenWork {
                OpenWork(reduceMotion: reduceMotion, onAppear: { appeared += 1 }, onChange: { seen = $0 })
            }
            let scene = try #require(UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first)
            let window = UIWindow(windowScene: scene)
            let host = UIHostingController(rootView: work(reduceMotion: atFirst))
            window.rootViewController = host
            window.isHidden = false
            defer { window.isHidden = true }
            #expect(await eventually { appeared == 1 })

            host.rootView = work(reduceMotion: !atFirst)
            #expect(await eventually { seen == !atFirst })
            await aMoment()
            #expect(appeared == 1)
        }
    }
}

private struct OpenWork: View {
    @Namespace private var namespace
    let reduceMotion: Bool
    let onAppear: () -> Void
    let onChange: (Bool) -> Void

    var body: some View {
        Color.clear
            .onAppear(perform: onAppear)
            .modifier(FixedZoomEnd(id: 1, reduceMotion: reduceMotion))
            .environment(\.artworkZoom, ArtworkZoom(namespace: namespace))
            .onChange(of: reduceMotion) { onChange(reduceMotion) }
    }
}
