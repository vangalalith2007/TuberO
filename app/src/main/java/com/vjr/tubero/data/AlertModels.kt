package com.vjr.tubero.data

data class OperatorAlert(
    val id: String = "",
    val phone_number: String = "",
    val machinery_type: String = "",
    val capacity_class: String = "",
    val radius_km: Double = 0.0,
    val duration_days: Int = 7,
    val description: String = "",
    val created_at: Long = System.currentTimeMillis()
)
