package com.vjr.tubero

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.data.OperatorAlert
import com.vjr.tubero.utils.Logger

class SetAlertActivity : AppCompatActivity() {

    private lateinit var tvMachineryType: TextView
    private lateinit var tvCapacityClass: TextView
    private lateinit var etDescription: TextInputEditText
    private lateinit var etDuration: TextInputEditText
    private lateinit var etRadius: TextInputEditText
    private lateinit var btnCreateAlert: Button

    private var machineryType: String = ""
    private var capacityClass: String = ""
    private var phoneNumber: String = ""
    private var initialRadius: Double = 50.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_set_alert)

        // Get extras
        machineryType = intent.getStringExtra("MACHINERY_TYPE") ?: ""
        capacityClass = intent.getStringExtra("CAPACITY_CLASS") ?: ""
        phoneNumber = intent.getStringExtra("PHONE_NUMBER") ?: ""
        initialRadius = intent.getDoubleExtra("RADIUS", 50.0)
        
        if (initialRadius == Double.MAX_VALUE) {
            initialRadius = 50.0
        }

        // Initialize Views
        tvMachineryType = findViewById(R.id.tvMachineryType)
        tvCapacityClass = findViewById(R.id.tvCapacityClass)
        etDescription = findViewById(R.id.etDescription)
        etDuration = findViewById(R.id.etDuration)
        etRadius = findViewById(R.id.etRadius)
        btnCreateAlert = findViewById(R.id.btnCreateAlert)

        // Set initial values
        tvMachineryType.text = "Type: $machineryType"
        tvCapacityClass.text = "Capacity: $capacityClass"
        etRadius.setText(initialRadius.toInt().toString())

        btnCreateAlert.setOnClickListener {
            createAlert()
        }
    }

    private fun createAlert() {
        val description = etDescription.text.toString().trim()
        val durationText = etDuration.text.toString().trim()
        val radiusText = etRadius.text.toString().trim()

        if (description.isEmpty()) {
            etDescription.error = "Description is required"
            return
        }

        val duration = durationText.toIntOrNull()
        if (duration == null || duration <= 0) {
            etDuration.error = "Invalid validity days"
            return
        }

        val radius = radiusText.toDoubleOrNull()
        if (radius == null || radius <= 0) {
            etRadius.error = "Invalid radius"
            return
        }

        saveAlertToFirestore(description, duration, radius)
    }

    private fun saveAlertToFirestore(description: String, duration: Int, radius: Double) {
        val db = FirebaseFirestore.getInstance()
        val alertRef = db.collection("operator_alerts").document()

        val alert = OperatorAlert(
            id = alertRef.id,
            phone_number = phoneNumber,
            machinery_type = machineryType,
            capacity_class = capacityClass,
            radius_km = radius,
            duration_days = duration,
            description = description,
            created_at = System.currentTimeMillis()
        )

        alertRef.set(alert)
            .addOnSuccessListener {
                if (isFinishing) return@addOnSuccessListener
                Logger.d("SetAlert", "Alert created successfully for phone: $phoneNumber")
                Toast.makeText(this, "Alert created successfully!", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("SetAlert", "Failed to create alert", e)
                Toast.makeText(this, "Failed to create alert: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
