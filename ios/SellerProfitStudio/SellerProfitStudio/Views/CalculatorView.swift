import SwiftUI
import UIKit

struct CalculatorView: View {
    @Environment(CalculatorViewModel.self) private var model
    @Environment(\.horizontalSizeClass) private var sizeClass

    var body: some View {
        @Bindable var model = model
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    header
                    SamplePresetBar(selected: model.selectedSample, onSelect: model.applySample)
                    PlatformPicker(platform: $model.input.platform, onSelect: model.selectPlatform)
                    Text(model.input.platform.feeNote)
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                        .padding(12)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(AppTheme.accentSoft, in: RoundedRectangle(cornerRadius: 12, style: .continuous))
                        .accessibilityIdentifier("platform.note")

                    if sizeClass == .regular {
                        HStack(alignment: .top, spacing: 16) {
                            inputs
                            results
                        }
                    } else {
                        inputs
                        results
                    }
                }
                .padding(16)
                .padding(.bottom, 88)
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle("Seller Profit Studio")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    appearanceMenu
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Save", systemImage: "square.and.arrow.down") {
                        model.prepareSave()
                    }
                    .accessibilityIdentifier("button.saveScenario")
                }
                ToolbarItemGroup(placement: .keyboard) {
                    Spacer()
                    Button("Done") {
                        UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
                    }
                }
            }
        }
    }

    private var header: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Li Pi Studio")
                .font(.caption.weight(.bold))
                .foregroundStyle(AppTheme.accent)
                .textCase(.uppercase)
            Text("See what you keep after costs, fees, ads, and returns.")
                .font(.title3.weight(.semibold))
            Text("The $24 soy candle sample matches the free web calculator. Every fee stays editable.")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
    }

    private var appearanceMenu: some View {
        Menu {
            ForEach(AppearanceMode.allCases) { mode in
                Button(mode.title) { model.setAppearance(mode) }
            }
        } label: {
            Image(systemName: "circle.lefthalf.filled")
        }
        .accessibilityIdentifier("menu.appearance")
        .accessibilityLabel("Appearance")
    }

    private var results: some View {
        let result = model.result
        let profitColor: Color = result.netProfitPerUnit > 0 ? AppTheme.good : (result.netProfitPerUnit < 0 ? AppTheme.bad : .primary)
        return VStack(alignment: .leading, spacing: 12) {
            Text("Results per unit")
                .font(.headline)
            MetricCard(
                title: "Net profit",
                value: Formatters.money(result.netProfitPerUnit),
                footnote: result.unitsPerOrder > 1
                    ? "Order of \(result.unitsPerOrder): \(Formatters.money(result.netProfitPerUnit * Double(result.unitsPerOrder))) total"
                    : "After costs, fees, ads, and returns",
                emphasis: true,
                valueColor: profitColor,
                identifier: "result.netProfit"
            )
            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                MetricCard(title: "Profit margin", value: Formatters.percent(result.margin), footnote: "Profit ÷ revenue", valueColor: profitColor, identifier: "result.margin")
                MetricCard(title: "Break-even ROAS", value: Formatters.roas(result.breakEvenROAS), footnote: "Revenue ÷ profit before ads", identifier: "result.roas")
                MetricCard(title: "Total fees", value: Formatters.money(result.feesPerUnit), footnote: "Marketplace + payment + listing", identifier: "result.fees")
                MetricCard(title: "Landed cost", value: Formatters.money(result.landedCostPerUnit), footnote: "Product, pack, labor, shipping", identifier: "result.landed")
                MetricCard(title: "ROI", value: Formatters.percent(result.roi), footnote: "Profit ÷ cash tied up", identifier: "result.roi")
                MetricCard(title: "Max CPA", value: Formatters.money(result.maxCPA), footnote: "Ad spend before a loss", identifier: "result.cpa")
            }
            HealthBanner(health: result.health)
            FeeBreakdownChart(result: result)
            breakdownTable(result)
        }
        .studioCard()
    }

    private var inputs: some View {
        @Bindable var model = model
        return VStack(alignment: .leading, spacing: 16) {
            Text("Your product")
                .font(.headline)

            VStack(alignment: .leading, spacing: 10) {
                Text("Price & order")
                    .font(.subheadline.weight(.bold))
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    CurrencyField(title: "Sale price", value: $model.input.itemPrice, identifier: "input.price", onEdit: model.markEdited)
                    CurrencyField(title: "Shipping charged to buyer", value: $model.input.shippingCharged, identifier: "input.shipCharge", onEdit: model.markEdited)
                    IntegerField(title: "Units per order", value: $model.input.unitsPerOrder, identifier: "input.qty", onEdit: model.markEdited)
                }
            }

            VStack(alignment: .leading, spacing: 10) {
                Text("Costs")
                    .font(.subheadline.weight(.bold))
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    CurrencyField(title: "COGS (product cost)", value: $model.input.productCost, identifier: "input.cogs", onEdit: model.markEdited)
                    CurrencyField(title: "Shipping / fulfillment", value: $model.input.shippingCost, identifier: "input.shipping", onEdit: model.markEdited)
                    CurrencyField(title: "Packaging", value: $model.input.packagingCost, identifier: "input.pack", onEdit: model.markEdited)
                    CurrencyField(title: "Other cost", value: $model.input.otherCost, identifier: "input.other", onEdit: model.markEdited)
                }
            }

            DisclosureGroup("Labor, inbound, and wage", isExpanded: $model.showMoreCosts) {
                VStack(spacing: 10) {
                    CurrencyField(title: "Inbound shipping & duties", value: $model.input.inboundCost, identifier: "input.inbound", onEdit: model.markEdited)
                    NumberField(title: "Minutes of your labor", value: $model.input.laborMinutes, identifier: "input.minutes", onEdit: model.markEdited)
                    CurrencyField(title: "Your hourly wage", value: $model.input.hourlyWage, identifier: "input.wage", onEdit: model.markEdited)
                }
                .padding(.top, 8)
            }

            VStack(alignment: .leading, spacing: 10) {
                Text("Ads & returns")
                    .font(.subheadline.weight(.bold))
                Picker("Ad input", selection: $model.input.adMode) {
                    ForEach(AdMode.allCases) { mode in
                        Text(mode.title).tag(mode)
                    }
                }
                .pickerStyle(.segmented)
                .accessibilityIdentifier("input.adMode")
                .onChange(of: model.input.adMode) { _, _ in model.markEdited() }

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    if model.input.adMode == .spend {
                        CurrencyField(title: "Ad spend per unit sold", value: $model.input.adSpend, identifier: "input.ads", onEdit: model.markEdited)
                    } else {
                        NumberField(title: "Target ROAS", value: $model.input.targetROAS, identifier: "input.roas", suffix: "x", onEdit: model.markEdited)
                    }
                    NumberField(title: "Returns", value: $model.input.returnsPercent, identifier: "input.returns", suffix: "%", onEdit: model.markEdited)
                }
                if model.input.adMode == .targetROAS {
                    Text("Ad spend becomes revenue ÷ target ROAS.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            }

            VStack(alignment: .leading, spacing: 10) {
                Text("Platform fees")
                    .font(.subheadline.weight(.bold))
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                    NumberField(title: "Marketplace / referral fee", value: $model.input.referralPercent, identifier: "input.refPct", suffix: "%", onEdit: model.markEdited)
                    NumberField(title: "Payment processing", value: $model.input.processingPercent, identifier: "input.procPct", suffix: "%", onEdit: model.markEdited)
                    CurrencyField(title: "Fixed fee per order", value: $model.input.processingFixed, identifier: "input.procFixed", onEdit: model.markEdited)
                    CurrencyField(title: "Listing / per-unit fee", value: $model.input.listingFee, identifier: "input.listing", onEdit: model.markEdited)
                }
                Toggle("Percentage fees also apply to shipping the buyer pays", isOn: $model.input.feesApplyToShipping)
                    .font(.subheadline)
                    .onChange(of: model.input.feesApplyToShipping) { _, _ in model.markEdited() }
            }

            DisclosureGroup("More fees", isExpanded: $model.showMoreFees) {
                VStack(alignment: .leading, spacing: 10) {
                    NumberField(title: "Other percentage fee", value: $model.input.extraPercent, identifier: "input.extraPct", suffix: "%", onEdit: model.markEdited)
                    NumberField(title: "Sales tax / VAT in the order total", value: $model.input.taxPercent, identifier: "input.taxPct", suffix: "%", onEdit: model.markEdited)
                    Toggle("Payment processing also applies to sales tax / VAT", isOn: $model.input.processingAppliesToTax)
                        .font(.subheadline)
                        .onChange(of: model.input.processingAppliesToTax) { _, _ in model.markEdited() }
                }
                .padding(.top, 8)
            }
        }
        .studioCard()
    }

    private func breakdownTable(_ result: ProfitResult) -> some View {
        VStack(spacing: 8) {
            row("Revenue per unit", Formatters.money(result.revenuePerUnit))
            row("Landed cost per unit", "−" + Formatters.money(result.landedCostPerUnit))
            row("Marketplace / referral fee", "−" + Formatters.money(result.referralFeePerUnit))
            row("Payment processing & fixed fees", "−" + Formatters.money(result.processingFeePerUnit))
            row("Listing / per-unit fee", "−" + Formatters.money(result.listingFeePerUnit))
            row("Other percentage fees", "−" + Formatters.money(result.extraFeePerUnit))
            row("Ad spend per unit", "−" + Formatters.money(result.adSpendPerUnit))
            if result.returnsImpactPerUnit > 0 {
                row("Expected returns impact", "−" + Formatters.money(result.returnsImpactPerUnit))
            }
            Divider()
            row("Net profit per unit", Formatters.money(result.netProfitPerUnit), bold: true)
            row("Break-even item price", result.breakEvenPrice.isFinite && result.breakEvenPrice >= 0 ? Formatters.money(result.breakEvenPrice) : "n/a")
        }
        .padding(.top, 4)
    }

    private func row(_ title: String, _ value: String, bold: Bool = false) -> some View {
        HStack {
            Text(title)
                .font(bold ? .subheadline.weight(.bold) : .subheadline)
            Spacer()
            Text(value)
                .font((bold ? Font.subheadline.weight(.bold) : Font.subheadline).monospacedDigit())
        }
    }
}
