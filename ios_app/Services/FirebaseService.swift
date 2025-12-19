import Foundation
import FirebaseFirestore
import FirebaseAuth

class FirebaseService {
    static let shared = FirebaseService()
    private let db = Firestore.firestore()
    private let auth = Auth.auth()
    
    private let TAG = "FirebaseService"
    
    private init() {}
    
    // MARK: - Authentication
    
    func sendOTP(phoneNumber: String) async throws -> String {
        Logger.d(TAG, "Requesting OTP for \(phoneNumber)")
        return try await withCheckedThrowingContinuation { continuation in
            PhoneAuthProvider.provider().verifyPhoneNumber(phoneNumber, uiDelegate: nil) { verificationID, error in
                if let error = error {
                    Logger.e(TAG, "Phone verification failed", error)
                    continuation.resume(throwing: error)
                    return
                }
                if let verificationID = verificationID {
                    Logger.d(TAG, "Phone verification ID received: \(verificationID)")
                    continuation.resume(returning: verificationID)
                } else {
                    let error = NSError(domain: "FirebaseService", code: 0, userInfo: [NSLocalizedDescriptionKey: "Verification ID not received"])
                    Logger.e(TAG, "Verification ID not received", error)
                    continuation.resume(throwing: error)
                }
            }
        }
    }
    
    func verifyOTP(verificationID: String, verificationCode: String) async throws -> AuthDataResult {
        Logger.d(TAG, "Verifying OTP code for ID: \(verificationID)")
        let credential = PhoneAuthProvider.provider().credential(
            withVerificationID: verificationID,
            verificationCode: verificationCode
        )
        do {
            let result = try await auth.signIn(with: credential)
            Logger.i(TAG, "Successfully signed in user: \(result.user.uid)")
            return result
        } catch {
            Logger.e(TAG, "Sign in with credential failed", error)
            throw error
        }
    }
    
    func signOut() throws {
        Logger.i(TAG, "Signing out current user")
        try auth.signOut()
    }
    
    var currentUser: User? {
        return auth.currentUser
    }
    
    // MARK: - Customer
    
    func getCustomer(phone: String) async throws -> Customer? {
        Logger.d(TAG, "Fetching customer for phone: \(phone)")
        let snapshot = try await db.collection("customers")
            .whereField("phone", isEqualTo: phone)
            .getDocuments()
        
        let customer = try snapshot.documents.first?.data(as: Customer.self)
        Logger.d(TAG, "Customer fetch result: \(customer != nil ? "Found" : "Not Found")")
        return customer
    }
    
    func saveCustomer(_ customer: Customer) async throws {
        Logger.i(TAG, "Saving customer: \(customer.name)")
        try db.collection("customers").document(customer.id).setData(from: customer)
    }
    
    // MARK: - Operator
    
    func getOperator(phone: String) async throws -> Operator? {
        Logger.d(TAG, "Fetching operator for phone: \(phone)")
        let snapshot = try await db.collection("operators")
            .whereField("phone", isEqualTo: phone)
            .getDocuments()
        
        let op = try snapshot.documents.first?.data(as: Operator.self)
        Logger.d(TAG, "Operator fetch result: \(op != nil ? "Found" : "Not Found")")
        return op
    }
    
    func fetchOnlineOperators(typeId: String, capacityClass: String) async throws -> [Operator] {
        Logger.d(TAG, "Fetching online operators for type: \(typeId), class: \(capacityClass)")
        // Note: iOS Firestore SDK handles complex queries similarly to Android
        let snapshot = try await db.collection("inventory")
            .whereField("machinery_type_id", isEqualTo: typeId)
            .whereField("capacity_class", isEqualTo: capacityClass)
            .whereField("available_for_rent", isEqualTo: true)
            .getDocuments()
        
        let operatorIds = snapshot.documents.compactMap { $0.data()["operator_id"] as? String }
        
        if operatorIds.isEmpty { 
            Logger.d(TAG, "No inventory found for specified criteria")
            return [] 
        }
        
        Logger.d(TAG, "Found \(operatorIds.count) matching inventory items, fetching operators...")
        
        // Fetch operator details for these IDs
        let operatorSnapshot = try await db.collection("operators")
            .whereField("id", in: operatorIds)
            .getDocuments()
        
        let operators = operatorSnapshot.documents.compactMap { try? $0.data(as: Operator.self) }
            .filter { $0.isOnline }
        
        Logger.d(TAG, "Found \(operators.count) online operators")
        return operators
    }
}
