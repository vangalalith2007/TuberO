package com.vjr.tubero

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vjr.tubero.data.CallStatus
import com.vjr.tubero.data.CallRepository
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager
import kotlinx.coroutines.launch

class CallFeedbackActivity : AppCompatActivity() {

    private lateinit var tvOperatorName: TextView
    private lateinit var rgFeedbackOptions: RadioGroup
    private lateinit var rbAttended: RadioButton
    private lateinit var rbCanceled: RadioButton
    private lateinit var rbWrongNumber: RadioButton
    private lateinit var rbNotReachable: RadioButton
    private lateinit var btnSubmit: Button
    
    private val callRepository = CallRepository()
    private lateinit var prefs: PreferenceManager
    private var callLogId: String = ""
    private var operatorName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_call_feedback)

        // Get data from intent
        callLogId = intent.getStringExtra("CALL_LOG_ID") ?: ""
        operatorName = intent.getStringExtra("OPERATOR_NAME") ?: "Operator"

        // Initialize views
        tvOperatorName = findViewById(R.id.tvOperatorName)
        rgFeedbackOptions = findViewById(R.id.rgFeedbackOptions)
        rbAttended = findViewById(R.id.rbAttended)
        rbCanceled = findViewById(R.id.rbCanceled)
        rbWrongNumber = findViewById(R.id.rbWrongNumber)
        rbNotReachable = findViewById(R.id.rbNotReachable)
        btnSubmit = findViewById(R.id.btnSubmit)

        // Set operator name
        tvOperatorName.text = "How was your call with $operatorName?"
        
        prefs = PreferenceManager(this)

        // Handle submit button
        btnSubmit.setOnClickListener {
            submitFeedback()
        }
    }

    private fun submitFeedback() {
        val selectedId = rgFeedbackOptions.checkedRadioButtonId
        
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show()
            return
        }

        val status = when (selectedId) {
            R.id.rbAttended -> CallStatus.ATTENDED
            R.id.rbCanceled -> CallStatus.CANCELED
            R.id.rbWrongNumber -> CallStatus.WRONG_NUMBER
            R.id.rbNotReachable -> CallStatus.NOT_REACHABLE
            else -> CallStatus.PENDING
        }

        // Disable button to prevent double submission
        btnSubmit.isEnabled = false

        lifecycleScope.launch {
            // Update call status
            val updated = callRepository.updateCallStatus(callLogId, status)
            
            if (isFinishing) return@launch

            if (updated) {
                // If call was attended, increment operator's call count
                if (status == CallStatus.ATTENDED) {
                    val callLog = callRepository.getCallLogById(callLogId)
                    if (callLog != null) {
                        callRepository.incrementOperatorCallCount(callLog.operatorId)
                    }
                }
                
                // Clear pending call from preferences
                prefs.clearPendingCall()
                
                Toast.makeText(
                    this@CallFeedbackActivity, 
                    "Thank you for your feedback!", 
                    Toast.LENGTH_SHORT
                ).show()
                
                // Close activity and return to previous screen
                finish()
            } else {
                Logger.e("CallFeedback", "Failed to submit feedback for call $callLogId")
                Toast.makeText(
                    this@CallFeedbackActivity, 
                    "Failed to submit feedback. Please try again.", 
                    Toast.LENGTH_SHORT
                ).show()
                btnSubmit.isEnabled = true
            }
        }
    }

    override fun onBackPressed() {
        // Prevent back button - user must provide feedback
        Toast.makeText(this, "Please provide feedback before continuing", Toast.LENGTH_SHORT).show()
    }
}
