import SwiftUI

struct ComparisonView: View {
    @Environment(CalculatorViewModel.self) private var model

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text("Same product costs, each platform’s fee preset. Ranked by net profit per unit.")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)

                    profitBars

                    ForEach(model.comparisons) { item in
                        comparisonCard(item)
                    }
                }
                .padding(16)
                .padding(.bottom, 88)
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle("Compare platforms")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private var profitBars: some View {
        let items = model.comparisons
        let maxAbs = max(items.map { abs($0.result.netProfitPerUnit) }.max() ?? 1, 0.01)
        return VStack(alignment: .leading, spacing: 12) {
            Text("Net profit by platform")
                .font(.headline)
            ForEach(items) { item in
                VStack(alignment: .leading, spacing: 4) {
                    HStack {
                        Text(item.platform.displayName)
                            .font(.subheadline.weight(.semibold))
                        Spacer()
                        Text(Formatters.money(item.result.netProfitPerUnit))
                            .font(.subheadline.monospacedDigit().weight(.semibold))
                            .foregroundStyle(item.result.netProfitPerUnit >= 0 ? AppTheme.good : AppTheme.bad)
                    }
                    GeometryReader { proxy in
                        let width = proxy.size.width * abs(item.result.netProfitPerUnit) / maxAbs
                        RoundedRectangle(cornerRadius: 6, style: .continuous)
                            .fill(item.platform == model.input.platform ? AppTheme.accent : AppTheme.accent.opacity(0.45))
                            .frame(width: max(width, 6), height: 12)
                    }
                    .frame(height: 12)
                }
            }
        }
        .studioCard()
        .accessibilityIdentifier("compare.chart")
    }

    private func comparisonCard(_ item: PlatformComparison) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Label(item.platform.displayName, systemImage: item.platform.symbolName)
                    .font(.headline)
                Spacer()
                if item.platform == model.input.platform {
                    Text("Selected")
                        .font(.caption.weight(.bold))
                        .padding(.horizontal, 8)
                        .padding(.vertical, 4)
                        .background(AppTheme.accentSoft, in: Capsule())
                }
            }
            HStack {
                metric("Profit", Formatters.money(item.result.netProfitPerUnit), item.result.netProfitPerUnit >= 0 ? AppTheme.good : AppTheme.bad)
                metric("Margin", Formatters.percent(item.result.margin), .primary)
                metric("Fees", Formatters.money(item.result.feesPerUnit), .primary)
                metric("BE ROAS", Formatters.roas(item.result.breakEvenROAS), .primary)
            }
            Button("Use \(item.platform.displayName) fees") {
                model.selectPlatform(item.platform)
            }
            .buttonStyle(.bordered)
            .accessibilityIdentifier("compare.use.\(item.platform.rawValue)")
        }
        .studioCard()
        .accessibilityIdentifier("compare.card.\(item.platform.rawValue)")
    }

    private func metric(_ title: String, _ value: String, _ color: Color) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.caption)
                .foregroundStyle(.secondary)
            Text(value)
                .font(.subheadline.weight(.bold).monospacedDigit())
                .foregroundStyle(color)
                .minimumScaleFactor(0.7)
                .lineLimit(1)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
