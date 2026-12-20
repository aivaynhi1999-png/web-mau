import Foundation

enum Marketplace: String, CaseIterable, Identifiable, Codable, Hashable {
    case etsy
    case amazon
    case shopify
    case tiktok

    var id: String { rawValue }

    var displayName: String {
        switch self {
        case .etsy: return "Etsy"
        case .amazon: return "Amazon"
        case .shopify: return "Shopify"
        case .tiktok: return "TikTok Shop"
        }
    }

    var shortName: String {
        switch self {
        case .etsy: return "Etsy"
        case .amazon: return "Amazon FBA"
        case .shopify: return "Shopify"
        case .tiktok: return "TikTok"
        }
    }

    var symbolName: String {
        switch self {
        case .etsy: return "bag.fill"
        case .amazon: return "shippingbox.fill"
        case .shopify: return "storefront.fill"
        case .tiktok: return "music.note"
        }
    }

    var feeNote: String {
        switch self {
        case .amazon:
            return "Amazon FBA (US) starting point: 15% referral fee, the rate for many categories (some are 8% to 15% or tiered; many have a $0.30 minimum, not modeled here). Amazon has no separate payment processing fee. Enter your size-based FBA fulfillment fee in the shipping / fulfillment field. Storage and ad fees are not included."
        case .etsy:
            return "Etsy (US bank account) starting point: 6.5% transaction fee, 3% + $0.25 payment processing, $0.20 listing fee per unit. Offsite Ads (15% or 12%) and regulatory fees can be added under More fees."
        case .shopify:
            return "Shopify (US, Shopify Payments, Basic plan, online card) starting point: 2.9% + $0.30 per order. Other plans and countries differ; third-party payment providers can add a transaction fee. Monthly plan cost is not included."
        case .tiktok:
            return "TikTok Shop (US) starting point: 6% referral fee for most categories (5% for some), which includes payment processing. Affiliate commissions and shipping fees are not included; add them under More fees or other cost."
        }
    }

    var fees: PlatformFees {
        switch self {
        case .amazon:
            return PlatformFees(referralPercent: 15, processingPercent: 0, processingFixed: 0, listingFee: 0, feesApplyToShipping: true)
        case .etsy:
            return PlatformFees(referralPercent: 6.5, processingPercent: 3, processingFixed: 0.25, listingFee: 0.20, feesApplyToShipping: true)
        case .shopify:
            return PlatformFees(referralPercent: 0, processingPercent: 2.9, processingFixed: 0.30, listingFee: 0, feesApplyToShipping: true)
        case .tiktok:
            return PlatformFees(referralPercent: 6, processingPercent: 0, processingFixed: 0, listingFee: 0, feesApplyToShipping: true)
        }
    }
}

struct PlatformFees: Equatable, Codable, Hashable {
    var referralPercent: Double
    var processingPercent: Double
    var processingFixed: Double
    var listingFee: Double
    var feesApplyToShipping: Bool
}

enum AdMode: String, CaseIterable, Identifiable, Codable, Hashable {
    case spend
    case targetROAS

    var id: String { rawValue }

    var title: String {
        switch self {
        case .spend: return "Ad spend"
        case .targetROAS: return "Target ROAS"
        }
    }
}

enum AppearanceMode: String, CaseIterable, Identifiable, Codable {
    case system
    case light
    case dark

    var id: String { rawValue }

    var title: String {
        switch self {
        case .system: return "System"
        case .light: return "Light"
        case .dark: return "Dark"
        }
    }
}
