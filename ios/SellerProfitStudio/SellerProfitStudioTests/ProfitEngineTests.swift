import XCTest
@testable import SellerProfitStudio

final class ProfitEngineTests: XCTestCase {
    func testSoyCandleMatchesWebCalculatorOnEtsy() {
        let result = ProfitEngine.calculate(.soyCandleEtsy)
        assertSoyCandleCore(result, referral: 1.56, processing: 0.97, listing: 0.20, fees: 2.73, profit: 2.42, breakEvenROAS: 9.917355, breakEvenPrice: 21.325967)
        XCTAssertEqual(result.margin, 2.42 / 24.0, accuracy: 0.0000001)
        XCTAssertEqual(result.roi, 2.42 / (18.85 + 2.73), accuracy: 0.0000001)
        XCTAssertEqual(result.health, .thin)
    }

    func testSoyCandleAmazonFeesAndProfit() {
        var input = CalculatorInput.soyCandleEtsy
        input.applyPlatformFees(.amazon)
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(input.referralPercent, 15)
        XCTAssertEqual(input.processingPercent, 0)
        XCTAssertEqual(input.processingFixed, 0)
        XCTAssertEqual(input.listingFee, 0)
        assertSoyCandleCore(result, referral: 3.60, processing: 0, listing: 0, fees: 3.60, profit: 1.55, breakEvenROAS: 15.483871, breakEvenPrice: 22.176471)
        XCTAssertEqual(result.health, .thin)
    }

    func testSoyCandleShopifyFeesAndProfit() {
        var input = CalculatorInput.soyCandleEtsy
        input.applyPlatformFees(.shopify)
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(input.referralPercent, 0)
        XCTAssertEqual(input.processingPercent, 2.9)
        XCTAssertEqual(input.processingFixed, 0.30)
        XCTAssertEqual(input.listingFee, 0)
        assertSoyCandleCore(result, referral: 0, processing: 0.996, listing: 0, fees: 0.996, profit: 4.154, breakEvenROAS: 5.777564, breakEvenPrice: 19.721936)
        XCTAssertEqual(result.margin, 4.154 / 24.0, accuracy: 0.0000001)
        XCTAssertEqual(result.health, .healthy)
    }

    func testSoyCandleTikTokFeesAndProfit() {
        var input = CalculatorInput.soyCandleEtsy
        input.applyPlatformFees(.tiktok)
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(input.referralPercent, 6)
        XCTAssertEqual(input.processingPercent, 0)
        XCTAssertEqual(input.processingFixed, 0)
        XCTAssertEqual(input.listingFee, 0)
        assertSoyCandleCore(result, referral: 1.44, processing: 0, listing: 0, fees: 1.44, profit: 3.71, breakEvenROAS: 6.469003, breakEvenPrice: 20.053191)
        XCTAssertEqual(result.health, .healthy)
    }

    func testAllFourPlatformsShareSoyCandleLandedCost() {
        for platform in Marketplace.allCases {
            var input = CalculatorInput.soyCandleEtsy
            input.applyPlatformFees(platform)
            let result = ProfitEngine.calculate(input)
            XCTAssertEqual(result.landedCostPerUnit, 18.85, accuracy: 0.0000001, "\(platform)")
            XCTAssertEqual(result.laborCostPerUnit, 7.50, accuracy: 0.0000001, "\(platform)")
            XCTAssertEqual(result.revenuePerUnit, 24.00, accuracy: 0.0000001, "\(platform)")
            XCTAssertEqual(result.adSpendPerUnit, 0, accuracy: 0.0000001, "\(platform)")
            XCTAssertEqual(result.returnsImpactPerUnit, 0, accuracy: 0.0000001, "\(platform)")
        }
    }

    func testPlatformComparisonRanksShopifyHighestForSoyCandle() {
        let ranked = ProfitEngine.comparePlatforms(using: .soyCandleEtsy)
        XCTAssertEqual(ranked.map(\.platform), [.shopify, .tiktok, .etsy, .amazon])
        XCTAssertEqual(ranked[0].result.netProfitPerUnit, 4.154, accuracy: 0.0000001)
        XCTAssertEqual(ranked[3].result.netProfitPerUnit, 1.55, accuracy: 0.0000001)
    }

    func testFeesApplyToBuyerPaidShipping() {
        var input = CalculatorInput.soyCandleEtsy
        input.shippingCharged = 5
        input.feesApplyToShipping = true
        let withShip = ProfitEngine.calculate(input)
        // Etsy: 6.5% of (24+5) = 1.885; processing 3% of 29 + 0.25 = 1.12; listing 0.20
        XCTAssertEqual(withShip.referralFeePerUnit, 1.885, accuracy: 0.0000001)
        XCTAssertEqual(withShip.processingFeePerUnit, 1.12, accuracy: 0.0000001)
        XCTAssertEqual(withShip.revenuePerUnit, 29, accuracy: 0.0000001)

        input.feesApplyToShipping = false
        let withoutShip = ProfitEngine.calculate(input)
        XCTAssertEqual(withoutShip.referralFeePerUnit, 1.56, accuracy: 0.0000001)
        XCTAssertEqual(withoutShip.processingFeePerUnit, 0.97, accuracy: 0.0000001)
    }

    func testAdSpendReducesProfitAndDoesNotChangeBreakEvenROASInputs() {
        var input = CalculatorInput.soyCandleEtsy
        let baseline = ProfitEngine.calculate(input)
        input.adSpend = 1.00
        let withAds = ProfitEngine.calculate(input)
        XCTAssertEqual(withAds.netProfitPerUnit, baseline.netProfitPerUnit - 1.00, accuracy: 0.0000001)
        XCTAssertEqual(withAds.breakEvenROAS, baseline.breakEvenROAS, accuracy: 0.0000001)
        XCTAssertEqual(withAds.maxCPA, 2.42, accuracy: 0.0000001)
    }

    func testTargetROASConvertsToAdSpend() {
        var input = CalculatorInput.soyCandleEtsy
        input.adMode = .targetROAS
        input.targetROAS = 4
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(result.adSpendPerUnit, 6.00, accuracy: 0.0000001)
        XCTAssertEqual(result.netProfitPerUnit, 2.42 - 6.00, accuracy: 0.0000001)
        XCTAssertEqual(result.actualROAS, 4.00, accuracy: 0.0000001)
        XCTAssertEqual(result.health, .loss)
    }

    func testZeroReturnsLeavesWebMathUnchanged() {
        var input = CalculatorInput.soyCandleEtsy
        input.returnsPercent = 0
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(result.returnsImpactPerUnit, 0, accuracy: 0.0000001)
        XCTAssertEqual(result.netProfitPerUnit, result.profitBeforeReturns, accuracy: 0.0000001)
        XCTAssertEqual(result.netProfitPerUnit, 2.42, accuracy: 0.0000001)
    }

    func testReturnsReduceExpectedProfit() {
        var input = CalculatorInput.soyCandleEtsy
        input.returnsPercent = 10
        let result = ProfitEngine.calculate(input)
        // Unrecoverable on return: landed 18.85 - product 4.80 + listing 0.20 + ads 0 = 14.25
        // Profit if returned = -14.25
        // Expected profit = 0.9 * 2.42 + 0.1 * (-14.25) = 2.178 - 1.425 = 0.753
        XCTAssertEqual(result.profitBeforeReturns, 2.42, accuracy: 0.0000001)
        XCTAssertEqual(result.netProfitPerUnit, 0.753, accuracy: 0.0000001)
        XCTAssertEqual(result.returnsImpactPerUnit, 2.42 - 0.753, accuracy: 0.0000001)
    }

    func testNegativeAndInvalidInputsClampToZeroLikeTheWebCalculator() {
        var input = CalculatorInput.soyCandleEtsy
        input.itemPrice = -10
        input.productCost = -4
        input.unitsPerOrder = 0
        let result = ProfitEngine.calculate(input)
        XCTAssertEqual(result.revenuePerUnit, 0, accuracy: 0.0000001)
        XCTAssertEqual(result.health, .needsPrice)
        XCTAssertEqual(ProfitEngine.positive(.nan), 0)
        XCTAssertEqual(ProfitEngine.positive(.infinity), 0)
    }

    func testMultiUnitOrderSplitsFixedFees() {
        var input = CalculatorInput.soyCandleEtsy
        input.unitsPerOrder = 2
        let result = ProfitEngine.calculate(input)
        // Order revenue 48, shipping cost 5.40 split across 2 units.
        XCTAssertEqual(result.revenuePerUnit, 24, accuracy: 0.0000001)
        XCTAssertEqual(result.landedCostPerUnit, 4.80 + 0.85 + 7.50 + 0.30 + 5.40 / 2, accuracy: 0.0000001)
        XCTAssertEqual(result.processingFeePerUnit, (48 * 0.03 + 0.25) / 2, accuracy: 0.0000001)
        XCTAssertEqual(result.listingFeePerUnit, 0.20, accuracy: 0.0000001)
    }

    func testOffsiteAdsAndTaxMatchWebFormula() {
        var input = CalculatorInput.soyCandleEtsy
        input.extraPercent = 15
        input.taxPercent = 8
        input.processingAppliesToTax = true
        let result = ProfitEngine.calculate(input)
        let tax = 24 * 0.08
        XCTAssertEqual(result.extraFeePerUnit, 24 * 0.15, accuracy: 0.0000001)
        XCTAssertEqual(result.processingFeePerUnit, (24 + tax) * 0.03 + 0.25, accuracy: 0.0000001)
        XCTAssertEqual(result.referralFeePerUnit, 1.56, accuracy: 0.0000001)
    }

    func testBreakEvenPriceProducesNearZeroProfitOnEtsy() {
        let input = CalculatorInput.soyCandleEtsy
        let baseline = ProfitEngine.calculate(input)
        var atBreakEven = input
        atBreakEven.itemPrice = baseline.breakEvenPrice
        let result = ProfitEngine.calculate(atBreakEven)
        XCTAssertEqual(result.netProfitPerUnit, 0, accuracy: 0.0001)
    }

    private func assertSoyCandleCore(
        _ result: ProfitResult,
        referral: Double,
        processing: Double,
        listing: Double,
        fees: Double,
        profit: Double,
        breakEvenROAS: Double,
        breakEvenPrice: Double,
        file: StaticString = #filePath,
        line: UInt = #line
    ) {
        XCTAssertEqual(result.referralFeePerUnit, referral, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.processingFeePerUnit, processing, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.listingFeePerUnit, listing, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.feesPerUnit, fees, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.netProfitPerUnit, profit, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.profitBeforeAds, profit, accuracy: 0.0000001, file: file, line: line)
        XCTAssertEqual(result.breakEvenROAS, breakEvenROAS, accuracy: 0.000001, file: file, line: line)
        XCTAssertEqual(result.breakEvenPrice, breakEvenPrice, accuracy: 0.000001, file: file, line: line)
        XCTAssertEqual(result.maxCPA, profit, accuracy: 0.0000001, file: file, line: line)
    }
}
