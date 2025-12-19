import SwiftUI

struct MainMenuView: View {
    @EnvironmentObject var viewModel: AppViewModel
    let isOperator: Bool
    
    @State private var isGpsEnabled = true // Mock
    @State private var isInternetEnabled = true // Mock
    @State private var showLogoutConfirmation = false
    
    private let TAG = "MainMenuView"
    
    var body: some View {
        NavigationView {
            VStack(spacing: 20) {
                // Info Card matching Android cardPhoneInfo
                VStack(alignment: .leading, spacing: 8) {
                    Text("Device Information")
                        .font(.system(size: 16, weight: .bold))
                    
                    HStack {
                        Text("GPS: \(isGpsEnabled ? "On" : "Off")")
                        Spacer()
                        Text("Internet: \(isInternetEnabled ? "On" : "Off")")
                    }
                    .font(.system(size: 14))
                    .foregroundColor(AppTheme.textSecondary)
                }
                .padding(AppTheme.paddingStandard)
                .background(Color.white)
                .cornerRadius(AppTheme.infoCardCornerRadius)
                .shadow(color: Color.black.opacity(0.1), radius: 4, x: 0, y: 2)
                
                // App Logo matching Android ivAppLogo
                Image(systemName: "leaf.fill")
                    .resizable()
                    .scaledToFit()
                    .frame(maxHeight: UIScreen.main.bounds.height * 0.3)
                    .foregroundColor(AppTheme.greenPrimary)
                    .padding(.vertical)
                
                Text("Select Your Role")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(AppTheme.greenPrimary)
                
                // Main Actions
                VStack(spacing: 12) {
                    NavigationLink(destination: Text("Machinery Selection")) {
                        MenuCard(
                            title: "Customer",
                            subtitle: "Find and hire machinery",
                            icon: "person.fill",
                            color: AppTheme.greenPrimary,
                            isOperator: false
                        )
                    }
                    
                    NavigationLink(destination: Text(isOperator ? "Operator Dashboard" : "Operator Registration")) {
                        MenuCard(
                            title: "Machine Operator",
                            subtitle: isOperator ? "Manage your machinery" : "Offer your machinery services",
                            icon: "tractor.fill",
                            color: Color(hex: "1976D2"), // Android blue for operator
                            isOperator: true
                        )
                    }
                }
                
                Spacer()
                
                Button(action: { showLogoutConfirmation = true }) {
                    Text("Change Phone Number")
                        .font(.system(size: 14))
                        .foregroundColor(.gray)
                }
                .padding(.bottom, 16)
            }
            .padding(AppTheme.paddingStandard)
            .background(Color.white.edgesIgnoringSafeArea(.all))
            .navigationBarHidden(true)
            .alert(isPresented: $showLogoutConfirmation) {
                Alert(
                    title: Text("Logout"),
                    message: Text("Are you sure you want to change your phone number? This will log you out."),
                    primaryButton: .destructive(Text("Yes")) {
                        Logger.i(TAG, "User logging out")
                        viewModel.signOut()
                    },
                    secondaryButton: .cancel()
                )
            }
        }
        .onAppear {
            Logger.d(TAG, "Main menu appeared")
        }
    }
}

struct MenuCard: View {
    let title: String
    let subtitle: String
    let icon: String
    let color: Color
    let isOperator: Bool
    
    var body: some View {
        HStack(spacing: 0) {
            // Icon Section (30%)
            ZStack {
                if isOperator {
                    color
                } else {
                    Color.white
                }
                
                Text(isOperator ? "🚜" : "👨‍🌾")
                    .font(.system(size: 60))
            }
            .frame(width: UIScreen.main.bounds.width * 0.3)
            
            // Text Section (70%)
            VStack(alignment: .leading, spacing: 4) {
                Text(title)
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(isOperator ? .white : AppTheme.greenPrimary)
                
                Text(subtitle)
                    .font(.system(size: 13))
                    .foregroundColor(isOperator ? .white : .gray)
            }
            .padding(.leading, 16)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(isOperator ? color : Color.white)
        }
        .frame(height: 120)
        .cornerRadius(AppTheme.cardCornerRadius)
        .overlay(
            RoundedRectangle(cornerRadius: AppTheme.cardCornerRadius)
                .stroke(isOperator ? AppTheme.greenSecondary : AppTheme.greenPrimary, lineWidth: 2)
        )
        .shadow(color: Color.black.opacity(0.1), radius: 4, x: 0, y: 2)
    }
}
