import Foundation

struct ScenarioStore {
    private let fileURL: URL
    private let appearanceKey = "sellerProfitStudio.appearance"

    init(fileManager: FileManager = .default) {
        let folder = fileManager.urls(for: .applicationSupportDirectory, in: .userDomainMask).first
            ?? fileManager.temporaryDirectory
        let directory = folder.appendingPathComponent("SellerProfitStudio", isDirectory: true)
        try? fileManager.createDirectory(at: directory, withIntermediateDirectories: true)
        fileURL = directory.appendingPathComponent("scenarios.json")
    }

    func load() -> [SavedScenario] {
        guard let data = try? Data(contentsOf: fileURL) else { return [] }
        return (try? JSONDecoder().decode([SavedScenario].self, from: data)) ?? []
    }

    func save(_ scenarios: [SavedScenario]) {
        guard let data = try? JSONEncoder().encode(scenarios) else { return }
        try? data.write(to: fileURL, options: [.atomic])
    }

    func loadAppearance() -> AppearanceMode {
        guard let raw = UserDefaults.standard.string(forKey: appearanceKey),
              let mode = AppearanceMode(rawValue: raw) else {
            return .system
        }
        return mode
    }

    func saveAppearance(_ mode: AppearanceMode) {
        UserDefaults.standard.set(mode.rawValue, forKey: appearanceKey)
    }

    func resetForUITesting() {
        try? FileManager.default.removeItem(at: fileURL)
        UserDefaults.standard.removeObject(forKey: appearanceKey)
    }
}
