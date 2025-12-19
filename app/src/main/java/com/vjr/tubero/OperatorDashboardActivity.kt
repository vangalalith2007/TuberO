package com.vjr.tubero

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.OnBackPressedCallback
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.data.Operator
import com.vjr.tubero.data.Inventory
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.vjr.tubero.adapter.DashboardMachineryAdapter
import com.vjr.tubero.adapter.MachineryDisplayItem
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager

class OperatorDashboardActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var switchOnline: SwitchMaterial
    private lateinit var tvStatus: TextView
    private lateinit var btnShowAlerts: Button
    private lateinit var loadingOverlay: View
    private lateinit var googleMap: GoogleMap
    
    private var currentOperator: Operator? = null
    private var currentMarker: Marker? = null
    private val db = FirebaseFirestore.getInstance()
    private lateinit var prefs: PreferenceManager
    
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_dashboard)

        // Initialize views
        switchOnline = findViewById(R.id.switchOnline)
        tvStatus = findViewById(R.id.tvStatus)
        btnShowAlerts = findViewById(R.id.btnShowAlerts)
        loadingOverlay = findViewById(R.id.loadingOverlay)
        
        prefs = PreferenceManager(this)

        // Setup map
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Disable switch initially to prevent updates before operator is loaded
        switchOnline.isEnabled = false

        // Load local state first for UI feedback
        val isOnlineLocal = prefs.isOperatorOnline()
        
        // Set initial UI state from local prefs WITHOUT triggering listener
        switchOnline.setOnCheckedChangeListener(null)
        switchOnline.isChecked = isOnlineLocal
        updateStatusText(isOnlineLocal)

        // Setup listener
        switchOnline.setOnCheckedChangeListener { _, isChecked ->
            updateOnlineStatus(isChecked)
        }

        btnShowAlerts.setOnClickListener {
            val intent = Intent(this, OperatorAlertsActivity::class.java)
            currentOperator?.let { op ->
                intent.putExtra("OPERATOR_ID", op.id)
            }
            startActivity(intent)
        }
        
        // Handle Back Press
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isLoading) {
                    // Block back press while loading
                    return
                }
                showExitConfirmationDialog()
            }
        })

        // Load operator data from DB
        loadOperatorData()
    }
    
    private fun showExitConfirmationDialog() {
        val isOnline = switchOnline.isChecked
        val statusText = if (isOnline) "ONLINE" else "OFFLINE"
        val message = "You are currently $statusText.\n\nWhat would you like to do?"

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Exit Options")
            .setMessage(message)
            .setPositiveButton("Exit App") { _, _ ->
                finishAffinity() // Close the entire app
            }
            .setNeutralButton("Go to Login") { _, _ ->
                // Navigate back to MainActivity (Login/Role Selection)
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        // Update map based on current switch state
        val isOnlineLocal = prefs.isOperatorOnline()
        updateMapUI(isOnlineLocal)
    }
    
    override fun onPause() {
        super.onPause()
        // Save current state on exit
        prefs.setOperatorOnline(switchOnline.isChecked)
    }

    private fun loadOperatorData() {
        val phoneNumber = prefs.getPhoneNumber()
        val isOnlineLocal = prefs.isOperatorOnline()

        if (phoneNumber.isNullOrEmpty()) {
            Logger.e("OperatorDashboard", "Phone number not found in preferences")
            finish()
            return
        }

        setLoadingState(true)
        tvStatus.text = "Loading..."
        tvStatus.setTextColor(Color.BLACK)
        
        db.collection("operators")
            .whereEqualTo("phone", phoneNumber)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                setLoadingState(false)
                if (!documents.isEmpty) {
                    val document = documents.documents[0]
                    currentOperator = document.toObject(Operator::class.java)
                    
                    currentOperator?.let { op ->
                        // Self-Healing Sync Logic
                        if (isOnlineLocal && !op.isOnline) {
                            // Local says Online, Server says Offline.
                            // Assume Server is stale or field is missing. Push Local -> Server.
                            Logger.d("OperatorDashboard", "Syncing status: Local=Online, Server=Offline. Pushing local state.")
                            updateOnlineStatus(true)
                        } else {
                            // Server Wins (Normal case or Server is Online)
                            // Update Local Prefs to match Server
                            prefs.setOperatorOnline(op.isOnline)
                            
                            // Update UI
                            switchOnline.setOnCheckedChangeListener(null)
                            switchOnline.isChecked = op.isOnline
                            updateStatusText(op.isOnline)
                            switchOnline.isEnabled = true
                            
                            switchOnline.setOnCheckedChangeListener { _, isChecked ->
                                updateOnlineStatus(isChecked)
                            }
                            
                            updateMapUI(op.isOnline)
                            
                            // Load machinery details
                            loadMachineryDetails(op.id)
                        }
                    }
                } else {
                    Logger.e("OperatorDashboard", "Operator profile not found for phone: $phoneNumber")
                    finish()
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                setLoadingState(false)
                Logger.e("OperatorDashboard", "Error loading operator data", e)
                Toast.makeText(this, "Error loading profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun loadMachineryDetails(operatorId: String) {
        val rvMachineryDetails = findViewById<RecyclerView>(R.id.rvMachineryDetails)
        rvMachineryDetails.layoutManager = LinearLayoutManager(this)
        
        db.collection("inventory")
            .whereEqualTo("operator_id", operatorId)
            .get()
            .addOnSuccessListener { inventoryDocs ->
                if (isFinishing) return@addOnSuccessListener
                for (document in inventoryDocs) {
                    val inventory = document.toObject(Inventory::class.java)
                    if (inventory.machinery_type_id.isEmpty() || inventory.capacity_class.isEmpty()) {
                        Logger.d("OperatorDashboard", "Inventory ${inventory.id} is missing denormalized fields. Healing...")
                        healInventoryItem(inventory.id, inventory.variant_id)
                    }
                }

                val variantIds = inventoryDocs.documents.mapNotNull { it.getString("variant_id") }
                if (variantIds.isEmpty()) {
                    return@addOnSuccessListener
                }

                fetchVariantDetails(variantIds, rvMachineryDetails)
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorDashboard", "Failed to load machinery details", e)
            }
    }

    private fun healInventoryItem(inventoryId: String, variantId: String) {
        db.collection("machinery_variants").document(variantId).get()
            .addOnSuccessListener { variantDoc ->
                if (isFinishing) return@addOnSuccessListener
                if (variantDoc.exists()) {
                    val typeId = variantDoc.getString("type_id") ?: ""
                    val capacityClass = variantDoc.getString("capacity_class") ?: ""
                    if (typeId.isNotEmpty() && capacityClass.isNotEmpty()) {
                        db.collection("inventory").document(inventoryId)
                            .update(
                                "machinery_type_id", typeId,
                                "capacity_class", capacityClass
                            )
                            .addOnSuccessListener {
                                Logger.d("OperatorDashboard", "Successfully healed inventory item $inventoryId")
                            }
                    }
                }
            }
    }

    private fun fetchVariantDetails(variantIds: List<String>, recyclerView: RecyclerView) {
        val displayItems = arrayOfNulls<MachineryDisplayItem>(variantIds.size)
        var completedFetches = 0

        for ((index, variantId) in variantIds.withIndex()) {
            db.collection("machinery_variants").document(variantId).get()
                .addOnSuccessListener { document ->
                    if (isFinishing) return@addOnSuccessListener
                    if (document.exists()) {
                        val typeId = document.getString("type_id") ?: ""
                        val capacityClass = document.getString("capacity_class") ?: "Unknown"
                        val make = document.getString("make") ?: "Unknown"
                        val model = document.getString("model") ?: "Unknown"
                        val makeModel = "$make $model"

                        if (typeId.isNotEmpty()) {
                             displayItems[index] = MachineryDisplayItem(typeId, capacityClass, makeModel)
                             completedFetches++
                             checkCompletion(completedFetches, variantIds.size, displayItems, recyclerView)
                        } else {
                             displayItems[index] = MachineryDisplayItem("", capacityClass, makeModel)
                             completedFetches++
                             checkCompletion(completedFetches, variantIds.size, displayItems, recyclerView)
                        }
                    } else {
                        completedFetches++
                        checkCompletion(completedFetches, variantIds.size, displayItems, recyclerView)
                    }
                }
                .addOnFailureListener { e ->
                    if (isFinishing) return@addOnFailureListener
                    Logger.e("OperatorDashboard", "Error fetching variant details for $variantId", e)
                    completedFetches++
                    checkCompletion(completedFetches, variantIds.size, displayItems, recyclerView)
                }
        }
    }

    private fun checkCompletion(completed: Int, total: Int, items: Array<MachineryDisplayItem?>, recyclerView: RecyclerView) {
        if (completed == total) {
            val validItems = items.filterNotNull()
            recyclerView.adapter = DashboardMachineryAdapter(validItems)
        }
    }

    private fun updateOnlineStatus(isOnline: Boolean) {
        val operator = currentOperator
        if (operator == null) {
            Logger.e("OperatorDashboard", "Cannot update status: currentOperator is null")
            // Revert switch visually without triggering listener
            switchOnline.setOnCheckedChangeListener(null)
            switchOnline.isChecked = !isOnline
            switchOnline.setOnCheckedChangeListener { _, isChecked -> updateOnlineStatus(isChecked) }
            return
        }

        // 1. Optimistic Update: Update Local Prefs and UI immediately
        prefs.setOperatorOnline(isOnline)
        
        updateStatusText(isOnline)
        updateMapUI(isOnline) // Pass explicit status

        // 2. Show Blocking Overlay
        setLoadingState(true)
        switchOnline.isEnabled = false

        // 3. Update Firestore
        db.collection("operators").document(operator.id)
            .update("isOnline", isOnline)
            .addOnSuccessListener {
                if (isFinishing) return@addOnSuccessListener
                setLoadingState(false)
                switchOnline.isEnabled = true
                currentOperator = operator.copy(isOnline = isOnline)
                Logger.d("OperatorDashboard", "Successfully updated online status to $isOnline")
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                setLoadingState(false)
                switchOnline.isEnabled = true
                Logger.e("OperatorDashboard", "Failed to update online status", e)
                Toast.makeText(this, "Failed to update status: ${e.message}", Toast.LENGTH_LONG).show()
                
                // 4. Revert on Failure
                // Revert Local Prefs
                prefs.setOperatorOnline(!isOnline)
                
                // Revert UI without triggering listener
                switchOnline.setOnCheckedChangeListener(null)
                switchOnline.isChecked = !isOnline
                switchOnline.setOnCheckedChangeListener { _, isChecked -> updateOnlineStatus(isChecked) }
                
                updateStatusText(!isOnline)
                updateMapUI(!isOnline) // Revert map
            }
    }
    
    private fun setLoadingState(loading: Boolean) {
        isLoading = loading
        loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun updateStatusText(isOnline: Boolean) {
        if (isOnline) {
            tvStatus.text = "You are currently Broadcasting Location"
            tvStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
            switchOnline.text = "Go Offline"
        } else {
            tvStatus.text = "You are currently Offline"
            tvStatus.setTextColor(Color.GRAY)
            switchOnline.text = "Go Online"
        }
    }

    private fun updateMapUI(isOnline: Boolean) {
        if (!::googleMap.isInitialized) return
        
        val operator = currentOperator ?: return

        googleMap.clear()
        
        if (isOnline) {
            val lat = operator.lat
            val lng = operator.lng
            
            if (lat != 0.0 && lng != 0.0) {
                val position = LatLng(lat, lng)
                currentMarker = googleMap.addMarker(
                    MarkerOptions()
                        .position(position)
                        .title("Your Location")
                )
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f))
            } else {
                Logger.e("OperatorDashboard", "Location coordinates missing for operator: ${operator.id}")
            }
        } else {
            // Offline: Show empty map or default view
            val lat = operator.lat
            val lng = operator.lng
            if (lat != 0.0 && lng != 0.0) {
                val position = LatLng(lat, lng)
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 10f))
            }
        }
    }
}
