import SwiftUI
import FirebaseAuth

struct LoginView: View {
    @EnvironmentObject var viewModel: AppViewModel
    @State private var phoneNumber = ""
    @State private var verificationCode = ""
    @State private var verificationID: String?
    @State private var isSendingOTP = false
    @State private var isVerifyingOTP = false
    @State private var errorMessage: String?
    @State private var selectedCountryCode = "+91"
    @State private var showOTPInput = false
    @State private var timerValue = 60
    @State private var timer: Timer?
    
    private let TAG = "LoginView"
    
    let countryCodes = [
        "India (+91)": "+91",
        "Sri Lanka (+94)": "+94",
        "South Africa (+27)": "+27"
    ]
    
    var body: some View {
        VStack(spacing: 25) {
            if !showOTPInput {
                phoneInputSection
            } else {
                otpInputSection
            }
            
            if let error = errorMessage {
                Text(error)
                    .foregroundColor(.red)
                    .font(.caption)
                    .padding()
                    .background(Color.red.opacity(0.1))
                    .cornerRadius(8)
            }
            
            Spacer()
        }
        .padding(AppTheme.paddingLarge)
        .background(Color.white.edgesIgnoringSafeArea(.all))
        .navigationTitle("Login")
    }
    
    var phoneInputSection: some View {
        VStack(spacing: 20) {
            // Logo matching Android activity_login.xml
            Image(systemName: "leaf.fill")
                .resizable()
                .scaledToFit()
                .frame(width: 120, height: 120)
                .foregroundColor(AppTheme.greenPrimary)
                .padding(.top, 32)
            
            Text("Login")
                .font(.system(size: AppTheme.titleSize, weight: .bold))
                .foregroundColor(AppTheme.textPrimary)
            
            Text("Enter your phone number to continue")
                .font(.system(size: AppTheme.subtitleSize))
                .foregroundColor(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
            
            VStack(spacing: 16) {
                HStack {
                    Picker("Country", selection: $selectedCountryCode) {
                        ForEach(countryCodes.keys.sorted(), id: \.self) { key in
                            Text(key).tag(countryCodes[key]!)
                        }
                    }
                    .pickerStyle(MenuPickerStyle())
                    .frame(width: 120)
                    
                    TextField("Phone Number", text: $phoneNumber)
                        .keyboardType(.phonePad)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(AppTheme.cornerRadius)
                        .overlay(
                            RoundedRectangle(cornerRadius: AppTheme.cornerRadius)
                                .stroke(AppTheme.greenPrimary, lineWidth: 1)
                        )
                }
                
                Button(action: sendOTP) {
                    if isSendingOTP {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    } else {
                        Text("Send OTP")
                            .font(.system(size: 16, weight: .bold))
                            .frame(maxWidth: .infinity)
                            .frame(height: AppTheme.buttonHeight)
                            .background(phoneNumber.count >= 10 ? AppTheme.greenPrimary : Color.gray)
                            .foregroundColor(.white)
                            .cornerRadius(AppTheme.cornerRadius)
                    }
                }
                .disabled(phoneNumber.count < 10 || isSendingOTP)
            }
            .padding(.top, 24)
            
            // Debug Bypass
            Button("Debug: Use Test Number") {
                Logger.d(TAG, "Using debug test number")
                phoneNumber = "1234567890"
                selectedCountryCode = "+91"
            }
            .font(.caption)
            .foregroundColor(AppTheme.textSecondary)
        }
    }
    
    var otpInputSection: some View {
        VStack(spacing: 20) {
            Text("Enter OTP sent to \(selectedCountryCode) \(phoneNumber)")
                .font(.headline)
                .foregroundColor(AppTheme.textPrimary)
            
            TextField("6-digit code", text: $verificationCode)
                .keyboardType(.numberPad)
                .padding()
                .background(Color.white)
                .cornerRadius(AppTheme.cornerRadius)
                .multilineTextAlignment(.center)
                .font(.title2)
                .overlay(
                    RoundedRectangle(cornerRadius: AppTheme.cornerRadius)
                        .stroke(AppTheme.greenPrimary.opacity(0.3), lineWidth: 1)
                )
            
            Button(action: verifyOTP) {
                if isVerifyingOTP {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                } else {
                    Text("Verify OTP")
                        .font(.headline)
                        .frame(maxWidth: .infinity)
                        .padding()
                        .background(verificationCode.count == 6 ? AppTheme.greenPrimary : Color.gray)
                        .foregroundColor(.white)
                        .cornerRadius(AppTheme.cornerRadius)
                }
            }
            .disabled(verificationCode.count != 6 || isVerifyingOTP)
            
            HStack {
                Button("Change Number") {
                    Logger.d(TAG, "Changing phone number")
                    showOTPInput = false
                    stopTimer()
                }
                .foregroundColor(AppTheme.greenSecondary)
                
                Spacer()
                
                if timerValue > 0 {
                    Text("Resend in \(timerValue)s")
                        .foregroundColor(AppTheme.textSecondary)
                } else {
                    Button("Resend OTP") {
                        sendOTP()
                    }
                    .foregroundColor(AppTheme.greenPrimary)
                    .bold()
                }
            }
        }
        .padding()
        .background(Color.white)
        .cornerRadius(AppTheme.cornerRadius)
        .shadow(color: Color.black.opacity(0.05), radius: 10, x: 0, y: 5)
    }
    
    func sendOTP() {
        Logger.i(TAG, "Sending OTP to \(selectedCountryCode)\(phoneNumber)")
        isSendingOTP = true
        errorMessage = nil
        
        // Debug Bypass
        if phoneNumber == "1234567890" {
            Logger.d(TAG, "Bypassing Firebase for Test Number")
            DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
                self.isSendingOTP = false
                self.verificationID = "MOCK_ID"
                self.showOTPInput = true
                self.startTimer()
            }
            return
        }
        
        let fullNumber = "\(selectedCountryCode)\(phoneNumber)"
        Task {
            do {
                let id = try await FirebaseService.shared.sendOTP(phoneNumber: fullNumber)
                await MainActor.run {
                    Logger.i(TAG, "OTP sent successfully, verificationID: \(id)")
                    self.verificationID = id
                    self.isSendingOTP = false
                    self.showOTPInput = true
                    self.startTimer()
                }
            } catch {
                await MainActor.run {
                    Logger.e(TAG, "Failed to send OTP", error)
                    self.errorMessage = error.localizedDescription
                    self.isSendingOTP = false
                }
            }
        }
    }
    
    func verifyOTP() {
        Logger.i(TAG, "Verifying OTP: \(verificationCode)")
        isVerifyingOTP = true
        errorMessage = nil
        
        // Debug Bypass
        if verificationID == "MOCK_ID" && verificationCode == "123456" {
            Logger.d(TAG, "Mock OTP Verified Successfully")
            self.errorMessage = "Mock Auth successful. Please use a real number for full flow."
            self.isVerifyingOTP = false
            return
        }
        
        guard let id = verificationID else { return }
        
        Task {
            do {
                _ = try await FirebaseService.shared.verifyOTP(verificationID: id, verificationCode: verificationCode)
                Logger.i(TAG, "OTP Verified Successfully")
                await MainActor.run {
                    self.isVerifyingOTP = false
                }
            } catch {
                await MainActor.run {
                    Logger.e(TAG, "OTP Verification Failed", error)
                    self.errorMessage = error.localizedDescription
                    self.isVerifyingOTP = false
                }
            }
        }
    }
    
    func startTimer() {
        timerValue = 60
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { _ in
            if timerValue > 0 {
                timerValue -= 1
            } else {
                stopTimer()
            }
        }
    }
    
    func stopTimer() {
        timer?.invalidate()
        timer = nil
    }
}
