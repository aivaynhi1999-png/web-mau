package com.lipistudio.sellerprofitstudio

import com.lipistudio.sellerprofitstudio.data.AdInputMode
import com.lipistudio.sellerprofitstudio.data.CalculatorInput
import com.lipistudio.sellerprofitstudio.data.Platform
import com.lipistudio.sellerprofitstudio.data.ProfitCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfitCalculatorTest {

    private val delta = 0.0001

    @Test
    fun soyCandleEtsyMatchesWebCalculator() {
        val result = ProfitCalculator.calculate(CalculatorInput.soyCandle(Platform.ETSY))

        assertEquals(24.00, result.revenuePerUnit, delta)
        assertEquals(7.50, result.laborCostPerUnit, delta)
        assertEquals(18.85, result.landedCostPerUnit, delta)
        assertEquals(1.56, result.fees.referral, delta)
        assertEquals(0.97, result.fees.processing, delta)
        assertEquals(0.20, result.fees.listing, delta)
        assertEquals(0.00, result.fees.extra, delta)
        assertEquals(2.73, result.feesPerUnit, delta)
        assertEquals(2.42, result.netProfit, delta)
        assertEquals(2.42 / 24.00, result.margin, delta)
        assertEquals(24.00 / 2.42, result.breakEvenRoas, delta)
        assertEquals(2.42, result.maxCpa, delta)
        assertEquals(19.30 / 0.905, result.breakEvenPrice, delta)
        assertTrue(result.isThinMargin)
    }

    @Test
    fun soyCandleAmazonMatchesWebFees() {
        val result = ProfitCalculator.calculate(CalculatorInput.soyCandle(Platform.AMAZON))

        assertEquals(3.60, result.fees.referral, delta)
        assertEquals(0.00, result.fees.processing, delta)
        assertEquals(0.00, result.fees.listing, delta)
        assertEquals(3.60, result.feesPerUnit, delta)
        assertEquals(18.85, result.landedCostPerUnit, delta)
        assertEquals(1.55, result.netProfit, delta)
        assertEquals(1.55 / 24.00, result.margin, delta)
        assertEquals(24.00 / 1.55, result.breakEvenRoas, delta)
    }

    @Test
    fun soyCandleShopifyMatchesWebFees() {
        val result = ProfitCalculator.calculate(CalculatorInput.soyCandle(Platform.SHOPIFY))

        assertEquals(0.00, result.fees.referral, delta)
        assertEquals(0.996, result.fees.processing, delta)
        assertEquals(0.00, result.fees.listing, delta)
        assertEquals(0.996, result.feesPerUnit, delta)
        assertEquals(4.154, result.netProfit, delta)
        assertEquals(4.154 / 24.00, result.margin, delta)
        assertEquals(24.00 / 4.154, result.breakEvenRoas, delta)
    }

    @Test
    fun soyCandleTikTokMatchesWebFees() {
        val result = ProfitCalculator.calculate(CalculatorInput.soyCandle(Platform.TIKTOK))

        assertEquals(1.44, result.fees.referral, delta)
        assertEquals(0.00, result.fees.processing, delta)
        assertEquals(0.00, result.fees.listing, delta)
        assertEquals(1.44, result.feesPerUnit, delta)
        assertEquals(3.71, result.netProfit, delta)
        assertEquals(3.71 / 24.00, result.margin, delta)
        assertEquals(24.00 / 3.71, result.breakEvenRoas, delta)
    }

    @Test
    fun percentageFeesApplyToShippingWhenEnabled() {
        val input = CalculatorInput.soyCandle(Platform.ETSY).copy(shippingCharged = 5.00)
        val result = ProfitCalculator.calculate(input)

        // Order revenue = 24 + 5 = 29. Referral 6.5% of 29, processing 3% of 29 + 0.25
        assertEquals(29.00, result.revenuePerUnit, delta)
        assertEquals(1.885, result.fees.referral, delta)
        assertEquals(1.12, result.fees.processing, delta)
        assertEquals(0.20, result.fees.listing, delta)
    }

    @Test
    fun percentageFeesSkipShippingWhenDisabled() {
        val input = CalculatorInput.soyCandle(Platform.ETSY).copy(
            shippingCharged = 5.00,
            feesApplyToShipping = false,
        )
        val result = ProfitCalculator.calculate(input)

        assertEquals(29.00, result.revenuePerUnit, delta)
        assertEquals(1.56, result.fees.referral, delta)
        assertEquals(0.97, result.fees.processing, delta)
    }

    @Test
    fun multiUnitOrderSplitsFixedFees() {
        val input = CalculatorInput.soyCandle(Platform.ETSY).copy(unitsPerOrder = 2)
        val result = ProfitCalculator.calculate(input)

        // Revenue per unit stays 24 when buyer shipping is 0.
        // Fixed processing 0.25 and shipping 5.40 split across 2 units.
        // Listing stays 0.20 per unit. Labor and product stay per unit.
        assertEquals(24.00, result.revenuePerUnit, delta)
        assertEquals(4.80 + 0.85 + 7.50 + 0.30 + 5.40 / 2.0, result.landedCostPerUnit, delta)
        assertEquals(0.20, result.fees.listing, delta)
        assertEquals((0.25 / 2.0) + 24.00 * 0.03, result.fees.processing, delta)
    }

    @Test
    fun adSpendReducesNetProfitAndDoesNotChangeBreakEvenRoas() {
        val noAds = ProfitCalculator.calculate(CalculatorInput.soyCandle())
        val withAds = ProfitCalculator.calculate(
            CalculatorInput.soyCandle().copy(adSpendPerUnit = 1.00),
        )

        assertEquals(noAds.netProfit - 1.00, withAds.netProfit, delta)
        assertEquals(noAds.breakEvenRoas, withAds.breakEvenRoas, delta)
        assertEquals(1.00, withAds.adSpendPerUnit, delta)
    }

    @Test
    fun targetRoasConvertsToAdSpend() {
        val input = CalculatorInput.soyCandle().copy(
            adInputMode = AdInputMode.ROAS,
            adRoas = 4.0,
        )
        val result = ProfitCalculator.calculate(input)

        assertEquals(6.00, result.adSpendPerUnit, delta)
        assertEquals(2.42 - 6.00, result.netProfit, delta)
    }

    @Test
    fun returnsPercentReducesExpectedProfitByLostRevenue() {
        val input = CalculatorInput.soyCandle().copy(returnsPct = 10.0)
        val result = ProfitCalculator.calculate(input)

        assertEquals(2.40, result.returnsReservePerUnit, delta)
        assertEquals(2.42 - 2.40, result.netProfit, delta)
    }

    @Test
    fun zeroAndNegativeInputsAreTreatedAsZeroLikeTheWebCalculator() {
        val input = CalculatorInput.soyCandle().copy(
            itemPrice = -5.0,
            productCost = Double.NaN,
            shippingCost = -1.0,
        )
        val result = ProfitCalculator.calculate(input)

        assertEquals(0.0, result.revenuePerUnit, delta)
        assertEquals(7.50 + 0.85 + 0.30, result.landedCostPerUnit, delta)
    }

    @Test
    fun comparisonUsesEachPlatformPresetOnTheSameProduct() {
        val rows = ProfitCalculator.comparePlatforms(CalculatorInput.soyCandle())
        assertEquals(4, rows.size)
        assertEquals(
            listOf(Platform.ETSY, Platform.AMAZON, Platform.SHOPIFY, Platform.TIKTOK),
            rows.map { it.first },
        )
        assertEquals(2.42, rows.first { it.first == Platform.ETSY }.second.netProfit, delta)
        assertEquals(1.55, rows.first { it.first == Platform.AMAZON }.second.netProfit, delta)
        assertEquals(4.154, rows.first { it.first == Platform.SHOPIFY }.second.netProfit, delta)
        assertEquals(3.71, rows.first { it.first == Platform.TIKTOK }.second.netProfit, delta)
    }

    @Test
    fun extraPercentageFeeAndTaxFollowWebBases() {
        val input = CalculatorInput.soyCandle().copy(
            extraFeePct = 12.0,
            taxPct = 8.0,
            processingAppliesToTax = true,
        )
        val result = ProfitCalculator.calculate(input)

        val tax = 24.00 * 0.08
        assertEquals(24.00 * 0.12, result.fees.extra, delta)
        assertEquals((24.00 + tax) * 0.03 + 0.25, result.fees.processing, delta)
    }

    @Test
    fun platformPresetsMatchWebStartingRates() {
        assertEquals(6.5, Platform.ETSY.referralFeePct, delta)
        assertEquals(3.0, Platform.ETSY.processingFeePct, delta)
        assertEquals(0.25, Platform.ETSY.fixedFeePerOrder, delta)
        assertEquals(0.20, Platform.ETSY.listingFeePerUnit, delta)

        assertEquals(15.0, Platform.AMAZON.referralFeePct, delta)
        assertEquals(0.0, Platform.AMAZON.processingFeePct, delta)

        assertEquals(0.0, Platform.SHOPIFY.referralFeePct, delta)
        assertEquals(2.9, Platform.SHOPIFY.processingFeePct, delta)
        assertEquals(0.30, Platform.SHOPIFY.fixedFeePerOrder, delta)

        assertEquals(6.0, Platform.TIKTOK.referralFeePct, delta)
        assertEquals(0.0, Platform.TIKTOK.processingFeePct, delta)
    }
}
