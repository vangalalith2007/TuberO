package com.vjr.tubero

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.data.Inventory
import com.vjr.tubero.data.MachineryType
import com.vjr.tubero.data.MachineryVariant
import com.vjr.tubero.data.Operator
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager

class OperatorRegistrationActivity : AppCompatActivity() {

    private lateinit var etName: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var spinnerMachineryType: Spinner
    private lateinit var spinnerCapacityClass: Spinner
    private lateinit var actvCapacityValue: AutoCompleteTextView
    private lateinit var spinnerMake: Spinner
    private lateinit var actvModel: AutoCompleteTextView
    private lateinit var tvLocationStatus: TextView
    private lateinit var btnCaptureLocation: Button
    private lateinit var btnRegister: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var prefs: PreferenceManager

    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0
    private var isLocationCaptured = false
    
    private val machineryTypes = mutableListOf<MachineryType>()
    private val allVariantsForType = mutableListOf<MachineryVariant>()
    private var selectedVariantId: String = ""

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1003
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_registration)

        // Initialize views
        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        spinnerMachineryType = findViewById(R.id.spinnerMachineryType)
        spinnerCapacityClass = findViewById(R.id.spinnerCapacityClass)
        actvCapacityValue = findViewById(R.id.actvCapacityValue)
        spinnerMake = findViewById(R.id.spinnerMake)
        actvModel = findViewById(R.id.actvModel)
        tvLocationStatus = findViewById(R.id.tvLocationStatus)
        btnCaptureLocation = findViewById(R.id.btnCaptureLocation)
        btnRegister = findViewById(R.id.btnRegister)
        progressBar = findViewById(R.id.progressBar)
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        prefs = PreferenceManager(this)

        // Get phone number from intent or prefs
        val phoneNumber = intent.getStringExtra("PHONE_NUMBER") ?: prefs.getPhoneNumber() ?: ""
        etPhone.setText(phoneNumber)

        // Setup listeners
        btnCaptureLocation.setOnClickListener {
            checkLocationPermissionAndGetLocation()
        }

        btnRegister.setOnClickListener {
            registerOperator()
        }
        
        // Load machinery types
        loadMachineryTypes()
        
        // Auto-capture location on start
        checkLocationPermissionAndGetLocation()
    }
    
    private fun loadMachineryTypes() {
        val db = FirebaseFirestore.getInstance()
        db.collection("machinery_types")
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                machineryTypes.clear()
                val typeNames = mutableListOf<String>()
                
                for (document in documents) {
                    val type = document.toObject(MachineryType::class.java)
                    machineryTypes.add(type)
                    typeNames.add(type.name)
                }
                
                val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, typeNames)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerMachineryType.adapter = adapter
                
                spinnerMachineryType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        if (machineryTypes.isNotEmpty()) {
                            loadVariantsForType(machineryTypes[position].id)
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorRegistration", "Error loading machinery types", e)
            }
    }

    private fun loadVariantsForType(typeId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("machinery_variants")
            .whereEqualTo("type_id", typeId)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                allVariantsForType.clear()
                for (document in documents) {
                    val variant = document.toObject(MachineryVariant::class.java)
                    allVariantsForType.add(variant)
                }
                
                // Start the cascade: Populate Capacity Class
                populateCapacityClasses()
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorRegistration", "Error loading variants for type $typeId", e)
            }
    }
    
    private fun populateCapacityClasses() {
        // Reset subsequent fields
        actvCapacityValue.setText("")
        actvModel.setText("")
        selectedVariantId = ""
        
        val capacityClasses = allVariantsForType.map { it.capacity_class }.distinct().sorted()
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, capacityClasses)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCapacityClass.adapter = adapter
        
        spinnerCapacityClass.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedClass = capacityClasses[position]
                populateCapacityValues(selectedClass)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun populateCapacityValues(capacityClass: String) {
        // Reset subsequent fields
        actvCapacityValue.setText("")
        actvModel.setText("")
        selectedVariantId = ""
        
        val filteredVariants = allVariantsForType.filter { it.capacity_class == capacityClass }
        val capacityValues = filteredVariants.map { it.capacity_value }.distinct().sorted()
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, capacityValues)
        actvCapacityValue.setAdapter(adapter)
        
        actvCapacityValue.setOnItemClickListener { _, _, position, _ ->
            val selectedValue = adapter.getItem(position) ?: return@setOnItemClickListener
            populateMakes(capacityClass, selectedValue)
        }
        
        // If only one value, auto-select it? Maybe better to let user select.
        // But we need to trigger the next step.
        if (capacityValues.size == 1) {
            actvCapacityValue.setText(capacityValues[0], false)
            populateMakes(capacityClass, capacityValues[0])
        }
    }
    
    private fun populateMakes(capacityClass: String, capacityValue: String) {
        // Reset subsequent fields
        actvModel.setText("")
        selectedVariantId = ""
        
        val filteredVariants = allVariantsForType.filter { 
            it.capacity_class == capacityClass && it.capacity_value == capacityValue 
        }
        val makes = filteredVariants.map { it.make }.distinct().sorted()
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, makes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMake.adapter = adapter
        
        spinnerMake.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedMake = makes[position]
                populateModels(capacityClass, capacityValue, selectedMake)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun populateModels(capacityClass: String, capacityValue: String, make: String) {
        // Reset subsequent fields
        actvModel.setText("")
        selectedVariantId = ""
        
        val filteredVariants = allVariantsForType.filter { 
            it.capacity_class == capacityClass && 
            it.capacity_value == capacityValue &&
            it.make == make
        }
        val models = filteredVariants.map { it.model }.distinct().sorted()
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, models)
        actvModel.setAdapter(adapter)
        
        actvModel.setOnItemClickListener { _, _, position, _ ->
            val selectedModel = adapter.getItem(position) ?: return@setOnItemClickListener
            
            // Find the specific variant ID
            val variant = filteredVariants.find { it.model == selectedModel }
            if (variant != null) {
                selectedVariantId = variant.id
            }
        }
        
        if (models.size == 1) {
            actvModel.setText(models[0], false)
            val variant = filteredVariants.find { it.model == models[0] }
            if (variant != null) {
                selectedVariantId = variant.id
            }
        }
    }

    private fun checkLocationPermissionAndGetLocation() {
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
            getLocation()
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
                getLocation()
            } else {
                // Toast.makeText(this, "Location permission is required to register", Toast.LENGTH_LONG).show()
                tvLocationStatus.text = "Permission denied"
            }
        }
    }

    private fun getLocation() {
        tvLocationStatus.text = "Capturing location..."
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (isFinishing) return@addOnSuccessListener
                if (location != null) {
                    currentLat = location.latitude
                    currentLng = location.longitude
                    isLocationCaptured = true
                    tvLocationStatus.text = "Location captured: ${String.format("%.4f", currentLat)}, ${String.format("%.4f", currentLng)}"
                    tvLocationStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_dark))
                    Logger.d("OperatorRegistration", "Location captured: $currentLat, $currentLng")
                } else {
                    tvLocationStatus.text = "Failed to get location. Ensure GPS is on."
                    tvLocationStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
                    Logger.e("OperatorRegistration", "Failed to get location: location is null")
                }
            }.addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                tvLocationStatus.text = "Error getting location: ${e.message}"
                tvLocationStatus.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_dark))
                Logger.e("OperatorRegistration", "Error getting location", e)
            }
        }
    }

    private fun registerOperator() {
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Name is required"
            return
        }

        if (phone.isEmpty()) {
            // Toast.makeText(this, "Phone number is missing", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Check if machinery details are entered
        val capacityValue = actvCapacityValue.text.toString().trim()
        val model = actvModel.text.toString().trim()
        
        if (capacityValue.isEmpty() || model.isEmpty()) {
             // Toast.makeText(this, "Please complete all machinery details", Toast.LENGTH_SHORT).show()
             return
        }

        if (!isLocationCaptured) {
            // Toast.makeText(this, "Please capture your location first", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnRegister.isEnabled = false

        val db = FirebaseFirestore.getInstance()
        
        // Check if operator already exists
        db.collection("operators")
            .whereEqualTo("phone", phone)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                if (!documents.isEmpty) {
                    progressBar.visibility = View.GONE
                    btnRegister.isEnabled = true
                    Logger.d("OperatorRegistration", "Operator already exists for phone: $phone")
                    Toast.makeText(this, "Operator with this phone already exists", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    // If variant ID is known, proceed. If not, create new variant.
                    if (selectedVariantId.isNotEmpty()) {
                        val variant = allVariantsForType.find { it.id == selectedVariantId }
                        if (variant != null) {
                            saveNewOperator(db, name, phone, selectedVariantId, variant.type_id, variant.capacity_class)
                        } else {
                            // Should not happen if UI is consistent
                            Logger.e("OperatorRegistration", "Selected variant ID $selectedVariantId not found in local list")
                            progressBar.visibility = View.GONE
                            btnRegister.isEnabled = true
                        }
                    } else {
                        createNewVariantAndRegister(db, name, phone)
                    }
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
                Logger.e("OperatorRegistration", "Error checking registration", e)
                Toast.makeText(this, "Error checking registration: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun createNewVariantAndRegister(db: FirebaseFirestore, name: String, phone: String) {
        val typePosition = spinnerMachineryType.selectedItemPosition
        val classPosition = spinnerCapacityClass.selectedItemPosition
        val makePosition = spinnerMake.selectedItemPosition
        
        if (typePosition == AdapterView.INVALID_POSITION || 
            classPosition == AdapterView.INVALID_POSITION || 
            makePosition == AdapterView.INVALID_POSITION ||
            machineryTypes.isEmpty()) {
            progressBar.visibility = View.GONE
            btnRegister.isEnabled = true
            // Toast.makeText(this, "Invalid machinery selection", Toast.LENGTH_SHORT).show()
            return
        }
        
        val typeId = machineryTypes[typePosition].id
        // We need to get the actual strings from the spinners/adapters
        val capacityClass = spinnerCapacityClass.selectedItem.toString()
        val make = spinnerMake.selectedItem.toString()
        val capacityValue = actvCapacityValue.text.toString().trim()
        val model = actvModel.text.toString().trim()
        
        val newVariantRef = db.collection("machinery_variants").document()
        val newVariant = MachineryVariant(
            id = newVariantRef.id,
            type_id = typeId,
            make = make,
            model = model,
            capacity_value = capacityValue,
            capacity_class = capacityClass
        )
        
        newVariantRef.set(newVariant)
            .addOnSuccessListener {
                if (isFinishing) return@addOnSuccessListener
                // Variant created, now register operator
                saveNewOperator(db, name, phone, newVariant.id, typeId, capacityClass)
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
                Logger.e("OperatorRegistration", "Failed to save new machinery details", e)
                Toast.makeText(this, "Failed to save new machinery details: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun saveNewOperator(db: FirebaseFirestore, name: String, phone: String, variantId: String, typeId: String, capacityClass: String) {
        val newOperatorRef = db.collection("operators").document()
        val operator = Operator(
            id = newOperatorRef.id,
            name = name,
            phone = phone,
            lat = currentLat,
            lng = currentLng
        )

        newOperatorRef.set(operator)
            .addOnSuccessListener {
                if (isFinishing) return@addOnSuccessListener
                // Operator saved, now create inventory
                createInventory(db, operator.id, variantId, typeId, capacityClass)
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
                Logger.e("OperatorRegistration", "Registration failed", e)
                Toast.makeText(this, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
    
    private fun createInventory(db: FirebaseFirestore, operatorId: String, variantId: String, typeId: String, capacityClass: String) {
        val newInventoryRef = db.collection("inventory").document()
        val inventory = Inventory(
            id = newInventoryRef.id,
            operator_id = operatorId,
            variant_id = variantId,
            available_for_rent = true,
            machinery_type_id = typeId,
            capacity_class = capacityClass
        )
        
        newInventoryRef.set(inventory)
            .addOnSuccessListener {
                if (isFinishing) return@addOnSuccessListener
                progressBar.visibility = View.GONE
                Logger.d("OperatorRegistration", "Registration & Inventory setup successful for phone: ${inventory.operator_id}")
                Toast.makeText(this, "Registration & Inventory setup successful!", Toast.LENGTH_LONG).show()
                val intent = Intent(this, OperatorDashboardActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
                Logger.e("OperatorRegistration", "Operator registered but inventory setup failed", e)
                Toast.makeText(this, "Operator registered but inventory setup failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
