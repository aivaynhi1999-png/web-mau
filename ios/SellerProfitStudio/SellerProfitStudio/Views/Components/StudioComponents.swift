import SwiftUI

struct PlatformPicker: View {
    @Binding var platform: Marketplace
    var onSelect: (Marketplace) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Platform fee preset")
                .font(.headline)
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
                ForEach(Marketplace.allCases) { item in
                    Button {
                        platform = item
                        onSelect(item)
                    } label: {
                        Label(item.shortName, systemImage: item.symbolName)
                            .font(.subheadline.weight(.semibold))
                            .frame(maxWidth: .infinity)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 10)
                            .background(platform == item ? AppTheme.accent : Color.primary.opacity(0.06), in: Capsule())
                            .foregroundStyle(platform == item ? Color.white : Color.primary)
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("platform.\(item.rawValue)")
                    .accessibilityAddTraits(platform == item ? .isSelected : [])
                }
            }
        }
    }
}

struct SamplePresetBar: View {
    var selected: SamplePreset?
    var onSelect: (SamplePreset) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Sample presets")
                .font(.headline)
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
                ForEach(SamplePreset.allCases) { preset in
                    Button {
                        onSelect(preset)
                    } label: {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(preset.title)
                                .font(.subheadline.weight(.semibold))
                            Text(preset.subtitle)
                                .font(.caption)
                                .opacity(0.8)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .background(selected == preset ? AppTheme.accentSoft : Color.primary.opacity(0.05), in: RoundedRectangle(cornerRadius: 14, style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: 14, style: .continuous)
                                .strokeBorder(selected == preset ? AppTheme.accent : Color.clear, lineWidth: 1.5)
                        )
                    }
                    .buttonStyle(.plain)
                    .accessibilityIdentifier("preset.\(preset.rawValue)")
                }
            }
        }
    }
}

struct MetricCard: View {
    var title: String
    var value: String
    var footnote: String
    var emphasis: Bool = false
    var valueColor: Color = .primary
    var identifier: String

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundStyle(.secondary)
            Text(value)
                .font(emphasis ? .system(size: 34, weight: .bold, design: .rounded) : .title2.weight(.bold))
                .foregroundStyle(valueColor)
                .minimumScaleFactor(0.7)
                .lineLimit(1)
                .accessibilityIdentifier(identifier)
            Text(footnote)
                .font(.caption2)
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(14)
        .background(emphasis ? AppTheme.accentSoft : Color.primary.opacity(0.04), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}

struct CurrencyField: View {
    var title: String
    var value: Binding<Double>
    var identifier: String
    var prefix: String = "$"
    var onEdit: () -> Void = {}

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundStyle(.secondary)
            HStack(spacing: 6) {
                Text(prefix)
                    .foregroundStyle(.secondary)
                TextField("0.00", value: value, format: .number.precision(.fractionLength(2)))
                    .keyboardType(.decimalPad)
                    .accessibilityIdentifier(identifier)
                    .accessibilityLabel(title)
                    .onChange(of: value.wrappedValue) { _, _ in onEdit() }
            }
            .padding(.horizontal, 10)
            .padding(.vertical, 9)
            .background(Color.primary.opacity(0.05), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
    }
}

struct NumberField: View {
    var title: String
    var value: Binding<Double>
    var identifier: String
    var suffix: String = ""
    var onEdit: () -> Void = {}

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundStyle(.secondary)
            HStack(spacing: 6) {
                TextField("0", value: value, format: .number.precision(.fractionLength(0...2)))
                    .keyboardType(.decimalPad)
                    .accessibilityIdentifier(identifier)
                    .accessibilityLabel(title)
                    .onChange(of: value.wrappedValue) { _, _ in onEdit() }
                if !suffix.isEmpty {
                    Text(suffix)
                        .foregroundStyle(.secondary)
                }
            }
            .padding(.horizontal, 10)
            .padding(.vertical, 9)
            .background(Color.primary.opacity(0.05), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
    }
}

struct IntegerField: View {
    var title: String
    var value: Binding<Int>
    var identifier: String
    var onEdit: () -> Void = {}

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(title)
                .font(.caption.weight(.semibold))
                .foregroundStyle(.secondary)
            TextField("1", value: value, format: .number)
                .keyboardType(.numberPad)
                .accessibilityIdentifier(identifier)
                .accessibilityLabel(title)
                .padding(.horizontal, 10)
                .padding(.vertical, 9)
                .background(Color.primary.opacity(0.05), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
                .onChange(of: value.wrappedValue) { _, _ in onEdit() }
        }
    }
}

struct FeeBreakdownChart: View {
    var result: ProfitResult

    private var slices: [BreakdownSlice] {
        var items: [BreakdownSlice] = [
            .init(id: "landed", title: "Landed cost", amount: result.landedCostPerUnit, color: AppTheme.landed),
            .init(id: "referral", title: "Marketplace fee", amount: result.referralFeePerUnit, color: AppTheme.referral),
            .init(id: "processing", title: "Payment fees", amount: result.processingFeePerUnit, color: AppTheme.processing),
            .init(id: "listing", title: "Listing fee", amount: result.listingFeePerUnit, color: AppTheme.listing),
            .init(id: "extra", title: "Other % fees", amount: result.extraFeePerUnit, color: AppTheme.extra),
            .init(id: "ads", title: "Ad spend", amount: result.adSpendPerUnit, color: AppTheme.ads),
            .init(id: "returns", title: "Returns", amount: result.returnsImpactPerUnit, color: AppTheme.returns)
        ]
        if result.netProfitPerUnit > 0 {
            items.append(.init(id: "profit", title: "Net profit", amount: result.netProfitPerUnit, color: AppTheme.profit))
        }
        return items.filter { $0.amount > 0.0001 }
    }

    private var total: Double {
        max(slices.reduce(0) { $0 + $1.amount }, 0.0001)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Where each sale goes")
                .font(.headline)
            GeometryReader { proxy in
                HStack(spacing: 2) {
                    ForEach(slices) { slice in
                        RoundedRectangle(cornerRadius: 4, style: .continuous)
                            .fill(slice.color)
                            .frame(width: max(proxy.size.width * slice.amount / total - 2, 3))
                    }
                }
            }
            .frame(height: 18)
            .accessibilityIdentifier("chart.breakdown")
            .accessibilityLabel("Fee breakdown chart")

            VStack(spacing: 8) {
                ForEach(slices) { slice in
                    HStack {
                        Circle()
                            .fill(slice.color)
                            .frame(width: 8, height: 8)
                        Text(slice.title)
                            .font(.subheadline)
                        Spacer()
                        Text(Formatters.money(slice.amount))
                            .font(.subheadline.monospacedDigit().weight(.semibold))
                    }
                }
                if result.netProfitPerUnit <= 0 {
                    HStack {
                        Circle()
                            .fill(AppTheme.bad)
                            .frame(width: 8, height: 8)
                        Text("Net profit")
                        Spacer()
                        Text(Formatters.money(result.netProfitPerUnit))
                            .font(.subheadline.monospacedDigit().weight(.semibold))
                            .foregroundStyle(AppTheme.bad)
                    }
                }
            }
        }
    }
}

private struct BreakdownSlice: Identifiable {
    var id: String
    var title: String
    var amount: Double
    var color: Color
}

struct HealthBanner: View {
    var health: ProfitHealth

    var body: some View {
        Text(health.message)
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(color)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(12)
            .background(color.opacity(0.12), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
            .accessibilityIdentifier("result.health")
    }

    private var color: Color {
        switch health {
        case .needsPrice, .thin: return AppTheme.warn
        case .loss: return AppTheme.bad
        case .healthy: return AppTheme.good
        }
    }
}
