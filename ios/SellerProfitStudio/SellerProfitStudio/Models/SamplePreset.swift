import Foundation

enum SamplePreset: String, CaseIterable, Identifiable, Codable {
    case soyCandle
    case ceramicMug
    case graphicTee
    case digitalPrint

    var id: String { rawValue }

    var title: String {
        switch self {
        case .soyCandle: return "$24 Soy Candle"
        case .ceramicMug: return "Ceramic Mug"
        case .graphicTee: return "Graphic Tee"
        case .digitalPrint: return "Digital Print"
        }
    }

    var subtitle: String {
        switch self {
        case .soyCandle: return "Kit sample"
        case .ceramicMug: return "Handmade"
        case .graphicTee: return "Print on demand"
        case .digitalPrint: return "No shipping"
        }
    }

    var defaultPlatform: Marketplace { .etsy }

    func input(platform: Marketplace) -> CalculatorInput {
        var input: CalculatorInput
        switch self {
        case .soyCandle:
            // Matches the default values loaded by en/calculator/.
            input = CalculatorInput(
                platform: .etsy,
                itemPrice: 24.00,
                shippingCharged: 0,
                unitsPerOrder: 1,
                productCost: 4.80,
                inboundCost: 0,
                packagingCost: 0.85,
                laborMinutes: 25,
                hourlyWage: 18,
                shippingCost: 5.40,
                otherCost: 0.30,
                adMode: .spend,
                adSpend: 0,
                targetROAS: 4,
                returnsPercent: 0,
                referralPercent: 6.5,
                processingPercent: 3,
                processingFixed: 0.25,
                listingFee: 0.20,
                extraPercent: 0,
                taxPercent: 0,
                feesApplyToShipping: true,
                processingAppliesToTax: true
            )
        case .ceramicMug:
            input = CalculatorInput(
                platform: .etsy,
                itemPrice: 32.00,
                shippingCharged: 0,
                unitsPerOrder: 1,
                productCost: 7.40,
                inboundCost: 0.60,
                packagingCost: 1.25,
                laborMinutes: 18,
                hourlyWage: 18,
                shippingCost: 6.80,
                otherCost: 0.40,
                adMode: .spend,
                adSpend: 1.50,
                targetROAS: 4,
                returnsPercent: 2,
                referralPercent: 6.5,
                processingPercent: 3,
                processingFixed: 0.25,
                listingFee: 0.20,
                extraPercent: 0,
                taxPercent: 0,
                feesApplyToShipping: true,
                processingAppliesToTax: true
            )
        case .graphicTee:
            input = CalculatorInput(
                platform: .shopify,
                itemPrice: 28.00,
                shippingCharged: 4.50,
                unitsPerOrder: 1,
                productCost: 9.75,
                inboundCost: 0,
                packagingCost: 0.55,
                laborMinutes: 4,
                hourlyWage: 18,
                shippingCost: 5.10,
                otherCost: 0.20,
                adMode: .targetROAS,
                adSpend: 0,
                targetROAS: 3.5,
                returnsPercent: 6,
                referralPercent: 0,
                processingPercent: 2.9,
                processingFixed: 0.30,
                listingFee: 0,
                extraPercent: 0,
                taxPercent: 0,
                feesApplyToShipping: true,
                processingAppliesToTax: true
            )
        case .digitalPrint:
            input = CalculatorInput(
                platform: .etsy,
                itemPrice: 12.00,
                shippingCharged: 0,
                unitsPerOrder: 1,
                productCost: 0.35,
                inboundCost: 0,
                packagingCost: 0,
                laborMinutes: 3,
                hourlyWage: 18,
                shippingCost: 0,
                otherCost: 0.10,
                adMode: .spend,
                adSpend: 0.80,
                targetROAS: 5,
                returnsPercent: 1,
                referralPercent: 6.5,
                processingPercent: 3,
                processingFixed: 0.25,
                listingFee: 0.20,
                extraPercent: 0,
                taxPercent: 0,
                feesApplyToShipping: true,
                processingAppliesToTax: true
            )
        }
        if platform != input.platform {
            input.applyPlatformFees(platform)
        }
        return input
    }
}
