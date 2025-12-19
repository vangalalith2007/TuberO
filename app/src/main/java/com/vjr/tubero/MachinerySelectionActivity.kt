package com.vjr.tubero

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.adapter.MachineryAdapter
import com.vjr.tubero.data.MachineryType
import com.vjr.tubero.utils.Logger

class MachinerySelectionActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MachineryAdapter
    private lateinit var tvTitle: TextView
    private val machineryList = mutableListOf<MachineryType>()
    private var selectedCountry: String = "India"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_machinery_selection)

        // Get selected country from intent
        selectedCountry = intent.getStringExtra("SELECTED_COUNTRY") ?: "India"

        tvTitle = findViewById(R.id.tvTitle)
        tvTitle.text = "Select Machinery Type - $selectedCountry"

        recyclerView = findViewById(R.id.rvMachinery)
        recyclerView.layoutManager = GridLayoutManager(this, 2)

        loadMachineryTypes()
    }

    private fun loadMachineryTypes() {
        Logger.d("MachinerySelection", "Loading machinery types for country: $selectedCountry")
        val db = FirebaseFirestore.getInstance()
        db.collection("machinery_types")
            .whereEqualTo("country", selectedCountry)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                Logger.d("MachinerySelection", "Found ${documents.size()} machinery types")
                machineryList.clear()
                for (document in documents) {
                    val machinery = document.toObject(MachineryType::class.java)
                    machineryList.add(machinery)
                }
                
                adapter = MachineryAdapter(machineryList) { machinery ->
                    Logger.d("MachinerySelection", "Selected machinery: ${machinery.name} (${machinery.id})")
                    showMachineryDialog(machinery)
                }
                recyclerView.adapter = adapter
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("MachinerySelection", "Error loading data", e)
            }
    }

    private fun showMachineryDialog(machinery: MachineryType) {
        val intent = Intent(this, VariantSelectionActivity::class.java)
        intent.putExtra("MACHINERY_TYPE_ID", machinery.id)
        intent.putExtra("MACHINERY_TYPE_NAME", machinery.name)
        startActivity(intent)
    }
}
