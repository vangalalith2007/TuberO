import Foundation

struct Operator: Codable, Identifiable {
    let id: String
    let name: String
    let phone: String
    let lat: Double
    let lng: Double
    var isOnline: Bool = false
    var rating: Double = 0.0
    var callCount: Int = 0
}

struct Inventory: Codable, Identifiable {
    let id: String
    let operator_id: String
    let variant_id: String
    var available_for_rent: Bool = true
    var machinery_type_id: String = ""
    var capacity_class: String = ""
}

struct Customer: Codable, Identifiable {
    let id: String
    let name: String
    let email: String
    let phone: String
    let country: String
}

struct MachineryType: Codable, Identifiable {
    let id: String
    let name: String
}

struct MachineryVariant: Codable, Identifiable {
    let id: String
    let type_id: String
    let make: String
    let model: String
    let capacity_value: String
    let capacity_class: String
}
