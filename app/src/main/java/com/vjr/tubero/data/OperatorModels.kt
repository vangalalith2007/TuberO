package com.vjr.tubero.data

import com.google.firebase.firestore.PropertyName

data class Operator(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    @get:PropertyName("isOnline") @set:PropertyName("isOnline") var isOnline: Boolean = false,
    @get:PropertyName("callCount") @set:PropertyName("callCount") var callCount: Int = 0
)

data class Inventory(
    val id: String = "",
    val operator_id: String = "",
    val variant_id: String = "",
    val available_for_rent: Boolean = false,
    val machinery_type_id: String = "",
    val capacity_class: String = ""
)
