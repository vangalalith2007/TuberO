import Foundation
import SwiftUI
import FirebaseAuth

/// Manages the application state and ensures a deterministic launch flow to avoid race conditions.
class AppViewModel: ObservableObject {
    @Published var appState: AppState = .initializing
    @Published var currentUser: User?
    @Published var isOperator: Bool = false
    @Published var splashCompleted: Bool = false
    
    private let TAG = "AppViewModel"
    
    enum AppState {
        case initializing
        case unauthenticated
        case authenticated
        case onboardingRequired
        case ready
    }
    
    init() {
        Logger.i(TAG, "Initializing AppViewModel")
        // Listen for Auth changes
        Auth.auth().addStateDidChangeListener { [weak self] _, user in
            Logger.d(self?.TAG ?? "AppViewModel", "Auth state changed: \(user?.uid ?? "No User")")
            self?.currentUser = user
            if self?.splashCompleted == true {
                Task {
                    await self?.checkFlow()
                }
            }
        }
    }
    
    @MainActor
    func completeSplash() {
        Logger.d(TAG, "Splash completed, checking app flow")
        self.splashCompleted = true
        Task {
            await checkFlow()
        }
    }
    
    @MainActor
    private func checkFlow() async {
        guard let user = currentUser else {
            Logger.d(TAG, "No user found, setting state to unauthenticated")
            self.appState = .unauthenticated
            return
        }
        
        let phoneNumber = user.phoneNumber ?? ""
        Logger.i(TAG, "Checking flow for user: \(phoneNumber)")
        
        // 2. Check Firestore for Customer Profile
        do {
            if let customer = try await FirebaseService.shared.getCustomer(phone: phoneNumber) {
                Logger.d(TAG, "Customer profile found: \(customer.name)")
                // 3. Check if registered as Operator
                let operatorProfile = try await FirebaseService.shared.getOperator(phone: phoneNumber)
                self.isOperator = operatorProfile != nil
                Logger.d(TAG, "Operator status: \(self.isOperator)")
                self.appState = .ready
            } else {
                Logger.d(TAG, "No customer profile found, onboarding required")
                self.appState = .onboardingRequired
            }
        } catch {
            Logger.e(TAG, "Flow check error", error)
            // If it's a network error, we might want a specific state, but for now:
            self.appState = .unauthenticated
        }
    }
    
    @MainActor
    func signOut() {
        Logger.i(TAG, "User requested sign out")
        do {
            try FirebaseService.shared.signOut()
            self.appState = .unauthenticated
        } catch {
            Logger.e(TAG, "Sign out error", error)
        }
    }
}
