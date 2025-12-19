import SwiftUI

struct SplashView: View {
    @State private var isActive = false
    @EnvironmentObject var viewModel: AppViewModel
    private let TAG = "SplashView"
    
    var body: some View {
        ZStack {
            Color.white.edgesIgnoringSafeArea(.all)
            
            VStack {
                // Replace with actual logo if available
                Image(systemName: "leaf.fill")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 120, height: 120)
                    .foregroundColor(AppTheme.greenPrimary)
                
                Text("TuberO")
                    .font(.system(size: 48, weight: .bold, design: .rounded))
                    .foregroundColor(AppTheme.greenPrimary)
            }
        }
        .onAppear {
            Logger.d(TAG, "Splash screen appeared")
            DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) {
                withAnimation {
                    Logger.d(TAG, "Splash duration completed, navigating...")
                    self.isActive = true
                    viewModel.completeSplash()
                }
            }
        }
    }
}
