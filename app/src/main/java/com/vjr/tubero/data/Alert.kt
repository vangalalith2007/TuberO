package com.vjr.tubero.data

import com.google.firebase.firestore.PropertyName

data class Alert(
    var id: String = "",
    @get:PropertyName("operator_id") @set:PropertyName("operator_id") var operatorId: String = "",
    var title: String = "",
    var description: String = "",
    var lat: Double = 0.0,
    var lng: Double = 0.0,
    @get:PropertyName("expiry_date") @set:PropertyName("expiry_date") var expiryDate: String = ""
)
