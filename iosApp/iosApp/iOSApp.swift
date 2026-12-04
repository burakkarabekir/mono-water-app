import SwiftUI
import ComposeApp

@main
struct iOSApp: App {
    init() {
        MainViewControllerKt.startMonoWater()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
