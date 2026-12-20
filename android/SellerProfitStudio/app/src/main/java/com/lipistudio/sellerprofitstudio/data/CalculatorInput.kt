package com.lipistudio.sellerprofitstudio.data

enum class AdInputMode { SPEND, ROAS }

/**
 * One product scenario. Defaults are the signature \$24 soy candle from
 * the Seller Profit Studio kit / en/calculator/.
 */
data class CalculatorInput(
    val platform: Platform = Platform.ETSY,
    val itemPrice: Double = 24.00,
    val shippingCharged: Double = 0.0,
    val unitsPerOrder: Int = 1,
    val productCost: Double = 4.80,
    val inboundCost: Double = 0.0,
    val packagingCost: Double = 0.85,
    val laborMinutes: Double = 25.0,
    val hourlyWage: Double = 18.0,
    val shippingCost: Double = 5.40,
    val otherCost: Double = 0.30,
    val adSpendPerUnit: Double = 0.0,
    val adRoas: Double = 0.0,
    val adInputMode: AdInputMode = AdInputMode.SPEND,
    val returnsPct: Double = 0.0,
    val referralFeePct: Double = Platform.ETSY.referralFeePct,
    val processingFeePct: Double = Platform.ETSY.processingFeePct,
    val fixedFeePerOrder: Double = Platform.ETSY.fixedFeePerOrder,
    val listingFeePerUnit: Double = Platform.ETSY.listingFeePerUnit,
    val extraFeePct: Double = 0.0,
    val taxPct: Double = 0.0,
    val feesApplyToShipping: Boolean = true,
    val processingAppliesToTax: Boolean = true,
    val currencySymbol: String = "$",
) {
    fun withPlatform(platform: Platform): CalculatorInput = copy(
        platform = platform,
        referralFeePct = platform.referralFeePct,
        processingFeePct = platform.processingFeePct,
        fixedFeePerOrder = platform.fixedFeePerOrder,
        listingFeePerUnit = platform.listingFeePerUnit,
        feesApplyToShipping = platform.feesApplyToShipping,
        extraFeePct = 0.0,
    )

    companion object {
        fun soyCandle(platform: Platform = Platform.ETSY): CalculatorInput =
            CalculatorInput().withPlatform(platform)

        fun ceramicMug(): CalculatorInput = CalculatorInput(
            itemPrice = 32.00,
            productCost = 7.50,
            packagingCost = 1.20,
            laborMinutes = 18.0,
            hourlyWage = 18.0,
            shippingCost = 6.80,
            otherCost = 0.40,
            shippingCharged = 4.50,
        ).withPlatform(Platform.ETSY)

        fun phoneCase(): CalculatorInput = CalculatorInput(
            itemPrice = 18.99,
            productCost = 3.10,
            packagingCost = 0.45,
            laborMinutes = 4.0,
            hourlyWage = 18.0,
            shippingCost = 4.20,
            otherCost = 0.15,
            adSpendPerUnit = 1.50,
        ).withPlatform(Platform.AMAZON)

        fun digitalDownload(): CalculatorInput = CalculatorInput(
            itemPrice = 12.00,
            productCost = 0.00,
            packagingCost = 0.00,
            laborMinutes = 2.0,
            hourlyWage = 18.0,
            shippingCost = 0.00,
            otherCost = 0.00,
        ).withPlatform(Platform.ETSY)
    }
}

data class SamplePreset(
    val id: String,
    val label: String,
    val input: CalculatorInput,
)

object SamplePresets {
    val all: List<SamplePreset> = listOf(
        SamplePreset("soy", "$24 Soy Candle", CalculatorInput.soyCandle()),
        SamplePreset("mug", "Ceramic Mug", CalculatorInput.ceramicMug()),
        SamplePreset("case", "Phone Case", CalculatorInput.phoneCase()),
        SamplePreset("digital", "Digital Download", CalculatorInput.digitalDownload()),
    )
}
