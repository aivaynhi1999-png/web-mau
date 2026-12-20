package com.lipistudio.sellerprofitstudio.data

/**
 * US fee starting points copied from the Li Pi Studio web calculator
 * at en/calculator/. Every rate stays editable in the app.
 */
enum class Platform(
    val id: String,
    val displayName: String,
    val shortName: String,
    val referralFeePct: Double,
    val processingFeePct: Double,
    val fixedFeePerOrder: Double,
    val listingFeePerUnit: Double,
    val feesApplyToShipping: Boolean,
    val note: String,
) {
    ETSY(
        id = "etsy",
        displayName = "Etsy (US)",
        shortName = "Etsy",
        referralFeePct = 6.5,
        processingFeePct = 3.0,
        fixedFeePerOrder = 0.25,
        listingFeePerUnit = 0.20,
        feesApplyToShipping = true,
        note = "Etsy (US bank account) starting point: 6.5% transaction fee, 3% + \$0.25 payment processing, \$0.20 listing fee per unit. Offsite Ads (15% or 12%) and regulatory fees can be added under extra percentage fees.",
    ),
    AMAZON(
        id = "amazon",
        displayName = "Amazon FBA",
        shortName = "Amazon",
        referralFeePct = 15.0,
        processingFeePct = 0.0,
        fixedFeePerOrder = 0.0,
        listingFeePerUnit = 0.0,
        feesApplyToShipping = true,
        note = "Amazon FBA (US) starting point: 15% referral fee, the rate for many categories (some are 8% to 15% or tiered; many have a \$0.30 minimum, not modeled here). Amazon has no separate payment processing fee. Enter your size-based FBA fulfillment fee in the shipping / fulfillment field. Storage and ad fees are not included.",
    ),
    SHOPIFY(
        id = "shopify",
        displayName = "Shopify",
        shortName = "Shopify",
        referralFeePct = 0.0,
        processingFeePct = 2.9,
        fixedFeePerOrder = 0.30,
        listingFeePerUnit = 0.0,
        feesApplyToShipping = true,
        note = "Shopify (US, Shopify Payments, Basic plan, online card) starting point: 2.9% + \$0.30 per order. Other plans and countries differ; third-party payment providers can add a transaction fee. Monthly plan cost is not included.",
    ),
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok Shop (US)",
        shortName = "TikTok",
        referralFeePct = 6.0,
        processingFeePct = 0.0,
        fixedFeePerOrder = 0.0,
        listingFeePerUnit = 0.0,
        feesApplyToShipping = true,
        note = "TikTok Shop (US) starting point: 6% referral fee for most categories (5% for some), which includes payment processing. Affiliate commissions and shipping fees are not included; add them under extra fees or other cost.",
    );

    companion object {
        fun fromId(id: String): Platform =
            entries.firstOrNull { it.id == id } ?: ETSY
    }
}
