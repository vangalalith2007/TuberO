import SwiftUI

struct ContentView: View {
    @StateObject private var viewModel = AppViewModel()
    
    var body: some View {
        ZStack {
            if !viewModel.splashCompleted {
                SplashView()
            } else {
                switch viewModel.appState {
                case .initializing:
                    ProgressView("Initializing TuberO...")
                case .unauthenticated:
                    NavigationView {
                        LoginView()
                    }
                case .authenticated:
                    ProgressView("Checking profile...")
                case .onboardingRequired:
                    OnboardingView()
                case .ready:
                    MainMenuView(isOperator: viewModel.isOperator)
                }
            }
        }
        .environmentObject(viewModel)
    }
}
