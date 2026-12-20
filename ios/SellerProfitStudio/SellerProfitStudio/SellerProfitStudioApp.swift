import SwiftUI

@main
struct SellerProfitStudioApp: App {
    @State private var model = CalculatorViewModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(model)
                .tint(AppTheme.accent)
                .preferredColorScheme(model.preferredColorScheme)
        }
    }
}
