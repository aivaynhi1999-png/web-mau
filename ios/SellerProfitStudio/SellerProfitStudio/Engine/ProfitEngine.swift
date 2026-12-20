import Foundation

/// Pure profit math ported from the Li Pi Studio web calculator at `en/calculator/`.
/// Inputs that are not finite or are `<= 0` are treated as `0`, matching the web `num()` helper.
enum ProfitEngine {
    static func positive(_ value: Double) -> Double {
        value.isFinite && value > 0 ? value : 0
    }

    static func calculate(_ raw: CalculatorInput) -> ProfitResult {
        let input = raw.sanitized()
        let qty = Double(input.unitsPerOrder)
        let price = input.itemPrice
        let shipCharged = input.shippingCharged
        let order = price * qty + shipCharged
        let tax = order * input.taxPercent / 100
        let shipBase = input.feesApplyToShipping ? shipCharged : 0
        let refBase = price * qty + shipBase
        let procBase = price * qty + shipBase + (input.processingAppliesToTax ? tax : 0)

        let referralFee = refBase * input.referralPercent / 100
        let processingFee = procBase * input.processingPercent / 100 + input.processingFixed
        let listingFee = input.listingFee * qty
        let extraFee = refBase * input.extraPercent / 100
        let fees = referralFee + processingFee + listingFee + extraFee

        let labor = input.laborMinutes / 60 * input.hourlyWage
        let landedUnit = input.productCost
            + input.inboundCost
            + input.packagingCost
            + labor
            + input.otherCost
            + input.shippingCost / qty
        let revenueUnit = order / qty
        let adSpendUnit = resolvedAdSpend(for: input, revenueUnit: revenueUnit)
        let feesUnit = fees / qty
        let profitBeforeAds = revenueUnit - landedUnit - feesUnit
        let profitBeforeReturns = profitBeforeAds - adSpendUnit
        let invested = landedUnit + feesUnit + adSpendUnit

        let returnsRate = min(max(input.returnsPercent, 0), 100) / 100
        let returnsImpact = expectedReturnsImpact(
            returnsRate: returnsRate,
            landedUnit: landedUnit,
            productCost: input.productCost,
            listingFeeUnit: listingFee / qty,
            adSpendUnit: adSpendUnit,
            profitBeforeReturns: profitBeforeReturns
        )
        let netProfit = profitBeforeReturns - returnsImpact
        let margin = revenueUnit > 0 ? netProfit / revenueUnit : .nan
        let roi = invested > 0 ? netProfit / invested : .nan
        let breakEvenROAS = profitBeforeAds > 0 ? revenueUnit / profitBeforeAds : .nan
        let actualROAS = adSpendUnit > 0 ? revenueUnit / adSpendUnit : .nan
        let breakEvenPrice = breakEvenItemPrice(input: input, landedUnit: landedUnit, adSpendUnit: adSpendUnit, qty: qty)

        return ProfitResult(
            unitsPerOrder: input.unitsPerOrder,
            revenuePerUnit: revenueUnit,
            landedCostPerUnit: landedUnit,
            laborCostPerUnit: labor,
            referralFeePerUnit: referralFee / qty,
            processingFeePerUnit: processingFee / qty,
            listingFeePerUnit: listingFee / qty,
            extraFeePerUnit: extraFee / qty,
            feesPerUnit: feesUnit,
            adSpendPerUnit: adSpendUnit,
            profitBeforeAds: profitBeforeAds,
            profitBeforeReturns: profitBeforeReturns,
            returnsImpactPerUnit: returnsImpact,
            netProfitPerUnit: netProfit,
            investedPerUnit: invested,
            margin: margin,
            roi: roi,
            breakEvenROAS: breakEvenROAS,
            actualROAS: actualROAS,
            maxCPA: profitBeforeAds,
            breakEvenPrice: breakEvenPrice
        )
    }

    static func comparePlatforms(using input: CalculatorInput) -> [PlatformComparison] {
        Marketplace.allCases.map { platform in
            var copy = input
            copy.applyPlatformFees(platform)
            return PlatformComparison(platform: platform, result: calculate(copy))
        }
        .sorted { $0.result.netProfitPerUnit > $1.result.netProfitPerUnit }
    }

    private static func resolvedAdSpend(for input: CalculatorInput, revenueUnit: Double) -> Double {
        switch input.adMode {
        case .spend:
            return input.adSpend
        case .targetROAS:
            guard input.targetROAS > 0, revenueUnit > 0 else { return 0 }
            return revenueUnit / input.targetROAS
        }
    }

    /// When `returnsPercent` is 0 this is a no-op, so results match the web calculator exactly.
    /// A returned unit loses revenue. Percentage marketplace and processing fees are treated as
    /// refunded; listing fees and ads stay spent. Product cost is recovered on restock; packaging,
    /// inbound, labor, shipping, and other costs are not.
    private static func expectedReturnsImpact(
        returnsRate: Double,
        landedUnit: Double,
        productCost: Double,
        listingFeeUnit: Double,
        adSpendUnit: Double,
        profitBeforeReturns: Double
    ) -> Double {
        guard returnsRate > 0 else { return 0 }
        let unrecoverableOnReturn = (landedUnit - productCost) + listingFeeUnit + adSpendUnit
        let profitIfReturned = -unrecoverableOnReturn
        let expectedProfit = (1 - returnsRate) * profitBeforeReturns + returnsRate * profitIfReturned
        return profitBeforeReturns - expectedProfit
    }

    private static func breakEvenItemPrice(
        input: CalculatorInput,
        landedUnit: Double,
        adSpendUnit: Double,
        qty: Double
    ) -> Double {
        let pRef = input.referralPercent / 100
        let pProc = input.processingPercent / 100
        let pExtra = input.extraPercent / 100
        let taxRate = input.taxPercent / 100
        let shipBaseUnit = (input.feesApplyToShipping ? input.shippingCharged : 0) / qty
        let shipUnit = input.shippingCharged / qty
        let fixedUnit = (input.processingFixed + input.shippingCost) / qty + input.listingFee
        let fixedCosts = landedUnit - input.shippingCost / qty + fixedUnit + adSpendUnit
        let procTaxFactor = input.processingAppliesToTax ? taxRate : 0
        let coefficient = 1 - pRef - pExtra - pProc * (1 + procTaxFactor)
        let constant = fixedCosts - shipUnit
            + (pRef + pExtra) * shipBaseUnit
            + pProc * (shipBaseUnit + procTaxFactor * shipUnit)
        guard coefficient > 0 else { return .nan }
        return constant / coefficient
    }
}
