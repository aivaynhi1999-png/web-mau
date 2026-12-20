import SwiftUI

struct SavedScenariosView: View {
    @Environment(CalculatorViewModel.self) private var model

    var body: some View {
        NavigationStack {
            Group {
                if model.savedScenarios.isEmpty {
                    ContentUnavailableView(
                        "No saved scenarios",
                        systemImage: "tray",
                        description: Text("Save a product from the calculator to compare it later. Scenarios stay on this device.")
                    )
                    .accessibilityIdentifier("saved.empty")
                } else {
                    List {
                        ForEach(model.savedScenarios) { scenario in
                            Button {
                                model.load(scenario)
                            } label: {
                                scenarioRow(scenario)
                            }
                            .accessibilityIdentifier("saved.row.\(scenario.id.uuidString)")
                        }
                        .onDelete(perform: model.delete)
                    }
                    .listStyle(.insetGrouped)
                }
            }
            .navigationTitle("Saved scenarios")
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Save current") { model.prepareSave() }
                        .accessibilityIdentifier("saved.saveCurrent")
                }
            }
        }
    }

    private func scenarioRow(_ scenario: SavedScenario) -> some View {
        let result = ProfitEngine.calculate(scenario.input)
        return VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(scenario.name)
                    .font(.headline)
                    .foregroundStyle(.primary)
                Spacer()
                Text(Formatters.money(result.netProfitPerUnit))
                    .font(.headline.monospacedDigit())
                    .foregroundStyle(result.netProfitPerUnit >= 0 ? AppTheme.good : AppTheme.bad)
            }
            Text("\(scenario.input.platform.displayName) · \(Formatters.money(scenario.input.itemPrice)) · \(Formatters.percent(result.margin)) margin")
                .font(.subheadline)
                .foregroundStyle(.secondary)
            Text(scenario.createdAt.formatted(date: .abbreviated, time: .shortened))
                .font(.caption)
                .foregroundStyle(.tertiary)
        }
        .padding(.vertical, 4)
    }
}
