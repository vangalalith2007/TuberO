package com.vjr.tubero

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import android.view.View
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager



class MainActivity : AppCompatActivity() {

    private lateinit var tvDetectedCountry: TextView
    private lateinit var tvDetectedPhone: TextView
    private lateinit var tvGpsStatus: TextView
    private lateinit var tvInternetStatus: TextView
    
    private var detectedCountry: String = "India" // Default to India
    private var isGpsEnabled: Boolean = false
    private var isInternetEnabled: Boolean = false
    private var isPhoneReady: Boolean = false
    private var isChecking: Boolean = false
    private lateinit var prefs: PreferenceManager
    
    companion object {
    }

    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        prefs = PreferenceManager(this)

        // Print database collections for debugging
        //printDatabaseCollections()

        // Initialize views
        tvDetectedCountry = findViewById(R.id.tvDetectedCountry)
        tvDetectedPhone = findViewById(R.id.tvDetectedPhone)
        tvGpsStatus = findViewById(R.id.tvGpsStatus)
        tvInternetStatus = findViewById(R.id.tvInternetStatus)

        val btnCustomer = findViewById<android.widget.LinearLayout>(R.id.btnCustomer)
        btnCustomer.setOnClickListener {
            if (!isChecking) checkCustomerAndProceed()
        }
        
        val btnMachineOperator = findViewById<android.widget.LinearLayout>(R.id.btnMachineOperator)
        btnMachineOperator.setOnClickListener {
            if (!isChecking) checkOperatorRegistration()
        }
        
        // Load phone info
        loadPhoneInfo()
        
        val btnChangePhoneBottom = findViewById<Button>(R.id.btnChangePhoneBottom)
        btnChangePhoneBottom.setOnClickListener {
            showChangePhoneConfirmation()
        }
        checkGpsStatus()
        checkInternetStatus()

        setupVerification()
        
        // Hidden seeding trigger for development
        val ivAppLogo = findViewById<android.widget.ImageView>(R.id.ivAppLogo)
        ivAppLogo.setOnLongClickListener {
            Toast.makeText(this, "Starting data seed...", Toast.LENGTH_SHORT).show()
            val seeder = com.vjr.tubero.data.FirebaseSeeder(this)
            seeder.seedData { success, message ->
                runOnUiThread {
                    Toast.makeText(this, "Seeding: $message", Toast.LENGTH_LONG).show()
                }
            }
            true
        }
    }
    
    private fun checkGpsStatus() {
        val locationManager = getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        isGpsEnabled = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)
        
        if (isGpsEnabled) {
            tvGpsStatus.text = "GPS: On"
            tvGpsStatus.setTextColor(ContextCompat.getColor(this, R.color.green_primary))
        } else {
            tvGpsStatus.text = "GPS: Off"
            tvGpsStatus.setTextColor(android.graphics.Color.RED)
        }
        
        validateDeviceReadiness()
    }

    private fun checkInternetStatus() {
        val connectivityManager = getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        
        isInternetEnabled = capabilities != null && (
            capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)
        )
        
        if (isInternetEnabled) {
            tvInternetStatus.text = "Internet: Connected"
            tvInternetStatus.setTextColor(ContextCompat.getColor(this, R.color.green_primary))
        } else {
            tvInternetStatus.text = "Internet: Disconnected"
            tvInternetStatus.setTextColor(android.graphics.Color.RED)
        }
        
        validateDeviceReadiness()
    }

    private fun validateDeviceReadiness() {
        val phoneNumber = prefs.getPhoneNumber()
        val isVerified = prefs.isPhoneVerified()
        
        isPhoneReady = !phoneNumber.isNullOrEmpty() && isVerified && isGpsEnabled && isInternetEnabled
        
        // Update UI visibility based on phone readiness
        val layoutMainActions = findViewById<View>(R.id.layoutMainActions)
        val layoutVerification = findViewById<View>(R.id.layoutVerification)
        
        if (!phoneNumber.isNullOrEmpty()) {
            layoutMainActions.visibility = View.VISIBLE
            layoutVerification.visibility = View.GONE
        } else {
            layoutMainActions.visibility = View.GONE
            layoutVerification.visibility = View.VISIBLE
        }
    }

    private fun loadPhoneInfo() {
        val phoneNumber = prefs.getPhoneNumber()
        
        // Country is usually stored during login, but default to India if missing
        detectedCountry = prefs.getCountryName() ?: "India"
        
        tvDetectedCountry.text = "Country: $detectedCountry"
        tvDetectedPhone.text = "Phone: ${phoneNumber ?: "Not detected"}"
        
        // SYNC CHECK: If prefs say we have a phone, but Firebase says NO USER, force logout
        if (!phoneNumber.isNullOrEmpty() && com.google.firebase.auth.FirebaseAuth.getInstance().currentUser == null) {
            Logger.e("MainActivity", "Session mismatch! Prefs have phone but FirebaseAuth user is null.")
            Toast.makeText(this, "Warning: Firebase Session missing. Data saves may fail.", Toast.LENGTH_LONG).show()
            // changePhoneNumber() // STOP THE LOOP: Don't force logout automatically
            // return
        }
        
        validateDeviceReadiness()
    }

    private fun showChangePhoneConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Change Phone Number")
            .setMessage("Are you sure you want to change your phone number? This will log you out.")
            .setPositiveButton("Yes") { _, _ ->
                changePhoneNumber()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun changePhoneNumber() {
        prefs.clearAll()
        
        // Navigate back to LoginActivity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setupVerification() {
        val swipeBtnVerify = findViewById<com.vjr.tubero.ui.SwipeButton>(R.id.swipeBtnVerify)
        swipeBtnVerify.setOnSwipeCompleteListener {
            // If phone number is still missing, go to LoginActivity
            val phoneNumber = prefs.getPhoneNumber()
            
            if (phoneNumber.isNullOrEmpty()) {
                val intent = Intent(this@MainActivity, LoginActivity::class.java)
                startActivity(intent)
            } else {
                // Already verified, just refresh
                validateDeviceReadiness()
            }
            
            // Reset swipe button
            swipeBtnVerify.progress = 0
        }
    }
    private fun showDeviceNotReadyDialog() {
        val reasons = mutableListOf<String>()
        val phoneNumber = prefs.getPhoneNumber()

        if (phoneNumber.isNullOrEmpty()) {
            reasons.add("Phone number not detected")
        }
        if (!isGpsEnabled) {
            reasons.add("GPS is disabled")
        }
        if (!isInternetEnabled) {
            reasons.add("Internet is disconnected")
        }

        val message = "Your device is not ready for the following reasons:\n\n" + reasons.joinToString("\n- ", prefix = "- ")

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Device Not Ready")
            .setMessage(message)
            .setPositiveButton("Fixed") { _, _ ->
                refreshDeviceStatus()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun refreshDeviceStatus() {
        // detectPhoneInfo() // Removed
        checkGpsStatus()
        checkInternetStatus()
    }

    private fun checkOperatorRegistration() {
        val phoneNumber = prefs.getPhoneNumber()

        if (phoneNumber.isNullOrEmpty()) {
            Toast.makeText(this, "Phone number not detected. Please verify your phone first.", Toast.LENGTH_LONG).show()
            return
        }

        isChecking = true
        try {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            
            db.collection("operators")
                .whereEqualTo("phone", phoneNumber)
                .get()
                .addOnSuccessListener { documents ->
                    if (isFinishing) return@addOnSuccessListener
                    isChecking = false
                    if (!documents.isEmpty) {
                        // Operator exists, check call count
                        val document = documents.documents[0]
                        val callCount = document.getLong("callCount")?.toInt() ?: 0
                        
                        if (callCount >= 50) {
                            // Payment required
                            val intent = Intent(this, PaymentActivity::class.java)
                            startActivity(intent)
                        } else {
                            // Access granted
                            val intent = Intent(this, OperatorDashboardActivity::class.java)
                            startActivity(intent)
                        }
                    } else {
                        // Operator does not exist, ask to register
                        showRegistrationDialog(phoneNumber)
                    }
                }
                .addOnFailureListener { e ->
                    if (isFinishing) return@addOnFailureListener
                    isChecking = false
                    handleDatabaseError(e, "checking operator registration")
                }
        } catch (e: Exception) {
            isChecking = false
            Logger.e("MainActivity", "Error in checkOperatorRegistration", e)
            Toast.makeText(this, "An unexpected error occurred. Please try again.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showRegistrationDialog(phoneNumber: String) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Operator Registration")
            .setMessage("You are not registered as an operator. Do you want to register?")
            .setPositiveButton("Yes") { _, _ ->
                val intent = Intent(this, OperatorRegistrationActivity::class.java)
                intent.putExtra("PHONE_NUMBER", phoneNumber)
                startActivity(intent)
            }
            .setNegativeButton("No", null)
            .show()
    }
    
    private fun checkCustomerAndProceed() {
        val phoneNumber = prefs.getPhoneNumber()

        Logger.d("MainActivity", "Checking customer profile for phone: $phoneNumber")

        if (phoneNumber.isNullOrEmpty()) {
            Logger.e("MainActivity", "Phone number not detected")
            Toast.makeText(this, "Phone number not detected. Please verify your phone first.", Toast.LENGTH_LONG).show()
            return
        }

        isChecking = true
        lifecycleScope.launch {
            try {
                val repository = com.vjr.tubero.data.CustomerRepository()
                val customer = repository.getCustomerByPhone(phoneNumber)
                isChecking = false

                if (customer != null) {
                    // Customer exists, proceed
                    if (isFinishing) return@launch
                    Logger.d("MainActivity", "Customer found: ${customer.name}. Proceeding to MachinerySelection.")
                    navigateToMachinerySelection()
                } else {
                    // New customer, show onboarding
                    if (isFinishing) return@launch
                    Logger.d("MainActivity", "Customer not found. Showing onboarding.")
                    showCustomerOnboarding(phoneNumber)
                }
            } catch (e: Exception) {
                isChecking = false
                Logger.e("MainActivity", "Error in checkCustomerAndProceed", e)
                runOnUiThread {
                    if (!isFinishing) {
                        handleDatabaseError(e, "checking customer profile")
                    }
                }
            }
        }
    }

    private fun showCustomerOnboarding(phoneNumber: String) {
        val bottomSheetDialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_bottom_sheet_customer_onboarding, null)
        bottomSheetDialog.setContentView(view)

        val etName = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCustomerName)
        val etEmail = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etCustomerEmail)
        val btnContinue = view.findViewById<Button>(R.id.btnContinue)

        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Name is required"
                return@setOnClickListener
            }

            // Save customer
            val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            val customerId = currentUser?.uid ?: java.util.UUID.randomUUID().toString()
            
            Logger.d("MainActivity", "Attempting to save customer. Auth UID: ${currentUser?.uid}, Document ID: $customerId")
            
            val newCustomer = com.vjr.tubero.data.Customer(
                id = customerId,
                name = name,
                email = email,
                phone = phoneNumber,
                country = detectedCountry
            )
            
            Logger.d("MainActivity", "Customer Data: $newCustomer")

            lifecycleScope.launch {
                val repository = com.vjr.tubero.data.CustomerRepository()
                val success = repository.saveCustomer(newCustomer)
                
                if (success) {
                    if (isFinishing) return@launch
                    Logger.d("MainActivity", "Customer saved successfully!")
                    bottomSheetDialog.dismiss()
                    // Toast.makeText(this@MainActivity, "Profile created!", Toast.LENGTH_SHORT).show()
                    navigateToMachinerySelection()
                } else {
                     Logger.e("MainActivity", "Failed to save customer. Check Firestore Rules or Permissions.")
                     Toast.makeText(this@MainActivity, "Failed to save profile. Permission Denied?", Toast.LENGTH_LONG).show()
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun navigateToMachinerySelection() {
        val intent = Intent(this, MachinerySelectionActivity::class.java)
        intent.putExtra("SELECTED_COUNTRY", detectedCountry)
        startActivity(intent)
    }

    private fun handleDatabaseError(e: Exception, action: String) {
        Logger.e("MainActivity", "Database error while $action", e)
        
        val errorMessage = when {
            e is com.google.firebase.firestore.FirebaseFirestoreException -> {
                when (e.code) {
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAVAILABLE ->
                        "Cannot connect to database. Please check your internet connection."
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        "Permission denied. Please contact support."
                    com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                        "Authentication required. Please restart the app."
                    else ->
                        "Database error while $action. Please try again."
                }
            }
            e.message?.contains("network", ignoreCase = true) == true ->
                "Network error. Please check your internet connection."
            else ->
                "An error occurred while $action. Please try again."
        }
        
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    }
}
