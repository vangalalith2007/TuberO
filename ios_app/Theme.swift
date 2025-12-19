import SwiftUI

struct AppTheme {
    static let greenPrimary = Color(hex: "2E7D32")
    static let greenSecondary = Color(hex: "558B2F")
    static let greenTertiary = Color(hex: "00695C")
    static let greenBackground = Color(hex: "F1F8E9")
    static let greenLightBg = Color(hex: "E8F5E9")
    static let greenSurface = Color.white
    
    static let textPrimary = Color(hex: "212121")
    static let textSecondary = Color(hex: "757575")
    
    // Precise Spacing & Sizing from Android
    static let paddingStandard: CGFloat = 16
    static let paddingLarge: CGFloat = 24
    static let buttonHeight: CGFloat = 60
    static let buttonHeightSmall: CGFloat = 56
    static let titleSize: CGFloat = 28
    static let subtitleSize: CGFloat = 16
    static let roleTitleSize: CGFloat = 20
    static let cardCornerRadius: CGFloat = 12
    static let infoCardCornerRadius: CGFloat = 8
    
    // Legacy (kept for compatibility during transition)
    static let cornerRadius: CGFloat = 12
    static let padding: CGFloat = 16
}

extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3: // RGB (12-bit)
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6: // RGB (24-bit)
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8: // ARGB (32-bit)
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (1, 1, 1, 0)
        }

        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue:  Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}
