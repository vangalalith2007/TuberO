package com.vjr.tubero.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repository for managing call logs and operator call counts
 */
class CallRepository {
    private val db = FirebaseFirestore.getInstance()
    private val callLogsCollection = db.collection("call_logs")
    private val operatorsCollection = db.collection("operators")

    /**
     * Log a new call when user initiates it
     * @return The ID of the created call log
     */
    suspend fun logCall(callLog: CallLog): String {
        return try {
            val logId = UUID.randomUUID().toString()
            val logWithId = callLog.copy(id = logId)
            
            callLogsCollection.document(logId)
                .set(logWithId)
                .await()
            
            logId
        } catch (e: Exception) {
            android.util.Log.e("CallRepository", "Error logging call: ${e.message}")
            ""
        }
    }

    /**
     * Update call status when user provides feedback
     * @return true if successful, false otherwise
     */
    suspend fun updateCallStatus(callLogId: String, status: CallStatus): Boolean {
        return try {
            callLogsCollection.document(callLogId)
                .update("status", status.name)
                .await()
            
            true
        } catch (e: Exception) {
            android.util.Log.e("CallRepository", "Error updating call status: ${e.message}")
            false
        }
    }

    /**
     * Increment operator's call count (only for ATTENDED calls)
     * Uses Firestore transaction to ensure atomic update
     * @return true if successful, false otherwise
     */
    suspend fun incrementOperatorCallCount(operatorId: String): Boolean {
        return try {
            db.runTransaction { transaction ->
                val operatorRef = operatorsCollection.document(operatorId)
                val snapshot = transaction.get(operatorRef)
                
                val currentCount = snapshot.getLong("callCount")?.toInt() ?: 0
                transaction.update(operatorRef, "callCount", currentCount + 1)
                
                null
            }.await()
            
            true
        } catch (e: Exception) {
            android.util.Log.e("CallRepository", "Error incrementing call count: ${e.message}")
            false
        }
    }

    /**
     * Get pending call logs for a customer (for showing feedback dialog)
     * @return List of pending call logs
     */
    suspend fun getPendingCallsForCustomer(customerId: String): List<CallLog> {
        return try {
            val snapshot = callLogsCollection
                .whereEqualTo("customer_id", customerId)
                .whereEqualTo("status", CallStatus.PENDING.name)
                .get()
                .await()
            
            snapshot.toObjects(CallLog::class.java)
        } catch (e: Exception) {
            android.util.Log.e("CallRepository", "Error getting pending calls: ${e.message}")
            emptyList()
        }
    }

    /**
     * Get call log by ID
     * @return CallLog if found, null otherwise
     */
    suspend fun getCallLogById(callLogId: String): CallLog? {
        return try {
            val snapshot = callLogsCollection.document(callLogId)
                .get()
                .await()
            
            snapshot.toObject(CallLog::class.java)
        } catch (e: Exception) {
            android.util.Log.e("CallRepository", "Error getting call log: ${e.message}")
            null
        }
    }
}
