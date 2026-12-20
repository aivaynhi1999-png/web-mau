package com.lipistudio.sellerprofitstudio.data

data class FeeBreakdown(
    val referral: Double,
    val processing: Double,
    val listing: Double,
    val extra: Double,
) {
    val total: Double get() = referral + processing + listing + extra
}

data class CalculatorResult(
    val qty: Int,
    val revenuePerUnit: Double,
    val landedCostPerUnit: Double,
    val laborCostPerUnit: Double,
    val fees: FeeBreakdown,
    val feesPerUnit: Double,
    val adSpendPerUnit: Double,
    val returnsReservePerUnit: Double,
    val profitBeforeAds: Double,
    val netProfit: Double,
    val margin: Double,
    val roi: Double,
    val breakEvenRoas: Double,
    val maxCpa: Double,
    val breakEvenPrice: Double,
    val invested: Double,
) {
    val isProfitable: Boolean get() = netProfit > 0.0
    val isThinMargin: Boolean get() = netProfit >= 0.0 && margin.isFinite() && margin < 0.15
}
