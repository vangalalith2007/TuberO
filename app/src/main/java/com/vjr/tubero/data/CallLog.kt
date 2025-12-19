package com.vjr.tubero.data

import com.google.firebase.firestore.PropertyName

/**
 * Represents a call log entry tracking customer calls to operators
 */
data class CallLog(
    val id: String = "",
    
    @get:PropertyName("customer_id")
    @set:PropertyName("customer_id")
    var customerId: String = "",
    
    @get:PropertyName("operator_id")
    @set:PropertyName("operator_id")
    var operatorId: String = "",
    
    @get:PropertyName("operator_phone")
    @set:PropertyName("operator_phone")
    var operatorPhone: String = "",
    
    @get:PropertyName("timestamp")
    @set:PropertyName("timestamp")
    var timestamp: Long = 0L,
    
    @get:PropertyName("status")
    @set:PropertyName("status")
    var status: String = CallStatus.PENDING.name,
    
    @get:PropertyName("machinery_type")
    @set:PropertyName("machinery_type")
    var machineryType: String = "",
    
    @get:PropertyName("capacity_class")
    @set:PropertyName("capacity_class")
    var capacityClass: String = ""
)

/**
 * Enum representing the possible outcomes of a call
 */
enum class CallStatus {
    PENDING,        // Call initiated, feedback not yet provided
    ATTENDED,       // Call was answered and conversation happened
    CANCELED,       // User canceled before operator answered
    WRONG_NUMBER,   // Wrong number
    NOT_REACHABLE   // Operator didn't answer/unreachable
}
