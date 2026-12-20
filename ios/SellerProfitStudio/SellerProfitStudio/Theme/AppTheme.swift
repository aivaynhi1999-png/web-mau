import SwiftUI

enum AppTheme {
    static let accent = Color(red: 15 / 255, green: 91 / 255, blue: 107 / 255)
    static let accentSoft = Color(red: 15 / 255, green: 91 / 255, blue: 107 / 255).opacity(0.14)
    static let good = Color(red: 21 / 255, green: 112 / 255, blue: 58 / 255)
    static let bad = Color(red: 179 / 255, green: 38 / 255, blue: 30 / 255)
    static let warn = Color(red: 138 / 255, green: 90 / 255, blue: 0 / 255)

    static let landed = Color(red: 15 / 255, green: 91 / 255, blue: 107 / 255)
    static let referral = Color(red: 196 / 255, green: 122 / 255, blue: 44 / 255)
    static let processing = Color(red: 88 / 255, green: 86 / 255, blue: 168 / 255)
    static let listing = Color(red: 46 / 255, green: 125 / 255, blue: 140 / 255)
    static let extra = Color(red: 120 / 255, green: 113 / 255, blue: 108 / 255)
    static let ads = Color(red: 180 / 255, green: 83 / 255, blue: 92 / 255)
    static let returns = Color(red: 146 / 255, green: 64 / 255, blue: 14 / 255)
    static let profit = Color(red: 21 / 255, green: 112 / 255, blue: 58 / 255)
}

extension View {
    func studioCard() -> some View {
        self
            .padding(16)
            .background(.regularMaterial, in: RoundedRectangle(cornerRadius: 20, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 20, style: .continuous)
                    .strokeBorder(Color.primary.opacity(0.06), lineWidth: 1)
            )
    }
}
