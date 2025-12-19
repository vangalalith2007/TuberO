import SwiftUI

struct OnboardingView: View {
    @EnvironmentObject var viewModel: AppViewModel
    @State private var name = ""
    @State private var email = ""
    @State private var isSaving = false
    @State private var errorMessage: String?
    
    private let TAG = "OnboardingView"
    
    var body: some View {
        VStack(spacing: 25) {
            // Handle bar for bottom sheet look
            Capsule()
                .fill(Color.gray.opacity(0.3))
                .frame(width: 40, height: 4)
                .padding(.top, 8)
            
            VStack(alignment: .leading, spacing: 8) {
                Text("Welcome!")
                    .font(.system(size: 24, weight: .bold))
                    .foregroundColor(.black)
                
                Text("Let's get to know you better.")
                    .font(.system(size: 16))
                    .foregroundColor(AppTheme.textSecondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.top, 16)
            
            VStack(alignment: .leading, spacing: 20) {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Full Name (Required)")
                        .font(.caption)
                        .foregroundColor(AppTheme.textSecondary)
                    TextField("", text: $name)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .overlay(
                            RoundedRectangle(cornerRadius: 8)
                                .stroke(Color.black, lineWidth: 1)
                        )
                }
                
                VStack(alignment: .leading, spacing: 8) {
                    Text("Email Address (Optional)")
                        .font(.caption)
                        .foregroundColor(AppTheme.textSecondary)
                    TextField("", text: $email)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .keyboardType(.emailAddress)
                        .autocapitalization(.none)
                        .overlay(
                            RoundedRectangle(cornerRadius: 8)
                                .stroke(Color.black, lineWidth: 1)
                        )
                }
            }
            .padding(.top)
            
            if let error = errorMessage {
                Text(error)
                    .foregroundColor(.red)
                    .font(.caption)
                    .padding()
                    .background(Color.red.opacity(0.1))
                    .cornerRadius(8)
            }
            
            Button(action: saveProfile) {
                if isSaving {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                } else {
                    Text("Continue")
                        .font(.system(size: 16, weight: .bold))
                        .frame(maxWidth: .infinity)
                        .frame(height: AppTheme.buttonHeightSmall)
                        .background(name.isEmpty ? Color.gray : Color.black)
                        .foregroundColor(.white)
                        .cornerRadius(8)
                }
            }
            .disabled(name.isEmpty || isSaving)
            
            Spacer()
        }
        .padding(AppTheme.paddingLarge)
        .background(Color.white.edgesIgnoringSafeArea(.all))
    }
    
    func saveProfile() {
        guard let user = viewModel.currentUser else { return }
        
        Logger.i(TAG, "Saving customer profile for \(user.phoneNumber ?? "unknown")")
        isSaving = true
        errorMessage = nil
        
        let newCustomer = Customer(
            id: UUID().uuidString,
            name: name,
            email: email,
            phone: user.phoneNumber ?? "",
            country: "India" // Default or detected
        )
        
        Task {
            do {
                try await FirebaseService.shared.saveCustomer(newCustomer)
                Logger.i(TAG, "Profile saved successfully")
                await MainActor.run {
                    self.isSaving = false
                    // Trigger flow check in ViewModel
                    viewModel.completeSplash() // Re-run check
                }
            } catch {
                await MainActor.run {
                    Logger.e(TAG, "Failed to save profile", error)
                    self.errorMessage = error.localizedDescription
                    self.isSaving = false
                }
            }
        }
    }
}
