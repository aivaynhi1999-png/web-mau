import Foundation

struct CalculatorInput: Equatable, Codable, Hashable {
    var platform: Marketplace
    var itemPrice: Double
    var shippingCharged: Double
    var unitsPerOrder: Int
    var productCost: Double
    var inboundCost: Double
    var packagingCost: Double
    var laborMinutes: Double
    var hourlyWage: Double
    var shippingCost: Double
    var otherCost: Double
    var adMode: AdMode
    var adSpend: Double
    var targetROAS: Double
    var returnsPercent: Double
    var referralPercent: Double
    var processingPercent: Double
    var processingFixed: Double
    var listingFee: Double
    var extraPercent: Double
    var taxPercent: Double
    var feesApplyToShipping: Bool
    var processingAppliesToTax: Bool

    static let soyCandleEtsy = SamplePreset.soyCandle.input(platform: .etsy)

    func sanitized() -> CalculatorInput {
        var copy = self
        copy.itemPrice = ProfitEngine.positive(itemPrice)
        copy.shippingCharged = ProfitEngine.positive(shippingCharged)
        copy.unitsPerOrder = max(1, unitsPerOrder)
        copy.productCost = ProfitEngine.positive(productCost)
        copy.inboundCost = ProfitEngine.positive(inboundCost)
        copy.packagingCost = ProfitEngine.positive(packagingCost)
        copy.laborMinutes = ProfitEngine.positive(laborMinutes)
        copy.hourlyWage = ProfitEngine.positive(hourlyWage)
        copy.shippingCost = ProfitEngine.positive(shippingCost)
        copy.otherCost = ProfitEngine.positive(otherCost)
        copy.adSpend = ProfitEngine.positive(adSpend)
        copy.targetROAS = ProfitEngine.positive(targetROAS)
        copy.returnsPercent = min(max(ProfitEngine.positive(returnsPercent), 0), 100)
        copy.referralPercent = ProfitEngine.positive(referralPercent)
        copy.processingPercent = ProfitEngine.positive(processingPercent)
        copy.processingFixed = ProfitEngine.positive(processingFixed)
        copy.listingFee = ProfitEngine.positive(listingFee)
        copy.extraPercent = ProfitEngine.positive(extraPercent)
        copy.taxPercent = ProfitEngine.positive(taxPercent)
        return copy
    }

    mutating func applyPlatformFees(_ platform: Marketplace) {
        self.platform = platform
        let fees = platform.fees
        referralPercent = fees.referralPercent
        processingPercent = fees.processingPercent
        processingFixed = fees.processingFixed
        listingFee = fees.listingFee
        feesApplyToShipping = fees.feesApplyToShipping
        extraPercent = 0
    }

    mutating func apply(_ preset: SamplePreset, keepingPlatform: Bool = true) {
        let platformToKeep = platform
        self = preset.input(platform: keepingPlatform ? platformToKeep : preset.defaultPlatform)
        if keepingPlatform {
            applyPlatformFees(platformToKeep)
        }
    }
}

struct ProfitResult: Equatable {
    var unitsPerOrder: Int
    var revenuePerUnit: Double
    var landedCostPerUnit: Double
    var laborCostPerUnit: Double
    var referralFeePerUnit: Double
    var processingFeePerUnit: Double
    var listingFeePerUnit: Double
    var extraFeePerUnit: Double
    var feesPerUnit: Double
    var adSpendPerUnit: Double
    var profitBeforeAds: Double
    var profitBeforeReturns: Double
    var returnsImpactPerUnit: Double
    var netProfitPerUnit: Double
    var investedPerUnit: Double
    var margin: Double
    var roi: Double
    var breakEvenROAS: Double
    var actualROAS: Double
    var maxCPA: Double
    var breakEvenPrice: Double

    var health: ProfitHealth {
        if revenuePerUnit <= 0 { return .needsPrice }
        if netProfitPerUnit < 0 { return .loss }
        if margin < 0.15 { return .thin }
        return .healthy
    }
}

enum ProfitHealth: Equatable {
    case needsPrice
    case loss
    case thin
    case healthy

    var message: String {
        switch self {
        case .needsPrice:
            return "Enter an item price to see results."
        case .loss:
            return "This sale loses money. Raise the price, cut costs, or lower fees and ads."
        case .thin:
            return "Thin margin: under 15%. Small fee or cost changes could turn this into a loss."
        case .healthy:
            return "This sale is profitable with the numbers entered."
        }
    }
}

struct PlatformComparison: Identifiable, Equatable {
    var platform: Marketplace
    var result: ProfitResult
    var id: String { platform.id }
}

struct SavedScenario: Identifiable, Equatable, Codable, Hashable {
    var id: UUID
    var name: String
    var createdAt: Date
    var input: CalculatorInput

    init(id: UUID = UUID(), name: String, createdAt: Date = Date(), input: CalculatorInput) {
        self.id = id
        self.name = name
        self.createdAt = createdAt
        self.input = input
    }
}
