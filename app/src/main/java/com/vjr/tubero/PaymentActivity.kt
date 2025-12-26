package com.vjr.tubero

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle

import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaymentActivity : AppCompatActivity() {

    private lateinit var ivQrCode: ImageView
    private lateinit var tvTransactionNote: TextView
    private lateinit var prefs: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        prefs = PreferenceManager(this)
        ivQrCode = findViewById(R.id.ivQrCode)
        tvTransactionNote = findViewById(R.id.tvTransactionNote)

        val phoneNumber = prefs.getPhoneNumber() ?: "Unknown"
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
        val transactionNote = "${phoneNumber}_$timestamp"

        tvTransactionNote.text = "Note: Transaction ID will include $transactionNote"

        // Fetch UPI ID from Firestore
        fetchAndGenerateQr(transactionNote)
    }

    private fun fetchAndGenerateQr(transactionNote: String) {
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
        
        db.collection("config").document("payment")
            .get()
            .addOnSuccessListener { document ->
                var upiId = "placeholder@upi" // Default fallback
                
                if (document.exists()) {
                    val encryptedUpi = document.getString("upi_id")
                    if (!encryptedUpi.isNullOrEmpty()) {
                        val decrypted = com.vjr.tubero.utils.SecurityUtils.decrypt(encryptedUpi)
                        if (decrypted.isNotEmpty()) {
                            upiId = decrypted
                            Logger.d("PaymentActivity", "UPI ID fetched and decrypted successfully")
                        }
                    }
                }
                
                generateQrWithId(upiId, transactionNote)
            }
            .addOnFailureListener { e ->
                Logger.e("PaymentActivity", "Failed to fetch payment config", e)
                // Fallback to placeholder
                generateQrWithId("placeholder@upi", transactionNote)
            }
    }

    private fun generateQrWithId(upiId: String, transactionNote: String) {
        val upiUri = "upi://pay?pa=$upiId&pn=Tubero&tn=$transactionNote&am=10.00&cu=INR"
        generateQrCode(upiUri)
    }

    private fun generateQrCode(content: String) {
        try {
            val writer = MultiFormatWriter()
            val bitMatrix: BitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }

            ivQrCode.setImageBitmap(bitmap)

        } catch (e: Exception) {
            Logger.e("PaymentActivity", "Error generating QR code", e)
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        // Block back button
        Toast.makeText(this, "Please complete payment to continue", Toast.LENGTH_SHORT).show()
    }
}
