package com.vjr.tubero.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CustomerRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("customers")

    suspend fun getCustomerByPhone(phone: String): Customer? {
        return try {
            val snapshot = collection.whereEqualTo("phone", phone).get().await()
            if (!snapshot.isEmpty) {
                snapshot.documents[0].toObject(Customer::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveCustomer(customer: Customer): Boolean {
        return try {
            collection.document(customer.id).set(customer).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
