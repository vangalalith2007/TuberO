package com.vjr.tubero

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.vjr.tubero.adapter.AlertAdapter
import com.vjr.tubero.data.Alert
import com.vjr.tubero.utils.Logger

class OperatorAlertsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AlertAdapter
    private val alertsList = mutableListOf<Alert>()
    private var operatorId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_operator_alerts)

        operatorId = intent.getStringExtra("OPERATOR_ID")
        if (operatorId == null) {
             // Fallback for testing or if not passed
             operatorId = "OPR001" 
        }

        recyclerView = findViewById(R.id.rvAlerts)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = AlertAdapter(alertsList) { alert ->
            // On item click, move camera to alert location
            val location = LatLng(alert.lat, alert.lng)
            if (::map.isInitialized) {
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
            }
        }
        recyclerView.adapter = adapter

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        loadAlerts()
    }

    private fun loadAlerts() {
        val db = FirebaseFirestore.getInstance()
        db.collection("alerts")
            .whereEqualTo("operator_id", operatorId)
            .get()
            .addOnSuccessListener { documents ->
                if (isFinishing) return@addOnSuccessListener
                alertsList.clear()
                for (document in documents) {
                    val alert = document.toObject(Alert::class.java)
                    alertsList.add(alert)
                    addMarker(alert)
                }
                adapter.notifyDataSetChanged()
                
                if (alertsList.isNotEmpty()) {
                     // Move camera to first alert
                     val first = alertsList[0]
                     if (::map.isInitialized) {
                         map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(first.lat, first.lng), 12f))
                     }
                }
            }
            .addOnFailureListener { e ->
                if (isFinishing) return@addOnFailureListener
                Logger.e("OperatorAlerts", "Error loading alerts", e)
            }
    }

    private fun addMarker(alert: Alert) {
        if (!::map.isInitialized) return
        val location = LatLng(alert.lat, alert.lng)
        map.addMarker(
            MarkerOptions()
                .position(location)
                .title(alert.title)
                .snippet("Expires: ${alert.expiryDate}")
        )
    }
}
