package com.vjr.tubero

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.data.MachineryVariant
import com.vjr.tubero.utils.Logger

class VariantSelectionActivity : AppCompatActivity() {

    private lateinit var tvMachineryTitle: TextView
    private lateinit var spinnerCapacityClass: Spinner
    private lateinit var cbAnyVariant: android.widget.CheckBox
    private lateinit var rvVariants: androidx.recyclerview.widget.RecyclerView
    private lateinit var btnFindOperators: Button
    private lateinit var adapter: com.vjr.tubero.adapter.VariantAdapter

    private var machineryTypeId: String = ""
    private var machineryTypeName: String = ""
    private var selectedVariantId: String = ""
    private val allVariantsList = mutableListOf<MachineryVariant>()
    private val filteredVariantsList = mutableListOf<MachineryVariant>()
    private val capacityClassList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_variant_selection)

        // Get machinery type info from intent
        machineryTypeId = intent.getStringExtra("MACHINERY_TYPE_ID") ?: ""
        machineryTypeName = intent.getStringExtra("MACHINERY_TYPE_NAME") ?: ""

        // Initialize views
        tvMachineryTitle = findViewById(R.id.tvMachineryTitle)
        spinnerCapacityClass = findViewById(R.id.spinnerCapacityClass)
        cbAnyVariant = findViewById(R.id.cbAnyVariant)
        rvVariants = findViewById(R.id.rvVariants)
        btnFindOperators = findViewById(R.id.btnFindOperators)

        tvMachineryTitle.text = machineryTypeName
        
        // Setup RecyclerView
        rvVariants.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        adapter = com.vjr.tubero.adapter.VariantAdapter(filteredVariantsList) { variant ->
            if (cbAnyVariant.isChecked) {
                cbAnyVariant.isChecked = false
            }
            selectedVariantId = variant.id
            updateButtonState()
        }
        rvVariants.adapter = adapter

        // Disable button initially
        updateButtonState()

        // Setup CheckBox listener
        cbAnyVariant.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // Dim the list visually
                rvVariants.alpha = 0.5f
                // Clear list selection visually
                adapter.clearSelection()
                selectedVariantId = ""
            } else {
                // Restore list appearance
                rvVariants.alpha = 1.0f
            }
            updateButtonState()
        }

        // Setup spinner listener
        spinnerCapacityClass.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position >= 0 && capacityClassList.isNotEmpty()) {
                    val selectedCapacityClass = capacityClassList[position]
                    filterVariants(selectedCapacityClass)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }

        // Setup Find Operators button
        btnFindOperators.setOnClickListener {
            val intent = Intent(this, OperatorListActivity::class.java)
            intent.putExtra("MACHINERY_TYPE_NAME", machineryTypeName)
            
            // Get the selected capacity class
            val selectedCapacityClass = capacityClassList.getOrNull(spinnerCapacityClass.selectedItemPosition) ?: ""
            intent.putExtra("CAPACITY_CLASS", selectedCapacityClass)
            intent.putExtra("MACHINERY_TYPE_ID", machineryTypeId) // Pass type ID for "Any" search

            if (cbAnyVariant.isChecked) {
                intent.putExtra("VARIANT_ID", "ANY")
            } else {
                if (selectedVariantId.isNotEmpty()) {
                    intent.putExtra("VARIANT_ID", selectedVariantId)
                } else {
                    Toast.makeText(this, "Please select a variant first", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }
            
            startActivity(intent)
        }

        loadVariants()
    }

    private fun updateButtonState() {
        if (cbAnyVariant.isChecked) {
            btnFindOperators.isEnabled = true
            btnFindOperators.alpha = 1.0f
        } else {
            btnFindOperators.isEnabled = selectedVariantId.isNotEmpty()
            btnFindOperators.alpha = if (selectedVariantId.isNotEmpty()) 1.0f else 0.5f
        }
    }

    private fun loadVariants() {
        Logger.d("VariantSelection", "Loading variants for type ID: $machineryTypeId")
        val db = FirebaseFirestore.getInstance()
        db.collection("machinery_variants")
            .whereEqualTo("type_id", machineryTypeId)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                Logger.d("VariantSelection", "Found ${documents.size()} variants")
                allVariantsList.clear()
                capacityClassList.clear()

                for (document in documents) {
                    val variant = document.toObject(MachineryVariant::class.java)
                    allVariantsList.add(variant)
                    
                    // Add unique capacity classes
                    if (!capacityClassList.contains(variant.capacity_class)) {
                        capacityClassList.add(variant.capacity_class)
                    }
                }

                // Setup spinner
                val spinnerAdapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_item,
                    capacityClassList
                )
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerCapacityClass.adapter = spinnerAdapter

                // Display first variant set if available
                if (capacityClassList.isNotEmpty()) {
                    filterVariants(capacityClassList[0])
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("VariantSelection", "Error loading variants", e)
                Toast.makeText(this, "Error loading variants: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun filterVariants(capacityClass: String) {
        filteredVariantsList.clear()
        
        // Filter variants by capacity class
        val matchingVariants = allVariantsList.filter { it.capacity_class == capacityClass }
        filteredVariantsList.addAll(matchingVariants)
        
        // Reset selection when filter changes
        selectedVariantId = ""
        adapter.clearSelection()
        adapter.notifyDataSetChanged()
        
        // Update button state
        updateButtonState()
    }
}
