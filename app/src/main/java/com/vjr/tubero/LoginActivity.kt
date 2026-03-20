package com.vjr.tubero

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.vjr.tubero.BuildConfig
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager
import java.util.concurrent.TimeUnit

/**
 * Activity for Login using Phone Authentication
 */
class LoginActivity : AppCompatActivity() {

    // UI Components
    private lateinit var spinnerCountry: AutoCompleteTextView
    private lateinit var tilPhoneNumber: TextInputLayout
    private lateinit var etPhoneNumber: TextInputEditText
    private lateinit var btnSendOtp: Button
    
    private lateinit var layoutPhoneSection: LinearLayout
    private lateinit var layoutOtpSection: LinearLayout
    private lateinit var tvPhoneNumberDisplay: TextView
    private lateinit var etOtp: TextInputEditText
    private lateinit var btnVerifyOtp: Button
    private lateinit var tvResendOtp: TextView
    private lateinit var tvResendTimer: TextView
    private lateinit var tvChangeNumber: TextView
    private lateinit var loadingOverlay: FrameLayout

    // Firebase
    private lateinit var auth: FirebaseAuth
    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    // State
    private lateinit var countryDisplayNameToIso: Map<String, String>
    private var selectedIsoCode = "IN"
    private var selectedCountryCode = "+91"
    private var currentPhoneNumber = ""
    private var countDownTimer: CountDownTimer? = null
    private lateinit var prefs: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        prefs = PreferenceManager(this)

        initializeViews()
        setupCountrySpinner()
        setupListeners()
    }

    private fun initializeViews() {
        spinnerCountry = findViewById(R.id.spinnerCountry)
        tilPhoneNumber = findViewById(R.id.tilPhoneNumber)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        btnSendOtp = findViewById(R.id.btnSendOtp)
        
        layoutPhoneSection = findViewById(R.id.layoutPhoneSection)
        layoutOtpSection = findViewById(R.id.layoutOtpSection)
        tvPhoneNumberDisplay = findViewById(R.id.tvPhoneNumberDisplay)
        etOtp = findViewById(R.id.etOtp)
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp)
        tvResendOtp = findViewById(R.id.tvResendOtp)
        tvResendTimer = findViewById(R.id.tvResendTimer)
        tvChangeNumber = findViewById(R.id.tvChangeNumber)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        
        // Initial State
        layoutPhoneSection.visibility = View.VISIBLE
        layoutOtpSection.visibility = View.GONE
        loadingOverlay.visibility = View.GONE
    }

    private fun setupCountrySpinner() {
        // Load countries from CountryCodeMapper
        countryDisplayNameToIso = com.vjr.tubero.utils.CountryCodeMapper.getCountryDisplayNameToIsoMap()
        
        val displayNames = countryDisplayNameToIso.keys.toList().sorted()
        val adapter = ArrayAdapter(this, R.layout.dropdown_item_black, displayNames)
        spinnerCountry.setAdapter(adapter)
        
        // Default to India if available
        val defaultDisplayName = displayNames.find { it.startsWith("India") } ?: displayNames[0]
        spinnerCountry.setText(defaultDisplayName, false)
        
        selectedIsoCode = countryDisplayNameToIso[defaultDisplayName] ?: "IN"
        selectedCountryCode = com.vjr.tubero.utils.CountryCodeMapper.getPhoneCode(selectedIsoCode) ?: "+91"
        tilPhoneNumber.prefixText = "$selectedCountryCode "

        spinnerCountry.setOnItemClickListener { _, _, position, _ ->
            val selectedDisplayName = adapter.getItem(position) ?: return@setOnItemClickListener
            selectedIsoCode = countryDisplayNameToIso[selectedDisplayName] ?: "IN"
            selectedCountryCode = com.vjr.tubero.utils.CountryCodeMapper.getPhoneCode(selectedIsoCode) ?: "+91"
            tilPhoneNumber.prefixText = "$selectedCountryCode "
        }
    }

    private fun setupListeners() {
        btnSendOtp.setOnClickListener {
            validateAndSendOtp()
        }

        btnVerifyOtp.setOnClickListener {
            verifyOtp()
        }

        tvResendOtp.setOnClickListener {
            resendOtp()
        }

        tvChangeNumber.setOnClickListener {
            showPhoneInput()
        }
    }

    private fun validateAndSendOtp() {
        val phoneNumber = etPhoneNumber.text.toString().trim()

        tilPhoneNumber.error = null

        if (phoneNumber.isEmpty()) {
            tilPhoneNumber.error = "Phone number is required"
            return
        }

        if (phoneNumber.length < 7 || phoneNumber.length > 15) {
            tilPhoneNumber.error = "Enter a valid phone number"
            return
        }

        if (!phoneNumber.all { it.isDigit() }) {
            tilPhoneNumber.error = "Phone number must contain only digits"
            return
        }

        currentPhoneNumber = "$selectedCountryCode$phoneNumber"
        
        // Mock Login / Test Number Bypass (Debug Only)
        if (BuildConfig.DEBUG && phoneNumber == "1234567890") {
            Logger.d("LoginActivity", "Bypassing Firebase for Test Number: $currentPhoneNumber")
            Toast.makeText(this, "Debug Mode: Sending Mock OTP...", Toast.LENGTH_SHORT).show()
            
            // Simulate network delay
            loadingOverlay.postDelayed({
                showLoading(false)
                storedVerificationId = "MOCK_VERIFICATION_ID"
                showOtpInput()
                Toast.makeText(this, "Mock OTP sent! Use 123456", Toast.LENGTH_LONG).show()
            }, 1500)
            
            showLoading(true)
            return
        }
        
        startPhoneNumberVerification(currentPhoneNumber)
    }

    private fun startPhoneNumberVerification(phoneNumber: String) {
        Logger.d("LoginActivity", "Starting phone verification for: $phoneNumber")
        showLoading(true)
        
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()
            
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun resendOtp() {
        if (resendToken != null) {
            showLoading(true)
            val options = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(currentPhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(callbacks)
                .setForceResendingToken(resendToken!!)
                .build()
            PhoneAuthProvider.verifyPhoneNumber(options)
        }
    }

    private val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            // Auto-retrieval or instant verification
            if (isFinishing) return
            showLoading(false)
            Logger.d("LoginActivity", "onVerificationCompleted:$credential")
            signInWithPhoneAuthCredential(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            if (isFinishing) return
            showLoading(false)
            
            val errorCode = (e as? com.google.firebase.auth.FirebaseAuthException)?.errorCode
            Logger.e("LoginActivity", "onVerificationFailed: ${e.message}, Code: $errorCode", e)
            
            when {
                e is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException -> {
                    tilPhoneNumber.error = "Invalid phone number format."
                }
                e is com.google.firebase.FirebaseTooManyRequestsException -> {
                    Toast.makeText(this@LoginActivity, "Quota exceeded or unusual activity. Try again later.", Toast.LENGTH_LONG).show()
                }
                errorCode == "ERROR_PROJECT_NOT_FOUND" -> {
                    Toast.makeText(this@LoginActivity, "Configuration error. Please contact support.", Toast.LENGTH_LONG).show()
                }
                errorCode == "ERROR_APP_NOT_AUTHORIZED" -> {
                    Toast.makeText(this@LoginActivity, "App not authorized. This usually means SHA-1 is missing in Firebase.", Toast.LENGTH_LONG).show()
                }
                else -> {
                    val errorMsg = "Verification failed: ${e.localizedMessage ?: "Unknown error"}"
                    Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
            
            showPhoneInput()
        }

        override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
            if (isFinishing) return
            showLoading(false)
            Logger.d("LoginActivity", "onCodeSent:$verificationId")

            storedVerificationId = verificationId
            resendToken = token

            showOtpInput()
        }
    }

    private fun verifyOtp() {
        val code = etOtp.text.toString().trim()
        if (code.isEmpty() || code.length != 6) {
            etOtp.error = "Enter valid 6-digit code"
            return
        }
        
        Logger.d("LoginActivity", "Verifying OTP: $code")
        
        // Mock Verification
        if (storedVerificationId == "MOCK_VERIFICATION_ID") {
            if (code == "123456") {
                Logger.d("LoginActivity", "Mock OTP Verified Successfully")
                onAuthSuccess()
            } else {
                Logger.w("LoginActivity", "Invalid Mock OTP")
                etOtp.error = "Invalid code (Try 123456)"
            }
            return
        }
        
        if (storedVerificationId != null) {
            showLoading(true)
            val credential = PhoneAuthProvider.getCredential(storedVerificationId!!, code)
            signInWithPhoneAuthCredential(credential)
        }
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    if (isFinishing) return@addOnCompleteListener
                    // Sign in success
                    val user = task.result?.user
                    Logger.d("LoginActivity", "signInWithCredential:success, user: ${user?.uid}")
                    onAuthSuccess()
                } else {
                    // Sign in failure
                    if (isFinishing) return@addOnCompleteListener
                    showLoading(false)
                    Logger.w("LoginActivity", "signInWithCredential:failure")
                    if (task.exception is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException) {
                        etOtp.error = "Invalid code."
                    } else {
                        Toast.makeText(this, "Authentication failed.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
    }

    private fun onAuthSuccess() {
        // Save phone number locally for app logic
        prefs.setPhoneNumber(currentPhoneNumber)
        prefs.setCountryCode(selectedIsoCode)
        prefs.setCountryName(com.vjr.tubero.utils.CountryCodeMapper.getCountryName(selectedIsoCode))
        prefs.setPhonePrefix(selectedCountryCode)
        prefs.setPhoneVerified(true)

        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()

        // Navigate to MainActivity
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showPhoneInput() {
        layoutPhoneSection.visibility = View.VISIBLE
        layoutOtpSection.visibility = View.GONE
        stopTimer()
    }

    private fun showOtpInput() {
        layoutPhoneSection.visibility = View.GONE
        layoutOtpSection.visibility = View.VISIBLE
        tvPhoneNumberDisplay.text = currentPhoneNumber
        etOtp.text = null
        startResendTimer()
    }

    private fun showLoading(isLoading: Boolean) {
        loadingOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnSendOtp.isEnabled = !isLoading
        btnVerifyOtp.isEnabled = !isLoading
    }

    private fun startResendTimer() {
        tvResendOtp.isEnabled = false
        tvResendOtp.setTextColor(getColor(R.color.text_secondary))
        
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                tvResendTimer.text = "(${millisUntilFinished / 1000}s)"
                tvResendTimer.visibility = View.VISIBLE
            }

            override fun onFinish() {
                tvResendTimer.visibility = View.GONE
                tvResendOtp.isEnabled = true
                tvResendOtp.setTextColor(getColor(R.color.green_primary))
            }
        }.start()
    }

    private fun stopTimer() {
        countDownTimer?.cancel()
    }

    // Helper methods no longer needed as we use selectedIsoCode and selectedCountryCode directly
    /*
    private fun getCountryCodeFromPrefix(prefix: String): String {
        return com.vjr.tubero.utils.CountryCodeMapper.getIsoCodeFromPhoneCode(prefix) ?: "IN"
    }

    private fun getCountryNameFromPrefix(prefix: String): String {
        val isoCode = getCountryCodeFromPrefix(prefix)
        return com.vjr.tubero.utils.CountryCodeMapper.getCountryName(isoCode) ?: "India"
    }
    */

    override fun onBackPressed() {
        if (layoutOtpSection.visibility == View.VISIBLE) {
            showPhoneInput()
        } else {
            super.onBackPressed()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
    }
}
