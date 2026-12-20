import SwiftUI

struct RootView: View {
    @Environment(CalculatorViewModel.self) private var model

    var body: some View {
        @Bindable var model = model
        TabView {
            CalculatorView()
                .tabItem { Label("Calculator", systemImage: "function") }
                .accessibilityIdentifier("tab.calculator")

            ComparisonView()
                .tabItem { Label("Compare", systemImage: "rectangle.split.3x1") }
                .accessibilityIdentifier("tab.compare")

            SavedScenariosView()
                .tabItem { Label("Saved", systemImage: "tray.full") }
                .accessibilityIdentifier("tab.saved")
        }
        .overlay(alignment: .top) {
            if let banner = model.bannerMessage {
                Text(banner)
                    .font(.subheadline.weight(.semibold))
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(.ultraThinMaterial, in: Capsule())
                    .padding(.top, 8)
                    .transition(.move(edge: .top).combined(with: .opacity))
                    .task(id: banner) {
                        try? await Task.sleep(for: .seconds(1.8))
                        if model.bannerMessage == banner {
                            model.bannerMessage = nil
                        }
                    }
            }
        }
        .animation(.snappy, value: model.bannerMessage)
        .sheet(isPresented: $model.showSaveSheet) {
            SaveScenarioSheet()
        }
    }
}

private struct SaveScenarioSheet: View {
    @Environment(CalculatorViewModel.self) private var model

    var body: some View {
        @Bindable var model = model
        NavigationStack {
            Form {
                Section("Scenario name") {
                    TextField("Name", text: $model.scenarioNameDraft)
                        .accessibilityIdentifier("save.name")
                }
                Section("Snapshot") {
                    LabeledContent("Platform", value: model.input.platform.displayName)
                    LabeledContent("Price", value: Formatters.money(model.input.itemPrice))
                    LabeledContent("Net profit", value: Formatters.money(model.result.netProfitPerUnit))
                }
            }
            .navigationTitle("Save scenario")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { model.showSaveSheet = false }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") { model.saveCurrentScenario() }
                        .accessibilityIdentifier("save.confirm")
                }
            }
        }
        .presentationDetents([.medium])
    }
}
