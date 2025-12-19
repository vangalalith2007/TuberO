package com.vjr.tubero

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.adapter.OperatorAdapter
import com.vjr.tubero.data.Inventory
import com.vjr.tubero.data.Operator
import com.vjr.tubero.data.OperatorAlert
import com.vjr.tubero.utils.LocationUtils
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class OperatorListActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: OperatorAdapter
    private lateinit var googleMap: GoogleMap
    private lateinit var spinnerRadius: Spinner
    private lateinit var btnSetAlerts: Button
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tvStatusMessage: TextView
    private lateinit var prefs: PreferenceManager
    
    private val operatorList = mutableListOf<Operator>()
    private val allOperators = mutableListOf<Operator>()
    private var variantId: String = ""
    private var machineryTypeName: String = ""
    private var capacityClass: String = ""
    private var userLocation: Location? = null
    private var selectedRadius: Double = Double.MAX_VALUE // Default to "All"
    
    // Call tracking
    private val callRepository = com.vjr.tubero.data.CallRepository()
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_list)

        // Get data from intent
        variantId = intent.getStringExtra("VARIANT_ID") ?: ""
        machineryTypeName = intent.getStringExtra("MACHINERY_TYPE_NAME") ?: ""
        capacityClass = intent.getStringExtra("CAPACITY_CLASS") ?: ""

        recyclerView = findViewById(R.id.rvOperators)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        spinnerRadius = findViewById(R.id.spinnerRadius)
        btnSetAlerts = findViewById(R.id.btnSetAlerts)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        tvStatusMessage = findViewById<TextView>(R.id.tvStatusMessage)
        prefs = PreferenceManager(this)

        // Setup radius spinner
        setupRadiusSpinner()
        
        // Setup Set Alerts button
        btnSetAlerts.setOnClickListener {
            registerAlert()
        }

        // Setup map
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Request location permission and get location
        requestLocationPermission()
    }
    
    override fun onResume() {
        super.onResume()
        checkForPendingCallFeedback()
    }

    private fun setupRadiusSpinner() {
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.radius_options,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRadius.adapter = adapter
        
        // Set default to "All" (last item)
        spinnerRadius.setSelection(3)
        
        spinnerRadius.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedRadius = when (position) {
                    0 -> 5.0  // 5 km
                    1 -> 10.0 // 10 km
                    2 -> 50.0 // 50 km
                    else -> Double.MAX_VALUE // All
                }
                filterOperatorsByRadius()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getUserLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserLocation()
            } else {
                updateStatusMessage("Location permission denied. Showing all operators.")
                loadOperators()
            }
        }
    }

    private fun getUserLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (isFinishing) return@addOnSuccessListener
                userLocation = location
                if (location != null) {
                    // Enable user location on map
                    if (::googleMap.isInitialized) {
                        googleMap.isMyLocationEnabled = true
                    }
                }
                loadOperators()
            }.addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorList", "Failed to get user location", e)
                updateStatusMessage("Failed to get location. Showing all operators.")
                loadOperators()
            }
        } else {
            loadOperators()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // Enable user location if permission granted
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            googleMap.isMyLocationEnabled = true
        }
        
        // Add markers for operators once they're loaded
        if (operatorList.isNotEmpty()) {
            addMarkersToMap()
        }
    }

    private fun addMarkersToMap() {
        if (!::googleMap.isInitialized) return
        
        googleMap.clear()
        val boundsBuilder = LatLngBounds.Builder()
        var hasMarkers = false
        
        for (operator in operatorList) {
            val position = LatLng(operator.lat, operator.lng)
            googleMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(operator.name)
                    .snippet(operator.phone)
            )
            boundsBuilder.include(position)
            hasMarkers = true
        }
        
        // Include user location in bounds if available
        userLocation?.let {
            boundsBuilder.include(LatLng(it.latitude, it.longitude))
            hasMarkers = true
        }
        
        // Move camera to show all markers
        if (hasMarkers) {
            try {
                val bounds = boundsBuilder.build()
                val padding = 100 // padding in pixels
                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding))
            } catch (e: Exception) {
                // If only one point, just move to that location
                if (operatorList.size == 1) {
                    val position = LatLng(operatorList[0].lat, operatorList[0].lng)
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 12f))
                } else if (userLocation != null) {
                    val position = LatLng(userLocation?.latitude ?: 0.0, userLocation?.longitude ?: 0.0)
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 12f))
                }
            }
        }
    }

    private fun filterOperatorsByRadius() {
        operatorList.clear()
        
        if (userLocation == null || selectedRadius == Double.MAX_VALUE) {
            // No location or "All" selected - show all operators
            operatorList.addAll(allOperators)
        } else {
            // Filter by radius
            for (operator in allOperators) {
                val distance = LocationUtils.calculateDistance(
                    userLocation!!.latitude,
                    userLocation!!.longitude,
                    operator.lat,
                    operator.lng
                )
                Logger.d("OperatorList", "Distance to ${operator.name}: $distance km (Selected Radius: $selectedRadius)")
                if (distance <= selectedRadius) {
                    operatorList.add(operator)
                }
            }
        }
        
        Logger.d("OperatorList", "Final filtered list size: ${operatorList.size}")
        
        // Always create and set adapter with call callback
        adapter = OperatorAdapter(operatorList) { operator ->
            handleCallInitiated(operator)
        }
        recyclerView.adapter = adapter
        
        addMarkersToMap()
        
        if (operatorList.isEmpty()) {
            if (selectedRadius != Double.MAX_VALUE) {
                updateStatusMessage("No operators found within ${selectedRadius.toInt()} km", true)
            } else {
                updateStatusMessage("No operators found for this selection", true)
            }
        } else {
            updateStatusMessage("Found ${operatorList.size} operator(s)")
        }
    }

    private fun updateStatusMessage(message: String, isError: Boolean = false) {
        tvStatusMessage.text = message
        if (isError) {
            tvStatusMessage.setTextColor(android.graphics.Color.RED)
        } else {
            tvStatusMessage.setTextColor(ContextCompat.getColor(this, R.color.green_primary))
        }
    }

    private fun loadOperators() {
        val db = FirebaseFirestore.getInstance()
        
        if (variantId.isEmpty()) {
            Logger.e("OperatorList", "Error - Variant ID is missing")
            return
        }

        // Handle "ANY" variant selection
        if (variantId == "ANY") {
            val typeId = intent.getStringExtra("MACHINERY_TYPE_ID") ?: ""
            if (typeId.isNotEmpty() && capacityClass.isNotEmpty()) {
                Logger.d("OperatorList", "Loading ANY operators for Type: $typeId, Capacity: $capacityClass")
                loadOperatorsForAnyVariant(typeId, capacityClass)
            } else {
                Logger.e("OperatorList", "Missing Type ID or Capacity for ANY search")
            }
            return
        }
        
        Logger.d("OperatorList", "Loading operators for variant: $variantId")
        updateStatusMessage("Searching for operators...")
        
        // First, get inventory items for this variant
        db.collection("inventory")
            .whereEqualTo("variant_id", variantId)
            .whereEqualTo("available_for_rent", true)
            .get()
            .addOnSuccessListener { inventoryDocs ->
                if (isFinishing) return@addOnSuccessListener
                val operatorIds = mutableListOf<String>()
                
                for (document in inventoryDocs) {
                    val inventory = document.toObject(Inventory::class.java)
                    if (!operatorIds.contains(inventory.operator_id)) {
                        operatorIds.add(inventory.operator_id)
                    }
                }

                Logger.d("OperatorList", "Found ${inventoryDocs.size()} inventory items, ${operatorIds.size} unique operators")

                // Now fetch operators
                if (operatorIds.isNotEmpty()) {
                    fetchOperators(operatorIds)
                } else {
                    Logger.d("OperatorList", "No operators available for this variant")
                    updateStatusMessage("No operators available for this variant", true)
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorList", "Error loading inventory", e)
                updateStatusMessage("Error loading data: ${e.message}", true)
            }
    }

    private fun loadOperatorsForAnyVariant(typeId: String, capacityClass: String) {
        val db = FirebaseFirestore.getInstance()
        
        Logger.d("OperatorList", "Querying inventory directly for Type: $typeId, Capacity: $capacityClass")
        updateStatusMessage("Searching for any available operators...")
        
        // Optimized Query: Search inventory directly using denormalized fields
        db.collection("inventory")
            .whereEqualTo("machinery_type_id", typeId)
            .whereEqualTo("capacity_class", capacityClass)
            .whereEqualTo("available_for_rent", true)
            .get()
            .addOnSuccessListener { inventoryDocs ->
                 if (isFinishing) return@addOnSuccessListener
                 val operatorIds = mutableListOf<String>()
                
                for (document in inventoryDocs) {
                    val inventory = document.toObject(Inventory::class.java)
                    if (!operatorIds.contains(inventory.operator_id)) {
                        operatorIds.add(inventory.operator_id)
                    }
                }
                
                Logger.d("OperatorList", "Found ${operatorIds.size} operators for ANY search (Optimized)")
                
                if (operatorIds.isNotEmpty()) {
                    fetchOperators(operatorIds)
                } else {
                    Logger.d("OperatorList", "No operators found for ANY search")
                    updateStatusMessage("No operators found for this machinery type", true)
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorList", "Error loading inventory for ANY", e)
                updateStatusMessage("Error: ${e.message}", true)
            }
    }

    private fun fetchOperators(operatorIds: List<String>) {
        val db = FirebaseFirestore.getInstance()
        allOperators.clear()
        var completedFetches = 0

        android.util.Log.d("TuberODebug", "OperatorListActivity: Fetching details for ${operatorIds.size} operators")
        updateStatusMessage("Fetching details for ${operatorIds.size} operators...")

        for (operatorId in operatorIds) {
            db.collection("operators")
                .document(operatorId)
                .get()
                .addOnSuccessListener { document ->
                    if (isFinishing) return@addOnSuccessListener
                    completedFetches++
                    if (document.exists()) {
                        val operator = document.toObject(Operator::class.java)
                        Logger.d("OperatorList", "Fetched operator: ${operator?.name}, isOnline: ${operator?.isOnline}")
                        if (operator != null) {
                            if (operator.isOnline) {
                                Logger.d("OperatorList", "Operator ${operator.name} ($operatorId) is ONLINE. Adding to list.")
                                allOperators.add(operator)
                            } else {
                                Logger.d("OperatorList", "Operator ${operator.name} ($operatorId) is OFFLINE. Skipping.")
                            }
                        } else {
                             Logger.e("OperatorList", "Operator document exists but failed to parse for ID: $operatorId")
                        }
                    } else {
                        Logger.e("OperatorList", "Operator document not found for ID: $operatorId")
                    }
                    
                    // Update adapter and map when all fetches are done
                    if (completedFetches == operatorIds.size) {
                        Logger.d("OperatorList", "All fetches completed. Loaded ${allOperators.size} online operators.")
                        filterOperatorsByRadius()
                    }
                }
                .addOnFailureListener { e ->
                    if (isFinishing) return@addOnFailureListener
                    completedFetches++
                    Logger.e("OperatorList", "Error loading operator $operatorId", e)
                    
                    // Even on failure, check if we are done
                    if (completedFetches == operatorIds.size) {
                        Logger.d("OperatorList", "All fetches completed (with errors). Loaded ${allOperators.size} online operators.")
                        filterOperatorsByRadius()
                    }
                }
        }
    }
    
    private fun registerAlert() {
        val phoneNumber = prefs.getPhoneNumber()
        
        if (phoneNumber.isNullOrEmpty()) {
            Logger.e("OperatorList", "Phone number not detected for alert registration")
            return
        }
        
        if (machineryTypeName.isEmpty() || capacityClass.isEmpty()) {
            // Toast.makeText(
            //     this,
            //     "Missing machinery information. Please try again.",
            //     Toast.LENGTH_SHORT
            // ).show()
            return
        }

        // Navigate to SetAlertActivity
        val intent = android.content.Intent(this, SetAlertActivity::class.java)
        intent.putExtra("MACHINERY_TYPE", machineryTypeName)
        intent.putExtra("CAPACITY_CLASS", capacityClass)
        intent.putExtra("PHONE_NUMBER", phoneNumber)
        intent.putExtra("RADIUS", selectedRadius)
        startActivity(intent)
    }
    
    /**
     * Handle call initiation - log the call to Firestore
     */
    private fun handleCallInitiated(operator: Operator) {
        val customerId = prefs.getPhoneNumber() ?: ""
        
        if (customerId.isEmpty()) {
            Logger.e("OperatorList", "Customer ID not found for call logging")
            return
        }
        
        // Create call log
        val callLog = com.vjr.tubero.data.CallLog(
            customerId = customerId,
            operatorId = operator.id,
            operatorPhone = operator.phone,
            timestamp = System.currentTimeMillis(),
            status = com.vjr.tubero.data.CallStatus.PENDING.name,
            machineryType = machineryTypeName,
            capacityClass = capacityClass
        )
        
        // Log call asynchronously
        lifecycleScope.launch {
            val callLogId = callRepository.logCall(callLog)
            if (callLogId.isNotEmpty()) {
                // Store pending call info for feedback dialog
                prefs.setPendingCall(callLogId, operator.name)
                Logger.d("OperatorList", "Call logged: $callLogId")
            }
        }
    }
    
    /**
     * Check for pending call feedback when activity resumes
     */
    private fun checkForPendingCallFeedback() {
        val pendingCallLogId = prefs.getPendingCallLogId()
        val operatorName = prefs.getPendingCallOperatorName() ?: "Operator"
        
        if (!pendingCallLogId.isNullOrEmpty()) {
            // Launch CallFeedbackActivity instead of dialog
            val intent = android.content.Intent(this, CallFeedbackActivity::class.java)
            intent.putExtra("CALL_LOG_ID", pendingCallLogId)
            intent.putExtra("OPERATOR_NAME", operatorName)
            startActivity(intent)
        }
    }
    
    /**
     * Handle call feedback submission (kept for backward compatibility, but now handled in CallFeedbackActivity)
     */
    private fun handleCallFeedback(callLogId: String, status: com.vjr.tubero.data.CallStatus) {
        lifecycleScope.launch {
            // Update call status
            val updated = callRepository.updateCallStatus(callLogId, status)
            
            if (updated) {
                // If call was attended, increment operator's call count
                if (status == com.vjr.tubero.data.CallStatus.ATTENDED) {
                    // Get operator ID from call log
                    val callLog = callRepository.getCallLogById(callLogId)
                    if (callLog != null) {
                        val incremented = callRepository.incrementOperatorCallCount(callLog.operatorId)
                        if (incremented) {
                            Logger.d("OperatorList", "Operator call count incremented")
                        }
                    }
                }
                
                // Clear pending call from preferences
                prefs.clearPendingCall()
                
                Logger.d("OperatorList", "Call feedback recorded: ${status.name}")
            }
        }
    }
}
