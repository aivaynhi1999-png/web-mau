package com.lipistudio.sellerprofitstudio.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Profit math matching en/calculator/index.html.
 *
 * When [CalculatorInput.returnsPct] is 0 and ads are entered as spend,
 * results match the web calculator exactly.
 *
 * Returns % is an Android planning extension: expected lost revenue
 * equal to returnsPct × revenue per unit. Ads can be entered as spend
 * or as a target ROAS (ad spend = revenue ÷ ROAS).
 */
object ProfitCalculator {

    fun calculate(raw: CalculatorInput): CalculatorResult {
        val qty = max(1, raw.unitsPerOrder)
        val price = positive(raw.itemPrice)
        val shipCh = positive(raw.shippingCharged)
        val order = price * qty + shipCh
        val tax = order * positive(raw.taxPct) / 100.0
        val shipBase = if (raw.feesApplyToShipping) shipCh else 0.0
        val refBase = price * qty + shipBase
        val procBase = price * qty + shipBase + if (raw.processingAppliesToTax) tax else 0.0

        val ref = refBase * positive(raw.referralFeePct) / 100.0
        val proc = procBase * positive(raw.processingFeePct) / 100.0 + positive(raw.fixedFeePerOrder)
        val list = positive(raw.listingFeePerUnit) * qty
        val extra = refBase * positive(raw.extraFeePct) / 100.0
        val fees = ref + proc + list + extra

        val labor = positive(raw.laborMinutes) / 60.0 * positive(raw.hourlyWage)
        val shipCost = positive(raw.shippingCost)
        val landedUnit = positive(raw.productCost) +
            positive(raw.inboundCost) +
            positive(raw.packagingCost) +
            labor +
            positive(raw.otherCost) +
            shipCost / qty
        val revUnit = order / qty
        val ads = resolvedAdSpend(raw, revUnit)
        val feesUnit = fees / qty
        val returnsRate = (positive(raw.returnsPct) / 100.0).coerceAtMost(0.95)
        val returnsReserve = revUnit * returnsRate
        val beforeAds = revUnit - landedUnit - feesUnit - returnsReserve
        val profit = beforeAds - ads
        val invested = landedUnit + feesUnit + ads + returnsReserve

        return CalculatorResult(
            qty = qty,
            revenuePerUnit = revUnit,
            landedCostPerUnit = landedUnit,
            laborCostPerUnit = labor,
            fees = FeeBreakdown(
                referral = ref / qty,
                processing = proc / qty,
                listing = list / qty,
                extra = extra / qty,
            ),
            feesPerUnit = feesUnit,
            adSpendPerUnit = ads,
            returnsReservePerUnit = returnsReserve,
            profitBeforeAds = beforeAds,
            netProfit = profit,
            margin = if (revUnit > 0.0) profit / revUnit else Double.NaN,
            roi = if (invested > 0.0) profit / invested else Double.NaN,
            breakEvenRoas = if (beforeAds > 0.0) revUnit / beforeAds else Double.NaN,
            maxCpa = beforeAds,
            breakEvenPrice = breakEvenPrice(raw, qty, shipCh, landedUnit, shipCost, ads, returnsRate),
            invested = invested,
        )
    }

    fun comparePlatforms(base: CalculatorInput): List<Pair<Platform, CalculatorResult>> =
        Platform.entries.map { platform ->
            platform to calculate(base.withPlatform(platform))
        }

    private fun resolvedAdSpend(raw: CalculatorInput, revUnit: Double): Double {
        return when (raw.adInputMode) {
            AdInputMode.SPEND -> positive(raw.adSpendPerUnit)
            AdInputMode.ROAS -> {
                val roas = positive(raw.adRoas)
                if (roas > 0.0 && revUnit > 0.0) revUnit / roas else 0.0
            }
        }
    }

    /**
     * Solve profit = 0 for item price, matching the web calculator when
     * returns are 0. Returns reduce kept revenue, so the same algebra
     * uses a keep-rate on the price and shipping terms.
     */
    private fun breakEvenPrice(
        raw: CalculatorInput,
        qty: Int,
        shipCh: Double,
        landedUnit: Double,
        shipCost: Double,
        ads: Double,
        returnsRate: Double,
    ): Double {
        val keep = 1.0 - returnsRate
        if (keep <= 0.0) return Double.NaN

        val pRef = positive(raw.referralFeePct) / 100.0
        val pProc = positive(raw.processingFeePct) / 100.0
        val pExtra = positive(raw.extraFeePct) / 100.0
        val t = positive(raw.taxPct) / 100.0
        val shipBaseU = (if (raw.feesApplyToShipping) shipCh else 0.0) / qty
        val shipU = shipCh / qty
        val fixedU = (positive(raw.fixedFeePerOrder) + shipCost) / qty + positive(raw.listingFeePerUnit)
        val fixedCosts = landedUnit - shipCost / qty + fixedU + ads
        val procTaxFactor = if (raw.processingAppliesToTax) t else 0.0

        // revenue kept = keep * (price + shipU)
        // fees still follow the web bases (returns reserve is lost revenue only)
        val coef = keep - pRef - pExtra - pProc * (1.0 + procTaxFactor)
        val konst = fixedCosts - keep * shipU +
            (pRef + pExtra) * shipBaseU +
            pProc * (shipBaseU + procTaxFactor * shipU)
        return if (coef > 0.0) konst / coef else Double.NaN
    }

    /** Same sanitizing rule as the web calculator: non-finite or ≤ 0 becomes 0. */
    fun positive(value: Double): Double =
        if (value.isFinite() && value > 0.0) value else 0.0

    fun parseQty(value: Double): Int {
        val n = positive(value)
        return max(1, n.roundToInt().takeIf { it > 0 } ?: 1)
    }
}
