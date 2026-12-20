import Foundation
import SwiftUI

@Observable
final class CalculatorViewModel {
    var input: CalculatorInput
    var selectedSample: SamplePreset?
    var savedScenarios: [SavedScenario]
    var appearance: AppearanceMode
    var scenarioNameDraft: String = ""
    var showSaveSheet = false
    var showMoreCosts = false
    var showMoreFees = false
    var bannerMessage: String?

    private let store: ScenarioStore

    init(store: ScenarioStore = ScenarioStore()) {
        self.store = store
        let arguments = ProcessInfo.processInfo.arguments
        if arguments.contains("-resetState") {
            store.resetForUITesting()
        }
        self.savedScenarios = store.load()
        self.appearance = store.loadAppearance()
        self.input = .soyCandleEtsy
        self.selectedSample = .soyCandle

        if arguments.contains("-appearanceDark") {
            self.appearance = .dark
        } else if arguments.contains("-appearanceLight") {
            self.appearance = .light
        }
    }

    var result: ProfitResult {
        ProfitEngine.calculate(input)
    }

    var comparisons: [PlatformComparison] {
        ProfitEngine.comparePlatforms(using: input)
    }

    var preferredColorScheme: ColorScheme? {
        switch appearance {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }

    func selectPlatform(_ platform: Marketplace) {
        input.applyPlatformFees(platform)
        selectedSample = matchingSample()
    }

    func applySample(_ preset: SamplePreset) {
        input.apply(preset, keepingPlatform: true)
        selectedSample = preset
    }

    func markEdited() {
        selectedSample = matchingSample()
    }

    func setAppearance(_ mode: AppearanceMode) {
        appearance = mode
        store.saveAppearance(mode)
    }

    func prepareSave() {
        scenarioNameDraft = defaultScenarioName()
        showSaveSheet = true
    }

    func saveCurrentScenario() {
        let trimmed = scenarioNameDraft.trimmingCharacters(in: .whitespacesAndNewlines)
        let name = trimmed.isEmpty ? defaultScenarioName() : trimmed
        let scenario = SavedScenario(name: name, input: input)
        savedScenarios.insert(scenario, at: 0)
        store.save(savedScenarios)
        showSaveSheet = false
        bannerMessage = "Saved “\(name)”"
    }

    func load(_ scenario: SavedScenario) {
        input = scenario.input
        selectedSample = matchingSample()
        bannerMessage = "Loaded “\(scenario.name)”"
    }

    func delete(_ scenario: SavedScenario) {
        savedScenarios.removeAll { $0.id == scenario.id }
        store.save(savedScenarios)
    }

    func delete(at offsets: IndexSet) {
        savedScenarios.remove(atOffsets: offsets)
        store.save(savedScenarios)
    }

    private func matchingSample() -> SamplePreset? {
        SamplePreset.allCases.first { preset in
            var candidate = preset.input(platform: input.platform)
            candidate.applyPlatformFees(input.platform)
            return candidate == input
        }
    }

    private func defaultScenarioName() -> String {
        let sample = selectedSample?.title ?? "Custom product"
        return "\(sample) · \(input.platform.displayName)"
    }
}

enum Formatters {
    static func money(_ value: Double, currency: String = "$") -> String {
        guard value.isFinite else { return "–" }
        let sign = value < 0 ? "−" : ""
        return sign + currency + String(format: "%.2f", abs(value))
    }

    static func percent(_ value: Double) -> String {
        guard value.isFinite else { return "–" }
        return String(format: "%.1f%%", value * 100)
    }

    static func roas(_ value: Double) -> String {
        guard value.isFinite else { return "n/a" }
        return String(format: "%.2fx", value)
    }

    static func signedMoney(_ value: Double) -> String {
        guard value.isFinite else { return "–" }
        if value == 0 { return money(0) }
        return (value > 0 ? "+" : "−") + "$" + String(format: "%.2f", abs(value))
    }
}
